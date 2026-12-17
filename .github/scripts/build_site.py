"""Builds the GitHub Pages site from the Serenity report artifacts of recent test runs.

Each Pages deployment replaces the whole site, so it is rebuilt every time. That also avoids
committing reports, which are about 40 MB each, to the repository.
"""

import html
import json
import os
import shutil
import subprocess
import sys
from pathlib import Path

TEST_JOB = "Regression suite"
MAX_REPORTS = 20
MAX_SITE_BYTES = 900 * 1000 * 1000  # GitHub Pages allows 1 GB

PAGE = """<!doctype html>
<html lang="en">
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>SauceDemo test reports</title>
<style>
  body {{ font-family: system-ui, sans-serif; margin: 2rem; }}
  table {{ border-collapse: collapse; }}
  th, td {{ text-align: left; padding: .4rem 1rem; border-bottom: 1px solid #ddd; }}
  .success {{ color: #176f2c; }}
  .failure, .timed_out {{ color: #b42318; }}
</style>
<h1>SauceDemo test reports</h1>
<p><a href="latest/">Latest {branch} report</a></p>
<div style="overflow-x: auto">
<table>
<tr><th>Run<th>Result<th>Trigger<th>Branch<th>Tags run<th>Commit<th>Started (UTC)<th>Report</tr>
{rows}
</table>
</div>
</html>
"""


def gh(*args):
    return subprocess.run(["gh", *args], check=True, stdout=subprocess.PIPE, encoding="utf-8").stdout


def api(path):
    return json.loads(gh("api", path))


def size_of(directory):
    return sum(file.stat().st_size for file in directory.rglob("*") if file.is_file())


def finished_test_job(repo, run):
    """The attempt's test job, if it has finished and actually ran in that attempt."""
    jobs = api(f"repos/{repo}/actions/runs/{run['id']}/attempts/{run['run_attempt']}/jobs")["jobs"]
    for job in jobs:
        if job["name"] == TEST_JOB and job["status"] == "completed":
            # "Re-run failed jobs" copies a passed job into the new attempt with its original start time.
            return job if job["started_at"] >= run["run_started_at"] else None
    return None


def recent_attempts(repo, current_id):
    """Finished test attempts, newest first. Forks are left out so that they cannot put content on the site.

    Goes by the test job, not the run, as the run publishing the site is still in progress.
    """
    listed = api(f"repos/{repo}/actions/workflows/tests.yml/runs?per_page=100")["workflow_runs"]
    by_id = {run["id"]: run for run in listed}
    by_id[current_id] = api(f"repos/{repo}/actions/runs/{current_id}")  # the list can lag behind
    runs = sorted(by_id.values(), key=lambda run: run["run_number"], reverse=True)
    found = 0
    for run in runs:
        if (run.get("head_repository") or {}).get("full_name") != repo:
            continue
        latest = run["run_attempt"]
        for number in range(latest, 0, -1):
            attempt = run if number == latest else api(f"repos/{repo}/actions/runs/{run['id']}/attempts/{number}")
            job = finished_test_job(repo, attempt)
            if not job:
                continue
            yield attempt, job["conclusion"]
            found += 1
            if found == MAX_REPORTS:
                return


def table_row(run, conclusion, name, report, tags):
    cell = html.escape
    result = cell(conclusion or "unknown")
    link = f'<a href="{report}">Open</a>' if report else "Not available"
    # Not display_title, which is the requested tags on manual runs.
    message = ((run.get("head_commit") or {}).get("message") or "").partition("\n")[0]
    return (
        f'<tr><td><a href="{cell(run["html_url"])}">{name}</a>'
        f'<td class="{result}">{result}'
        f'<td>{cell(run["event"])}'
        f'<td>{cell(run["head_branch"] or "")}'
        f"<td>{cell(tags)}"
        f'<td><code>{cell(run["head_sha"][:7])}</code> {cell(message)}'
        f'<td>{cell(run["run_started_at"][:16].replace("T", " "))}'
        f"<td>{link}</tr>"
    )


def build(site, repo, branch, current_id):
    site.mkdir(parents=True)
    rows = []
    used = 0
    full = False
    latest = None  # empty string when the newest default branch run has no report

    for run, conclusion in recent_attempts(repo, current_id):
        name = f"{run['run_number']}-{run['run_attempt']}"
        report = ""
        tags = "Unknown"
        if not full:
            artifact = f"serenity-report-{run['run_attempt']}"
            available = api(f"repos/{repo}/actions/runs/{run['id']}/artifacts?per_page=100")["artifacts"]
            if any(item["name"] == artifact and not item["expired"] for item in available):
                target = site / "runs" / name
                gh("run", "download", str(run["id"]), "--repo", repo, "--name", artifact, "--dir", str(target))
                size = size_of(target)
                if used + size > MAX_SITE_BYTES:
                    shutil.rmtree(target)
                    full = True
                elif (target / "index.html").is_file():
                    used += size
                    report = f"runs/{name}/"
                    record = target / "run-tags.txt"
                    # Reports from before the tags input have no record, and were all full regressions.
                    tags = record.read_text(encoding="utf-8").strip() if record.is_file() else "Full regression"
                else:
                    shutil.rmtree(target)

        if latest is None and run["head_branch"] == branch and run["event"] != "pull_request":
            latest = report
        rows.append(table_row(run, conclusion, name, report, tags))

    (site / "index.html").write_text(PAGE.format(branch=html.escape(branch), rows="\n".join(rows)), encoding="utf-8")

    # Falls back to the list, rather than show an older report as if it were the latest.
    (site / "latest").mkdir()
    destination = f"../{latest or ''}"
    (site / "latest" / "index.html").write_text(
        f'<!doctype html><meta http-equiv="refresh" content="0; url={destination}"><a href="{destination}">Continue</a>\n',
        encoding="utf-8",
    )
    print(f"Listed {len(rows)} runs, {used / 1e6:.0f} MB of reports")


if __name__ == "__main__":
    build(
        Path(sys.argv[1]),
        os.environ["GITHUB_REPOSITORY"],
        os.environ["DEFAULT_BRANCH"],
        int(os.environ["GITHUB_RUN_ID"]),
    )
