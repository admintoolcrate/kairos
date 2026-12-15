"""Print Android lint's findings as GitHub annotations; exit 1 if any is an error.

Usage: python3 tools/lint_report.py app/build/reports/lint-results-debug.xml
"""
import os
import sys
import xml.etree.ElementTree as ET

found = []
for issue in ET.parse(sys.argv[1]).getroot().iter("issue"):
    severity = issue.get("severity", "")
    loc = issue.find("location")
    where = ""
    if loc is not None:
        path = loc.get("file", "")
        path = os.path.relpath(path, os.environ.get("GITHUB_WORKSPACE", os.getcwd())) if path else path
        where = f" file={path},line={loc.get('line', '1')}"
    level = "error" if severity in ("Error", "Fatal") else "warning"
    msg = f"{issue.get('id')}: {issue.get('message')}".replace("\n", " ")
    found.append((level, f"::{level}{where}::{msg}"))
# GitHub shows only the first few annotations of each kind, so errors go first.
found.sort(key=lambda f: f[0] != "error")
for _, line in found:
    print(line)
errors = sum(1 for level, _ in found if level == "error")
# GitHub keeps only ten warnings per step, so one notice lists every kind of finding with its count.
counts = {}
for issue in ET.parse(sys.argv[1]).getroot().iter("issue"):
    counts[issue.get("id")] = counts.get(issue.get("id"), 0) + 1
if counts:
    summary = ", ".join(f"{k} {v}" for k, v in sorted(counts.items(), key=lambda kv: -kv[1]))
    print(f"::notice title=Lint findings by kind::{summary}")
print(f"lint: {errors} error(s), {len(found) - errors} warning(s)")
sys.exit(1 if errors else 0)
