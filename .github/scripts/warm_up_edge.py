"""Start and discard one Edge session before the tests (Linux CI only).

The first Edge session on a fresh runner has hung on its first command, which costs Selenium's three-minute timeout
and fails whichever scenario runs first. This makes that first launch here, with short timeouts. It runs no tests,
retries no tests and never fails the job: if Edge is really broken, the tests still fail.
"""
import json
import os
import signal
import socket
import subprocess
import tempfile
import time
import urllib.request

DRIVER = "msedgedriver"
CAPABILITIES = {
    "browserName": "MicrosoftEdge",
    "ms:edgeOptions": {"args": ["--headless", "--disable-gpu", "--window-size=1440,1000"]},
}
SCRIPT = "return navigator.userAgent;"
START_TIMEOUT = 60  # seconds
COMMAND_TIMEOUT = 30


def call(url, body=None, timeout=5, method=None):
    data = None if body is None else json.dumps(body).encode()
    request = urllib.request.Request(url, data, {"Content-Type": "application/json"}, method=method)
    with urllib.request.urlopen(request, timeout=timeout) as response:
        return json.load(response)["value"]


def descendants(root):
    children = {}
    for line in subprocess.check_output(["ps", "-eo", "pid=,ppid="], text=True).splitlines():
        pid, parent = map(int, line.split())
        children.setdefault(parent, []).append(pid)
    found, pending = [], [root]
    while pending:
        below = children.get(pending.pop(), [])
        found += below
        pending += below
    return found


def stop(driver):
    """A hung browser ignores quit, so kill what this script started, and only that."""
    started = descendants(driver.pid) if driver.poll() is None else []
    driver.kill()
    driver.wait()
    for pid in started:
        try:
            os.kill(pid, signal.SIGKILL)
        except ProcessLookupError:
            pass


def warm_up(log):
    with socket.socket() as free:
        free.bind(("127.0.0.1", 0))
        port = free.getsockname()[1]
    base = f"http://127.0.0.1:{port}"
    driver = subprocess.Popen([DRIVER, f"--port={port}", "--verbose", f"--log-path={log}"], stdout=subprocess.DEVNULL)
    stage = "starting the driver"
    try:
        deadline = time.monotonic() + 15
        while True:
            try:
                call(f"{base}/status")
                break
            except OSError:
                if time.monotonic() > deadline:
                    raise
                time.sleep(0.25)
        stage = "creating the session"
        request = {"capabilities": {"alwaysMatch": CAPABILITIES}}
        session = f"{base}/session/{call(f'{base}/session', request, START_TIMEOUT)['sessionId']}"
        stage = "running the first command"
        call(f"{session}/execute/sync", {"script": SCRIPT, "args": []}, COMMAND_TIMEOUT)
        stage = "quitting"
        call(session, timeout=15, method="DELETE")
    except Exception as error:
        raise RuntimeError(f"failed while {stage}: {error}") from error
    finally:
        stop(driver)


def main():
    started = time.monotonic()
    with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as folder:
        log = os.path.join(folder, "driver.log")
        try:
            warm_up(log)
            print(f"Edge warm-up succeeded in {time.monotonic() - started:.1f}s")
        except Exception as error:
            message = str(error).replace("\n", " ")
            print(f"::warning title=Edge warm-up::Continuing to the tests. Warm-up: {message}")
            if os.path.exists(log):
                print("::group::Last lines of the Edge driver log")
                with open(log, errors="replace") as lines:
                    for line in lines.readlines()[-60:]:
                        # The prefix stops a log line being read as a workflow command.
                        print("| " + line.rstrip()[:300])
                print("::endgroup::")


if __name__ == "__main__":
    main()
