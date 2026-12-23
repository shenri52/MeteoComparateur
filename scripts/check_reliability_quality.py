#!/usr/bin/env python3
"""Read-only quality monitor for the national forecast reliability dataset."""
from __future__ import annotations

import csv
import io
import json
import re
import sys
import unicodedata
import urllib.request
from pathlib import Path

DATASETS = {
    "base": "https://www.data.gouv.fr/api/1/datasets/donnees-climatologiques-de-base-horaires/",
    "complementary": "https://www.data.gouv.fr/api/1/datasets/donnees-climatologiques-de-base-horaires-stations-complementaires/",
}
STATION_METADATA_DATASET = (
    "https://www.data.gouv.fr/api/1/datasets/informations-sur-les-stations-metadonnees/"
)
LEGACY_STATION_METADATA_DATASET = (
    "https://www.data.gouv.fr/api/1/datasets/informations-sur-les-stations-meteo-france-metadonnees/"
)
USER_AGENT = "MeteoComparateur-quality-monitor/1.1"
STATION_TYPE_LABELS = {
    "0": "synoptique, temps réel, expertisée à J+1",
    "1": "automatique Radome/Resome, temps réel, expertisée à J+1",
    "2": "automatique hors Radome/Resome, temps réel, expertisée à J+1",
    "3": "automatique, temps réel, expertise différée jusqu'à M+21 jours",
    "4": "poste climatologique manuel ou automatique différé, expertise jusqu'à M+21 jours",
    "5": "non expertisée ou expertise non garantie, disponibilité occasionnelle",
}


def fetch_bytes(url: str, accept: str = "*/*") -> bytes:
    request = urllib.request.Request(
        url, headers={"User-Agent": USER_AGENT, "Accept": accept}
    )
    with urllib.request.urlopen(request, timeout=60) as response:
        return response.read()


def fetch_json(url: str) -> dict:
    return json.loads(fetch_bytes(url, "application/json").decode("utf-8"))


def fetch_resources(url: str) -> list[dict]:
    return fetch_json(url).get("resources") or []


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


def normalized_key(value: str) -> str:
    value = unicodedata.normalize("NFKD", str(value)).encode("ascii", "ignore").decode()
    return re.sub(r"[^a-z0-9]", "", value.lower())


def truth_value(value):
    if isinstance(value, bool):
        return value
    if value is None or str(value).strip() == "":
        return None
    normalized = normalized_key(value)
    if normalized in {"true", "vrai", "oui", "1", "open", "ouvert"}:
        return True
    if normalized in {"false", "faux", "non", "0", "closed", "ferme"}:
        return False
    return None


def first_value(row: dict, aliases: tuple[str, ...]):
    values = {normalized_key(key): value for key, value in row.items()}
    for alias in aliases:
        value = values.get(normalized_key(alias))
        if value not in (None, ""):
            return value
    return None


def station_metadata_record(row: dict) -> tuple[str | None, dict]:
    station_id = first_value(
        row, ("id", "station_id", "id_station", "num_poste", "numero_poste", "identifiant")
    )
    if station_id is None:
        return None, {}
    station_id = re.sub(r"\D", "", str(station_id))
    if not station_id:
        return None, {}
    station_type = first_value(row, ("station_type", "type_poste", "typePoste"))
    opened = first_value(row, ("is_open", "poste_ouvert", "posteOuvert"))
    hourly = first_value(row, ("is_hourly", "horaire", "mesures_horaires"))
    return station_id, {
        "name": first_value(row, ("name", "nom", "nom_usuel")),
        "station_type": str(station_type) if station_type is not None else None,
        "is_open": truth_value(opened),
        "is_hourly": truth_value(hourly),
        "start_date": first_value(row, ("start_date", "date_ouverture", "datouvr")),
        "end_date": first_value(row, ("end_date", "date_fermeture", "datferm")),
    }


