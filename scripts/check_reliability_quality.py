#!/usr/bin/env python3
"""Read-only quality monitor for the national forecast reliability dataset."""
from __future__ import annotations

import json
import sys
import urllib.request
from pathlib import Path

DATASETS = {
    "base": "https://www.data.gouv.fr/api/1/datasets/donnees-climatologiques-de-base-horaires/",
    "complementary": "https://www.data.gouv.fr/api/1/datasets/donnees-climatologiques-de-base-horaires-stations-complementaires/",
}
USER_AGENT = "MeteoComparateur-quality-monitor/1.0"


def fetch_resources(url: str) -> list[dict]:
    request = urllib.request.Request(url, headers={"User-Agent": USER_AGENT, "Accept": "application/json"})
    with urllib.request.urlopen(request, timeout=45) as response:
        payload = json.loads(response.read().decode("utf-8"))
    return payload.get("resources") or []


def corsica_catalogue() -> dict:
    result = {}
    for dataset_name, url in DATASETS.items():
        resources = fetch_resources(url)
        result[dataset_name] = {}
        for department in ("2A", "2B", "20"):
            prefix = f"HOR_departement_{department}_periode_"
            result[dataset_name][department] = sorted(
                (resource.get("title") or "").replace(".csv.gz", "").replace(".gz", "")
                for resource in resources
                if (resource.get("title") or "").startswith(prefix)
            )
    return result


def build_report(summary: dict, catalogue: dict) -> dict:
    warnings = []
    city_reports = []
    for city in summary.get("cities", []):
        candidates = city.get("station_candidates") or []
        station_rows = city.get("station_observations") or []
        rows_by_id = {row.get("station_id"): row for row in station_rows}
        missing = []
        for candidate in candidates:
            station_id = candidate.get("id")
            row = rows_by_id.get(station_id)
            if not row or row.get("observation_status") != "ok" or not row.get("observation_count_loaded"):
                missing.append(station_id or "identifiant inconnu")
        city_warnings = []
        if len(candidates) < 2:
            city_warnings.append(f"{len(candidates)} station(s) candidate(s), 2 attendues.")
        if missing:
            city_warnings.append("Observations absentes ou non récentes pour : " + ", ".join(missing))
        if city.get("department_errors"):
            city_warnings.extend(city["department_errors"])
        if city.get("model_errors"):
            city_warnings.append(f"{len(city['model_errors'])} erreur(s) de récupération des modèles.")
        for warning in city_warnings:
            warnings.append(f"{city.get('city', city.get('city_id'))}: {warning}")
        city_reports.append({
            "city": city.get("city"),
            "departments_searched": city.get("departments_searched", []),
            "candidate_station_count": len(candidates),
            "station_candidates": candidates,
            "missing_observation_station_ids": missing,
            "warnings": city_warnings,
        })

    corsica = {}
    shared_20 = {
        "base": catalogue.get("base", {}).get("20", []),
        "complementary": catalogue.get("complementary", {}).get("20", []),
    }
    for department in ("2A", "2B"):
        base = catalogue.get("base", {}).get(department, [])
        complementary = catalogue.get("complementary", {}).get(department, [])
        corsica[department] = {
            "base_resources": base,
            "complementary_resources": complementary,
            "legacy_20_resources": shared_20,
            "resource_found": bool(base or complementary or shared_20["base"] or shared_20["complementary"]),
        }
        if not corsica[department]["resource_found"]:
            warnings.append(f"Corse {department}: aucun fichier horaire trouvé pour 2A/2B ou ancien code 20 dans les deux catalogues Météo-France.")
    return {
        "updated_at": summary.get("updated_at"),
        "city_count": len(city_reports),
        "cities_with_warnings": sum(bool(city["warnings"]) for city in city_reports),
        "corsica": corsica,
        "warning_count": len(warnings),
        "warnings": warnings,
        "cities": city_reports,
    }


def main() -> int:
    source = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("reliability-summary.json")
    summary = json.loads(source.read_text(encoding="utf-8"))
    report = build_report(summary, corsica_catalogue())
    output = Path("reliability-quality-report.json")
    output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Contrôle qualité : {report['city_count']} communes, {report['cities_with_warnings']} avec alertes.")
    for department, data in report["corsica"].items():
        print(f"Corse {department}: base={len(data['base_resources'])}, complémentaires={len(data['complementary_resources'])}.")
    for warning in report["warnings"]:
        print(f"::warning::{warning}")
    print(f"Rapport détaillé : {output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
