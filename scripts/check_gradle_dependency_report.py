#!/usr/bin/env python3
"""Fail CI if the resolved Gradle graph still contains selected known-vulnerable versions.

This is a narrow regression guard for advisories identified during the December 2026
review. It is not a substitute for a complete SCA/SBOM scanner.
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

RULES = [
    (re.compile(r"org\\.bouncycastle:[^:\\s]+:1\\.77(?:\\s|$)"), "Bouncy Castle 1.77 (patched releases >= 1.84/1.85 depending on module)"),
    (re.compile(r"io\\.netty:[^:\\s]+:4\\.1\\.93\\.Final(?:\\s|$)"), "Netty 4.1.93.Final (patched releases >= 4.1.136.Final for the reviewed advisories)"),
    (re.compile(r"com\\.google\\.guava:guava:31\\.1-jre(?:\\s|$)"), "Guava 31.1-jre (review advisory; patched Android line >= 33.7.2-android)"),
    (re.compile(r"com\\.google\\.protobuf:protobuf-java:3\\.22\\.3(?:\\s|$)"), "protobuf-java 3.22.3 (review advisory; patched >= 3.25.5)"),
]


def main() -> int:
    if len(sys.argv) < 2:
        print("Usage: check_gradle_dependency_report.py REPORT [REPORT ...]", file=sys.stderr)
        return 2

    text = "\\n".join(Path(name).read_text(encoding="utf-8", errors="replace") for name in sys.argv[1:])
    findings = [description for pattern, description in RULES if pattern.search(text)]
    if findings:
        for finding in findings:
            print(f"::error::Known vulnerable dependency version detected: {finding}")
        return 1

    print("Dependency report guard: no reviewed vulnerable versions detected.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
