#!/usr/bin/env python3
"""Fail CI if the resolved Gradle graph contains selected known-vulnerable versions.

This is a narrow regression guard for advisories identified during the December 2026
review. It is not a substitute for a complete SCA/SBOM scanner.
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

COORDINATE = re.compile(
    r"(?P<group>[A-Za-z0-9_.-]+):(?P<artifact>[A-Za-z0-9_.-]+):"
    r"(?P<requested>[A-Za-z0-9_.+-]+)(?:\s+->\s+(?P<resolved>[A-Za-z0-9_.+-]+))?"
)

VULNERABLE = {
    ("org.bouncycastle", "1.77"): "Bouncy Castle 1.77 (patched releases >= 1.84/1.85 depending on module)",
    ("io.netty", "4.1.93.Final"): "Netty 4.1.93.Final (patched releases >= 4.1.136.Final for the reviewed advisories)",
    ("com.google.guava", "31.1-jre"): "Guava 31.1-jre (review advisory; patched Android line >= 33.7.2-android)",
    ("com.google.protobuf", "3.22.3"): "protobuf-java 3.22.3 (review advisory; patched >= 3.25.5)",
}


def main() -> int:
    if len(sys.argv) < 2:
        print("Usage: check_gradle_dependency_report.py REPORT [REPORT ...]", file=sys.stderr)
        return 2

    reports = "\n".join(Path(name).read_text(encoding="utf-8", errors="replace") for name in sys.argv[1:])
    findings = set()
    for line in reports.splitlines():
        match = COORDINATE.search(line)
        if not match:
            continue
        version = match.group("resolved") or match.group("requested")
        key = (match.group("group"), version)
        if key in VULNERABLE:
            findings.add(VULNERABLE[key])

    if findings:
        for finding in sorted(findings):
            print(f"::error::Known vulnerable resolved dependency detected: {finding}")
        return 1

    print("Dependency report guard: no reviewed vulnerable resolved versions detected.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