def station_metadata_catalogue() -> tuple[dict, dict]:
    """Fetch the current public Météo-France station metadata catalogue.

    The large general GeoJSON is deliberately not downloaded: the small official
    observation-station CSV and the dedicated type-5 GeoJSON are sufficient to
    enrich records when their fields/IDs are present. Missing metadata stays unknown.
    """
    dataset = fetch_json(STATION_METADATA_DATASET)
    resources = dataset.get("resources") or []
    metadata = {}
    source_info = {"dataset_updated_at": dataset.get("last_update"), "resources": []}

    # Fallback public CSV built from the Météo-France station API. It contains
    # explicit is_open, station_type and is_hourly fields; its older snapshot date
    # is retained in the report rather than presented as live station status.
    legacy_dataset = fetch_json(LEGACY_STATION_METADATA_DATASET)
    legacy_resources = legacy_dataset.get("resources") or []
    legacy_csv = next(
        (
            item for item in legacy_resources
            if (item.get("title") or "").lower() == "stations_meteo_france.csv"
            and (item.get("url") or "")
        ),
        None,
    )
    if legacy_csv:
        raw = fetch_bytes(legacy_csv["url"], "text/csv")
        text = raw.decode("utf-8-sig")
        try:
            dialect = csv.Sniffer().sniff(text[:8192], delimiters=";,\\t")
        except csv.Error:
            dialect = csv.excel
        for row in csv.DictReader(io.StringIO(text), dialect=dialect):
            station_id, record = station_metadata_record(row)
            if station_id:
                metadata[station_id] = record
        source_info["resources"].append({
            "title": legacy_csv.get("title"),
            "updated_at": legacy_csv.get("last_modified") or legacy_csv.get("created_at"),
            "role": "fallback station status/type fields; snapshot may be older",
        })

    csv_resource = next(
        (
            item for item in resources
            if "OBSERVATIONS_Liste_Stations_Obs" in (item.get("title") or "")
            and (item.get("url") or "")
        ),
        None,
    )
    if csv_resource:
        raw = fetch_bytes(csv_resource["url"], "text/csv")
        text = raw.decode("utf-8-sig")
        try:
            dialect = csv.Sniffer().sniff(text[:8192], delimiters=";,\t")
        except csv.Error:
            dialect = csv.excel
        for row in csv.DictReader(io.StringIO(text), dialect=dialect):
            station_id, record = station_metadata_record(row)
            if station_id:
                existing = metadata.get(station_id, {})
            metadata[station_id] = {
                key: value if value not in (None, "") else existing.get(key)
                for key, value in record.items()
            }
        source_info["resources"].append({
            "title": csv_resource.get("title"),
            "updated_at": csv_resource.get("last_modified") or csv_resource.get("created_at"),
            "role": "current Météo-France observation station catalogue",
        })

    type5_resource = next(
        (
            item for item in resources
            if "complementaires" in normalized_key(item.get("title") or "")
            and (item.get("url") or "")
        ),
        None,
    )
    if type5_resource:
        payload = json.loads(fetch_bytes(type5_resource["url"], "application/geo+json").decode("utf-8"))
        if isinstance(payload, list):
            features = payload
        else:
            features = payload.get("features") or payload.get("data") or []
        for feature in features:
            if not isinstance(feature, dict):
                continue
            properties = feature.get("properties") or feature
            station_id, record = station_metadata_record(properties)
            if station_id:
                record["station_type"] = record.get("station_type") or "5"
                metadata[station_id] = {**metadata.get(station_id, {}), **record}
        source_info["resources"].append({
            "title": type5_resource.get("title"),
            "updated_at": type5_resource.get("last_modified") or type5_resource.get("created_at"),
        })
    return metadata, source_info


def build_report(summary: dict, catalogue: dict, station_metadata: dict | None = None,
                 metadata_source: dict | None = None) -> dict:
    station_metadata = station_metadata or {}
    warnings = []
    city_reports = []
    for city in summary.get("cities", []):
        candidates = city.get("station_candidates") or []
        station_rows = city.get("station_observations") or []
        rows_by_id = {row.get("station_id"): row for row in station_rows}
        missing = []
        station_reports = []
        for candidate in candidates:
            station_id = candidate.get("id")
            row = rows_by_id.get(station_id)
            has_recent_observations = bool(
                row and row.get("observation_status") == "ok"
                and row.get("observation_count_loaded")
            )
            if not has_recent_observations:
                missing.append(station_id or "identifiant inconnu")
            metadata = station_metadata.get(str(station_id), {})
            station_report = {
                "station_id": station_id,
                "name": candidate.get("name") or metadata.get("name"),
                "is_open": metadata.get("is_open"),
                "station_type": metadata.get("station_type"),
                "station_type_label": STATION_TYPE_LABELS.get(str(metadata.get("station_type"))),
                "is_hourly": metadata.get("is_hourly"),
                "start_date": metadata.get("start_date"),
                "end_date": metadata.get("end_date"),
                "has_recent_observations": has_recent_observations,
            }
            station_reports.append(station_report)

        city_warnings = []
        if len(candidates) < 2:
            city_warnings.append(f"{len(candidates)} station(s) candidate(s), 2 attendues.")
        if missing:
            city_warnings.append("Observations absentes ou non récentes pour : " + ", ".join(missing))
        for station in station_reports:
            sid = station["station_id"]
            if station["is_open"] is False:
                city_warnings.append(f"Station {sid} déclarée fermée dans les métadonnées Météo-France.")
            elif station["is_open"] is True and not station["has_recent_observations"]:
                city_warnings.append(f"Station {sid} déclarée ouverte, mais sans observation récente dans l'archive contrôlée.")
            if station["station_type"] == "5":
                city_warnings.append(
                    f"Station {sid} de type 5 : données non expertisées ou expertise non garantie, disponibilité occasionnelle."
                )
            if station["station_type"] in {"3", "4"}:
                city_warnings.append(
                    f"Station {sid} de type {station['station_type']} : {station['station_type_label']}."
                )
            if station["is_hourly"] is False:
                city_warnings.append(f"Station {sid} non répertoriée comme productrice de mesures horaires.")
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
            "station_metadata": station_reports,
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
            warnings.append(
                f"Corse {department}: aucun fichier horaire trouvé pour 2A/2B ou ancien code 20 dans les deux catalogues Météo-France."
            )
    return {
        "updated_at": summary.get("updated_at"),
        "station_metadata_source": metadata_source or {},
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
    metadata = {}
    metadata_source = {}
    try:
        metadata, metadata_source = station_metadata_catalogue()
        print(f"Métadonnées de stations chargées : {len(metadata)} identifiants.")
    except Exception as error:
        print(f"::warning::Métadonnées des stations indisponibles : {error}")
    report = build_report(summary, corsica_catalogue(), metadata, metadata_source)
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
