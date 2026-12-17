"""Checks the tags typed into a manual run against the tags in the feature files.

Outputs the expression to run, or nothing for the full regression. Only known tags, and, or, not and
brackets are ever output, so typed text cannot reach the shell or Maven.
"""

import ast
import os
import re
from pathlib import Path

FEATURES = Path("src/test/resources/features")
OPERATORS = {"and", "or", "not", "(", ")"}


def repository_tags():
    tags = set()
    for feature in FEATURES.rglob("*.feature"):
        for line in feature.read_text(encoding="utf-8").splitlines():
            if line.strip().startswith("@"):
                tags.update(re.findall(r"@[^\s@]+", line.split(" #")[0]))
    return tags


def is_well_formed(tokens):
    # With each tag swapped for a name, a tag expression has Python's boolean syntax. It is parsed, never run.
    source = " ".join(token if token in OPERATORS else "tag" for token in tokens)
    try:
        tree = ast.parse(source, mode="eval")
    except (SyntaxError, ValueError, RecursionError, MemoryError):
        return False
    allowed = (ast.Expression, ast.BoolOp, ast.UnaryOp, ast.Name, ast.Load, ast.And, ast.Or, ast.Not)
    return all(isinstance(node, allowed) for node in ast.walk(tree))


def resolve(text, known):
    """Returns the expression to run ('' for full regression) and why the input was ignored, if it was."""
    tokens = re.findall(r"[()]|[^\s()]+", text)
    if not tokens:
        return "", ""
    if any(token not in OPERATORS and token not in known for token in tokens):
        return "", "The input contains something that is not a tag in this repository"
    if not is_well_formed(tokens):
        return "", "The input is not a valid tag expression"
    return " ".join(tokens).replace("( ", "(").replace(" )", ")"), ""


def main():
    known = repository_tags()
    expression, problem = resolve(os.environ.get("REQUESTED_TAGS", ""), known)
    running = f"`{expression}`" if expression else "full regression"
    summary = [f"**Running:** {running}"]
    if problem:
        print(f"::warning title=Tags ignored::{problem}, so the full regression is running instead.")
        summary += ["", f"**Tags ignored:** {problem}.", "", "Valid tags: " + " ".join(f"`{t}`" for t in sorted(known))]
    print(f"Running: {running}")
    with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
        output.write(f"expression={expression}\n")
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as page:
        page.write("\n".join(summary) + "\n")


if __name__ == "__main__":
    main()
