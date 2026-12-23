#!/usr/bin/env python3
"""Read-only weekly audit of GitHub Actions pinning and workflow permissions."""
from __future__ import annotations

import re
import sys
from pathlib import Path

WORKFLOWS = Path(".github/workflows")
ACTION_RE = re.compile(r"^\s*uses:\s*([^\s#]+)", re.MULTILINE)
SHA_RE = re.compile(r"^[^@]+@[0-9a-f]{40}$")


def audit_workflows(directory: Path = WORKFLOWS) -> list[str]:
    problems: list[str] = []
    files = sorted(directory.glob("*.yml")) + sorted(directory.glob("*.yaml"))
    if not files:
        return [f"Aucun workflow trouvé dans {directory}."]
    for path in files:
        content = path.read_text(encoding="utf-8")
        if not re.search(r"^permissions:\s*(?:$|\n)", content, re.MULTILINE):
            problems.append(f"{path}: bloc permissions explicite absent.")
        for action in ACTION_RE.findall(content):
            if action.startswith("./") or action.startswith("docker://"):
                continue
            if not SHA_RE.fullmatch(action):
                problems.append(f"{path}: action non épinglée sur un SHA complet: {action}")
    return problems


def main() -> int:
    problems = audit_workflows()
    if problems:
        print("AUDIT MAINTENANCE : points à examiner")
        for problem in problems:
            print(f"::warning::{problem}")
        return 1
    print(f"Audit maintenance OK : {len(list(WORKFLOWS.glob('*.yml'))) + len(list(WORKFLOWS.glob('*.yaml')))} workflows contrôlés.")
    print("Tous les usages d'actions externes sont épinglés sur un SHA complet et chaque workflow déclare ses permissions.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
