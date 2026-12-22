#!/usr/bin/env python3
"""Fail CI when selected resolved Gradle dependencies are below patched versions.

This is a focused regression guard for advisories reviewed in December 2026.
It checks resolved versions (the right side of Gradle's "requested -> resolved"
notation) and is not a substitute for a complete SCA/SBOM scanner.
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

COORDINATE = re.compile(
    r"(?P<group>[A-Za-z0-9_.-]+):(?P<artifact>[A-Za-z0-9_.-]+):"
    r"(?P<requested>[A-Za-z0-9_.+.-]+)(?:\s+->\s+(?P<resolved>[A-Za-z0-9_.+.-]+))?"
)

# (group, artifact predicate, minimum fixed version, human-readable advisory)
RULES = (
    ("org.bouncycastle", None, (1, 85), "Bouncy Castle < 1.85 (CVE-2026-8763 / CVE-2026-13506)"),
    ("io.netty", None, (4, 1, 137), "Netty < 4.1.137.Final (reviewed 2026 advisories)"),
    ("com.google.guava", "guava", (33, 7, 2), "Guava < 33.7.2 (CVE-2026-102554)"),
    ("com.google.protobuf", "protobuf-java", (3, 25, 5), "protobuf-java < 3.25.5 (CVE-2024-7254)"),
)


def numeric_version(version: str) -> tuple[int, ...]:
    """Compare numeric release components, ignoring qualifiers such as -jre/.Final."""
    numbers = re.match(r"^(\d+(?:\.\d+)*)", version)
    if not numbers:
        return ()
    return tuple(int(part) for part in numbers.group(1).split("."))


def is_affected(group: str, artifact: str, version: str) -> str | None:
    resolved = numeric_version(version)
    if not resolved:
        return None
    for rule_group, rule_artifact, fixed, description in RULES:
        if group != rule_group:
            continue
        if rule_artifact is not None and artifact != rule_artifact:
            continue
        if rule_group == "io.netty" and (not artifact.startswith("netty-") or artifact.startswith("netty-tcnative-")):
            continue
        if resolved < fixed:
            return f"{description}: {group}:{artifact}:{version}"
    return None


def scan_reports(report_texts: list[str]) -> list[str]:
    findings: set[str] = set()
    for report in report_texts:
        for line in report.splitlines():
            match = COORDINATE.search(line)
            if not match:
                continue
            version = match.group("resolved") or match.group("requested")
            finding = is_affected(match.group("group"), match.group("artifact"), version)
            if finding:
                findings.add(finding)
    return sorted(findings)


def main() -> int:
    if len(sys.argv) < 2:
        print("Usage: check_gradle_dependency_report.py REPORT [REPORT ...]", file=sys.stderr)
        return 2

    reports = [
        Path(name).read_text(encoding="utf-8", errors="replace")
        for name in sys.argv[1:]
    ]
    findings = scan_reports(reports)
    if findings:
        for finding in findings:
            print(f"::error::Known vulnerable resolved dependency detected: {finding}")
        return 1

    print("Dependency report guard: no reviewed vulnerable resolved versions detected.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
