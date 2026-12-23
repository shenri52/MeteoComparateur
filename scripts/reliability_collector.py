#!/usr/bin/env python3
"""Scheduled, append-only weather forecast verification collector.

The runner downloads observations transiently. Only forecast snapshots (7 days)
and compact cumulative statistics are committed to the repository.
"""
from __future__ import annotations

import csv
import gzip
import io
import json
import math
import re
import sys
import tempfile
import urllib.parse
import urllib.request
from collections import defaultdict
from concurrent.futures import ThreadPoolExecutor, as_completed
from datetime import datetime, timedelta, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CONFIG = ROOT / "config/reliability-cities.json"
ARCHIVE = ROOT / "data/reliability-forecasts.json.gz"
LEGACY_ARCHIVE = ROOT / "data/reliability-forecasts.json"
SUMMARY = ROOT / "data/reliability-summary.json"
METEOFRANCE_HOURLY_DATASET = "https://www.data.gouv.fr/api/1/datasets/donnees-climatologiques-de-base-horaires/"
USER_AGENT = "MeteoComparateur-reliability/1.0 (https://github.com/shenri52/MeteoComparateur)"
MODELS = [
    ("Météo-France AROME HD", "meteofrance_arome_france_hd"),
    ("DWD ICON EU", "icon_eu"),
]
RETENTION_DAYS = 7
OBSERVATION_DELAY_HOURS = 96
MIN_STATION_DISTANCE_KM = 80.0
MIN_SAMPLES_FOR_RANKING = 24
RESOURCE_INDEX_CACHE = None
DEPARTMENT_FILE_CACHE = Path(tempfile.mkdtemp(prefix="meteo-departments-"))


def request(url: str, accept: str = "application/json") -> bytes:
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT, "Accept": accept})
    with urllib.request.urlopen(req, timeout=60) as response:
        return response.read()


def load_json(path: Path, default):
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError):
        return default


def load_forecast_archive(path=ARCHIVE, legacy_path=LEGACY_ARCHIVE):
    """Read the compressed archive, migrating transparently from the legacy JSON file."""
    if path.exists():
        with gzip.open(path, "rt", encoding="utf-8") as stream:
            archive = json.load(stream)
    elif legacy_path.exists():
        archive = load_json(legacy_path, {"version": 1, "records": []})
    else:
        archive = {"version": 1, "records": []}
    if not isinstance(archive, dict) or not isinstance(archive.get("records"), list):
        raise RuntimeError("Archive des prévisions invalide : structure JSON inattendue.")
    return archive


def write_forecast_archive(records, now, path=ARCHIVE, legacy_path=LEGACY_ARCHIVE):
    """Persist compact gzip JSON and remove the uncompressed legacy file after migration."""
    path.parent.mkdir(parents=True, exist_ok=True)
    payload = {
        "version": 1, "updated_at": now.isoformat(), "retention_days": RETENTION_DAYS,
        "records": records,
    }
    encoded = (json.dumps(payload, ensure_ascii=False, separators=(",", ":")) + "\n").encode("utf-8")
    path.write_bytes(gzip.compress(encoded, compresslevel=9, mtime=0))
    if legacy_path.exists():
        legacy_path.unlink()


def prune_forecast_records(records, now, retention_days=RETENTION_DAYS):
    """Keep only raw forecast snapshots inside the configured retention window."""
    cutoff = now - timedelta(days=retention_days)
    kept = []
    for record in records:
        try:
            issued = datetime.fromisoformat(record["issued_at"].replace("Z", "+00:00"))
        except (KeyError, TypeError, ValueError):
            continue
        if issued.tzinfo is None:
            issued = issued.replace(tzinfo=timezone.utc)
        if issued >= cutoff:
            kept.append(record)
    return kept


def distance_km(a_lat, a_lon, b_lat, b_lon):
    radius = 6371.0
    p1, p2 = math.radians(a_lat), math.radians(b_lat)
    dp = math.radians(b_lat - a_lat)
    dl = math.radians(b_lon - a_lon)
    value = math.sin(dp / 2) ** 2 + math.cos(p1) * math.cos(p2) * math.sin(dl / 2) ** 2
    return radius * 2 * math.atan2(math.sqrt(value), math.sqrt(1 - value))


def _float(value):
    try:
        number = float(value)
        return number if math.isfinite(number) else None
    except (TypeError, ValueError):
        return None


def fetch_dataset_resources(url):
    global RESOURCE_INDEX_CACHE
    if RESOURCE_INDEX_CACHE is None:
        payload = json.loads(request(url))
        RESOURCE_INDEX_CACHE = payload.get("resources") or []
    return RESOURCE_INDEX_CACHE


def department_hourly_resource(department):
    resources = fetch_dataset_resources(METEOFRANCE_HOURLY_DATASET)
    current_year = datetime.now(timezone.utc).year
    preferred = f"{current_year - 1}-{current_year}"
    department_code = str(department).strip().upper()
    if department_code.isdigit():
        department_code = f"{int(department_code):02d}"
    prefix = f"HOR_departement_{department_code}_periode_"
    candidates = []
    for resource in resources:
        title = (resource.get("title") or "").replace(".csv.gz", "").replace(".gz", "")
        if title.startswith(prefix) and resource.get("url"):
            period = title[len(prefix):]
            score = 0 if period == preferred else 1 if period.startswith(f"{current_year // 10 * 10}-") else 2
            candidates.append((score, title, resource["url"]))
    if not candidates:
        raise RuntimeError(f"Aucun CSV horaire Météo-France trouvé pour le département {department}.")
    candidates.sort()
    return candidates[0][1], candidates[0][2]



def department_codes_for_city(city):
    """Return source file codes, mapping Corsican departments to legacy code 20."""
    primary = str(city.get("department_code") or city.get("department", "").split("(")[-1].split(")")[0]).strip().upper()
    configured = [primary] + list(city.get("neighbor_departments") or [])
    result = []
    for value in configured:
        code = str(value).strip().upper()
        if code in {"2A", "2B"}:
            # Météo-France publishes the shared Corsica hourly archive as department 20.
            code = "20"
        elif code.isdigit():
            code = f"{int(code):02d}"
        if code and code not in result:
            result.append(code)
    return result


def collect_city_observations(city):
    """Merge station metadata and observations from the city and adjacent departments."""
    codes = department_codes_for_city(city)
    if not codes:
        raise RuntimeError(f"Aucun code département pour {city.get('name', 'ville inconnue')}.")
    stations_by_id, observations_by_station, files, errors = {}, {}, [], []
    for index, code in enumerate(codes):
        try:
            cache_path = DEPARTMENT_FILE_CACHE / (code + ".csv.gz")
            if cache_path.exists():
                body = cache_path.read_bytes()
                resource_name, _ = department_hourly_resource(code)
            else:
                resource_name, resource_url = department_hourly_resource(code)
                body = request(resource_url, "application/gzip, text/csv, */*")
                cache_path.write_bytes(body)
            stations, observations = parse_meteofrance_hourly(body)
            files.append({"department_code": code, "resource": resource_name})
            for station in stations:
                stations_by_id.setdefault(station["id"], station)
            for station_id, rows in observations.items():
                observations_by_station.setdefault(station_id, {}).update(rows)
        except Exception as error:
            message = f"Département {code}: {str(error)[:250]}"
            if index == 0:
                raise RuntimeError(message) from error
            errors.append(message)
    if not stations_by_id:
        raise RuntimeError(f"Aucune station Météo-France trouvée pour {city.get('name', 'ville inconnue')}.")
    return list(stations_by_id.values()), observations_by_station, files, errors

def _load_department_metadata(code):
    """Download a department CSV once and extract station metadata only."""
    resource_name, resource_url = department_hourly_resource(code)
    cache_path = DEPARTMENT_FILE_CACHE / (code + ".csv.gz")
    if cache_path.exists():
        body = cache_path.read_bytes()
    else:
        body = request(resource_url, "application/gzip, text/csv, */*")
        cache_path.write_bytes(body)
    stations, _ = parse_meteofrance_hourly(body, observation_station_ids=set())
    return resource_name, cache_path, stations


def _load_department_observations(code, cache_path, station_ids):
    """Read observations only for the stations selected for nearby communes."""
    if not station_ids:
        return {}
    body = cache_path.read_bytes()
    _, observations = parse_meteofrance_hourly(body, observation_station_ids=station_ids)
    return observations


def collect_national_observations(cities):
    """Load each department CSV once for metadata and once for selected station rows."""
    city_departments = {city["id"]: department_codes_for_city(city) for city in cities}
    departments = sorted({code for codes in city_departments.values() for code in codes})
    # Warm the catalogue once before parallel department downloads.
    fetch_dataset_resources(METEOFRANCE_HOURLY_DATASET)
    print(
        f"Stations nationales : {len(cities)} communes, {len(departments)} fichiers départementaux.",
        flush=True,
    )

    loaded = {}
    department_errors = {}
    with ThreadPoolExecutor(max_workers=6) as executor:
        futures = {executor.submit(_load_department_metadata, code): code for code in departments}
        for index, future in enumerate(as_completed(futures), start=1):
            code = futures[future]
            try:
                resource_name, cache_path, stations = future.result()
                loaded[code] = {
                    "resource": resource_name,
                    "path": cache_path,
                    "stations": stations,
                }
            except Exception as error:
                department_errors[code] = str(error)[:250]
            if index % 10 == 0 or index == len(futures):
                print(
                    f"Fichiers départementaux traités : {index}/{len(futures)}",
                    flush=True,
                )

    station_department = {}
    city_candidates = {}
    station_ids_by_department = defaultdict(set)
    for city in cities:
        city_id = city["id"]
        codes = city_departments[city_id]
        # A missing primary-department file must not abort the whole national run.
        # Nearby departments may still provide valid stations; otherwise the city
        # remains in the output with an explicit no-observation status.
        stations_by_id = {}
        for code in codes:
            department = loaded.get(code)
            if not department:
                continue
            for station in department["stations"]:
                stations_by_id.setdefault(station["id"], station)
                station_department.setdefault(station["id"], code)
        candidates = nearest_stations(city, list(stations_by_id.values()))
        city_candidates[city_id] = candidates
        for candidate in candidates:
            code = station_department.get(candidate["id"])
            if code:
                station_ids_by_department[code].add(candidate["id"])

    observations_by_station = {}
    observation_errors = {}
    departments_to_parse = [
        (code, loaded[code]["path"], station_ids)
        for code, station_ids in station_ids_by_department.items()
        if code in loaded and station_ids
    ]
    with ThreadPoolExecutor(max_workers=6) as executor:
        futures = {
            executor.submit(_load_department_observations, code, path, station_ids): code
            for code, path, station_ids in departments_to_parse
        }
        for index, future in enumerate(as_completed(futures), start=1):
            code = futures[future]
            try:
                observations_by_station.update(future.result())
            except Exception as error:
                observation_errors[code] = str(error)[:250]
            if index % 10 == 0 or index == len(futures):
                print(
                    f"Fichiers d'observations filtrés : {index}/{len(futures)}",
                    flush=True,
                )

    result = {}
    for city in cities:
        city_id = city["id"]
        codes = city_departments[city_id]
        files = [
            {"department_code": code, "resource": loaded[code]["resource"]}
            for code in codes if code in loaded
        ]
        errors = [
            f"Département {code}: {department_errors[code]}"
            for code in codes if code in department_errors
        ]
        errors.extend(
            f"Observations département {code}: {observation_errors[code]}"
            for code in codes if code in observation_errors
        )
        candidates = city_candidates[city_id]
        result[city_id] = {
            "stations": candidates,
            "station_candidates": candidates,
            "observations": {
                candidate["id"]: observations_by_station.get(candidate["id"], {})
                for candidate in candidates
            },
            "files": files,
            "errors": errors,
        }
    return result


def is_metropolitan_department(code):
    """Return True for metropolitan French departments, including Corsica."""
    code = str(code or "").strip().upper()
    if code in {"2A", "2B"}:
        return True
    if not code.isdigit():
        return False
    number = int(code)
    return 1 <= number <= 95 and number != 20


def build_reference_cities(config):
    """Select one representative central commune per metropolitan department."""
    params = urllib.parse.urlencode({
        "fields": "nom,code,codeDepartement,centre,population",
        "format": "json", "geometry": "centre", "boost": "population",
    })
    communes = json.loads(request("https://geo.api.gouv.fr/communes?" + params))
    grouped = defaultdict(list)
    for commune in communes:
        department = str(commune.get("codeDepartement") or "").strip().upper()
        if not is_metropolitan_department(department):
            continue
        coordinates = (commune.get("centre") or {}).get("coordinates") or []
        if len(coordinates) < 2:
            continue
        lon, lat = _float(coordinates[0]), _float(coordinates[1])
        if lat is None or lon is None:
            continue
        grouped[department].append({
            "code": str(commune.get("code") or ""),
            "name": str(commune.get("nom") or "").strip(),
            "latitude": lat, "longitude": lon,
            "population": int(commune.get("population") or 0),
        })
    if not grouped:
        raise RuntimeError("L'API officielle des communes n'a renvoyé aucune coordonnée métropolitaine exploitable.")

    manual = {}
    for city in config.get("cities", []):
        department = str(city.get("department_code") or "").strip().upper()
        if city.get("enabled", True) and department and department not in manual:
            manual[department] = dict(city)

    centroids = {
        code: (
            sum(item["latitude"] for item in items) / len(items),
            sum(item["longitude"] for item in items) / len(items),
        )
        for code, items in grouped.items()
    }

    result = []
    for department, candidates in sorted(grouped.items()):
        city = manual.get(department)
        if city is None:
            center_lat, center_lon = centroids[department]
            candidate = min(
                candidates,
                key=lambda item: distance_km(
                    item["latitude"], item["longitude"], center_lat, center_lon
                ),
            )
            city = {
                "id": "auto-{}-{}".format(department, candidate["code"]),
                "name": candidate["name"],
                "department": "Département {}".format(department),
                "department_code": department,
                "latitude": candidate["latitude"],
                "longitude": candidate["longitude"],
                "timezone": "Europe/Paris",
                "enabled": True,
            }

        nearby = sorted(
            (
                distance_km(city["latitude"], city["longitude"], *centroids[other]),
                other,
            )
            for other in centroids if other != department
        )
        if not city.get("neighbor_departments"):
            city["neighbor_departments"] = [code for _, code in nearby[:2]]
        city["department_code"] = department
        city.setdefault("timezone", "Europe/Paris")
        city["enabled"] = True
        result.append(city)

    return result

def parse_meteofrance_datetime(value):
    digits = re.sub(r"\D", "", value or "")
    for fmt, length in (("%Y%m%d%H%M%S", 14), ("%Y%m%d%H%M", 12), ("%Y%m%d%H", 10)):
        if len(digits) >= length:
            try:
                return datetime.strptime(digits[:length], fmt).replace(tzinfo=timezone.utc)
            except ValueError:
                pass
    return None


def quality_ok(row, key):
    quality = (row.get("Q" + key) or row.get(("Q" + key).lower()) or "").strip()
    return not quality or quality in {"0", "1", "9"}


def parse_meteofrance_hourly(body, observation_station_ids=None):
    if body[:2] == b"\x1f\x8b":
        body = gzip.decompress(body)
    text = body.decode("utf-8-sig", errors="replace")
    sample = text[:4096]
    delimiter = ";" if sample.count(";") >= sample.count(",") else ","
    rows = csv.DictReader(io.StringIO(text), delimiter=delimiter)
    stations, observations = {}, {}
    cutoff = datetime.now(timezone.utc) - timedelta(days=RETENTION_DAYS + 2)
    for row in rows:
        station_id = (row.get("NUM_POSTE") or row.get("num_poste") or "").strip()
        lat = _float(row.get("LAT") or row.get("lat"))
        lon = _float(row.get("LON") or row.get("lon"))
        if not station_id or lat is None or lon is None:
            continue
        stations[station_id] = {
            "id": station_id,
            "name": (row.get("NOM_USUEL") or row.get("nom_usuel") or station_id).strip(),
            "latitude": lat, "longitude": lon,
            "elevation_m": _float(row.get("ALTI") or row.get("alti")),
            "source": "Météo-France / data.gouv.fr",
        }
        if observation_station_ids is not None and station_id not in observation_station_ids:
            continue
        stamp = parse_meteofrance_datetime(row.get("AAAAMMJJHH") or row.get("DATE") or row.get("date"))
        if stamp is None or stamp < cutoff:
            continue
        temp_raw = _float(row.get("T") or row.get("t"))
        wind_raw = _float(row.get("FF") or row.get("ff"))
        rain_raw = _float(row.get("RR1") or row.get("rr1") or row.get("RR") or row.get("rr"))
        temp = temp_raw if temp_raw is not None and quality_ok(row, "T") and temp_raw > -90 else None
        wind = wind_raw * 3.6 if wind_raw is not None and quality_ok(row, "FF") and wind_raw >= 0 else None
        rain = rain_raw if rain_raw is not None and quality_ok(row, "RR1") and rain_raw >= 0 else None
        if temp is not None or wind is not None or rain is not None:
            observations.setdefault(station_id, {})[stamp.replace(minute=0, second=0, microsecond=0)] = {
                "temperature_c": temp, "wind_kmh": wind, "precipitation_mm": rain,
            }
    if not stations:
        raise RuntimeError("CSV Météo-France inattendu : colonnes NUM_POSTE/LAT/LON introuvables.")
    return list(stations.values()), observations


def nearest_stations(city, stations):
    ranked = sorted(
        ((distance_km(city["latitude"], city["longitude"], station["latitude"], station["longitude"]), station)
         for station in stations),
        key=lambda item: item[0],
    )
    return [
        {**station, "distance_km": round(distance, 1)}
        for distance, station in ranked[:2] if distance <= MIN_STATION_DISTANCE_KM
    ]

def choose_reference_station(city, candidates):
    """Return the configured station, or the nearest candidate by default.

    An invalid explicit selection is an error: silently switching stations would
    mix scores from different observation references.
    """
    if not candidates:
        return None
    selected_id = str(city.get("reference_station_id") or "").strip()
    if not selected_id:
        return candidates[0]
    selected = next((station for station in candidates if station["id"] == selected_id), None)
    if selected is None:
        available = ", ".join(station["id"] for station in candidates)
        raise ValueError(
            f"Station de référence {selected_id} absente des deux candidates "
            f"pour {city['name']} (candidates : {available})."
        )
    return selected


def fetch_model(city, model_id, issued_at):
    query = urllib.parse.urlencode({
        "latitude": city["latitude"],
        "longitude": city["longitude"],
        "hourly": "temperature_2m,wind_speed_10m,precipitation",
        "models": model_id,
        "forecast_days": 2,
        "timezone": "UTC",
        "wind_speed_unit": "kmh",
        "precipitation_unit": "mm",
    })
    payload = json.loads(request("https://api.open-meteo.com/v1/forecast?" + query))
    hourly = payload.get("hourly") or {}
    times = hourly.get("time") or []
    temperatures = hourly.get("temperature_2m") or []
    winds = hourly.get("wind_speed_10m") or []
    precipitation = hourly.get("precipitation") or []
    result = []
    for index, value in enumerate(times):
        try:
            valid = datetime.fromisoformat(value.replace("Z", "+00:00")).astimezone(timezone.utc)
        except (ValueError, TypeError):
            continue
        temp = _float(temperatures[index]) if index < len(temperatures) else None
        wind = _float(winds[index]) if index < len(winds) else None
        rain = _float(precipitation[index]) if index < len(precipitation) else None
        result.append({
            "valid_at": valid.isoformat(),
            "temperature_c": temp,
            "wind_kmh": wind,
            "precipitation_mm": rain,
            "precipitation_start_at": (valid - timedelta(hours=1)).isoformat(),
            "precipitation_end_at": valid.isoformat(),
        })
    if not result:
        raise RuntimeError(f"Open-Meteo n'a renvoyé aucune échéance pour {model_id}.")
    return result


def fetch_met_norway(city):
    query = urllib.parse.urlencode({"lat": city["latitude"], "lon": city["longitude"]})
    url = "https://api.met.no/weatherapi/locationforecast/2.0/compact?" + query
    req = urllib.request.Request(url, headers={
        "User-Agent": "MeteoComparateur/0.13.2 github.com/shenri52/MeteoComparateur",
        "Accept": "application/json",
    })
    with urllib.request.urlopen(req, timeout=60) as response:
        payload = json.loads(response.read())
    rows = (payload.get("properties") or {}).get("timeseries") or []
    forecasts = []
    for row in rows:
        try:
            valid = datetime.fromisoformat(row["time"].replace("Z", "+00:00")).astimezone(timezone.utc)
            details = row["data"]["instant"]["details"]
        except (KeyError, TypeError, ValueError):
            continue
        wind_ms = _float(details.get("wind_speed"))
        next_hour = row.get("data", {}).get("next_1_hours") or {}
        next_details = next_hour.get("details") or {}
        forecasts.append({
            "valid_at": valid.isoformat(),
            "temperature_c": _float(details.get("air_temperature")),
            "wind_kmh": wind_ms * 3.6 if wind_ms is not None else None,
            "precipitation_mm": _float(next_details.get("precipitation_amount")),
            "precipitation_start_at": valid.isoformat(),
            "precipitation_end_at": (valid + timedelta(hours=1)).isoformat(),
        })
    if not forecasts:
        raise RuntimeError("MET Norway n'a renvoyé aucune échéance horaire.")
    return forecasts


def fetch_forecasts_for_cities(cities, issued_at, city_data):
    """Fetch provider forecasts concurrently instead of serializing hundreds of requests."""
    forecasts = {city["id"]: {} for city in cities}
    errors = {city["id"]: [] for city in cities}
    tasks = []
    for city in cities:
        if not city_data[city["id"]]["station_candidates"]:
            continue
        for label, model_id in MODELS:
            tasks.append((city, label, fetch_model, (city, model_id, issued_at)))
        tasks.append((city, "MET Norway / ECMWF", fetch_met_norway, (city,)))

    print(f"Récupération des prévisions : {len(tasks)} appels répartis sur 8 connexions.", flush=True)
    with ThreadPoolExecutor(max_workers=8) as executor:
        futures = {
            executor.submit(function, *args): (city["id"], label)
            for city, label, function, args in tasks
        }
        for index, future in enumerate(as_completed(futures), start=1):
            city_id, label = futures[future]
            try:
                forecasts[city_id][label] = future.result()
            except Exception as error:
                errors[city_id].append({"model": label, "error": str(error)[:300]})
            if index % 25 == 0 or index == len(futures):
                print(
                    f"Appels météo terminés : {index}/{len(futures)}",
                    flush=True,
                )
    return forecasts, errors



RAIN_EVENT_THRESHOLD_MM = 0.1
MIN_RAIN_EVENTS_FOR_RANKING = 12


def empty_event_stats():
    return {"n": 0, "hits": 0, "misses": 0, "false_alarms": 0}


def add_event_score(stats, forecast_rain, actual_rain):
    forecast_wet = forecast_rain >= RAIN_EVENT_THRESHOLD_MM
    observed_wet = actual_rain >= RAIN_EVENT_THRESHOLD_MM
    if not forecast_wet and not observed_wet:
        return
    stats["n"] += 1
    if forecast_wet and observed_wet:
        stats["hits"] += 1
    elif forecast_wet:
        stats["false_alarms"] += 1
    else:
        stats["misses"] += 1


def event_metric(value):
    samples = value["n"]
    events = value["hits"] + value["misses"] + value["false_alarms"]
    return {
        "samples": samples,
        "hits": value["hits"],
        "misses": value["misses"],
        "false_alarms": value["false_alarms"],
        "csi": round(value["hits"] / events, 3) if events >= MIN_RAIN_EVENTS_FOR_RANKING else None,
    }


def add_error(bucket, field, error):
    if error is None:
        return
    bucket[field]["n"] += 1
    bucket[field]["abs_sum"] += abs(error)
    bucket[field]["sum"] += error
    bucket[field]["sq_sum"] += error * error


def score_records(records, observations, city_id, city_name, station, already_scored):
    aggregates = defaultdict(lambda: {
        "temperature": {"n": 0, "abs_sum": 0.0, "sum": 0.0, "sq_sum": 0.0},
        "wind": {"n": 0, "abs_sum": 0.0, "sum": 0.0, "sq_sum": 0.0},
        "precipitation": {"n": 0, "abs_sum": 0.0, "sum": 0.0, "sq_sum": 0.0},
        "precipitation_event": empty_event_stats(),
        "precipitation_event_0_6h": empty_event_stats(),
        "precipitation_event_6_24h": empty_event_stats(),
    })
    scored = set(already_scored)
    new_scored = set()
    now = datetime.now(timezone.utc)
    for record in records:
        issue = datetime.fromisoformat(record["issued_at"].replace("Z", "+00:00"))
        for model, hours in record.get("models", {}).items():
            for hour in hours:
                valid = datetime.fromisoformat(hour["valid_at"].replace("Z", "+00:00"))
                lead = (valid - issue).total_seconds() / 3600
                if lead < 0 or lead > 24 or valid > now - timedelta(hours=OBSERVATION_DELAY_HOURS):
                    continue
                observed = observations.get(valid.replace(minute=0, second=0, microsecond=0))
                base_key = "|".join((city_id, station["id"], model, issue.isoformat(), valid.isoformat()))
                month = valid.strftime("%Y-%m")
                bucket = aggregates[(city_id, city_name, station["id"], station["name"], model, month)]
                if observed is not None:
                    for field, forecast_key in (("temperature", "temperature_c"), ("wind", "wind_kmh")):
                        key = base_key + "|" + field
                        if key in scored:
                            continue
                        forecast = hour.get(forecast_key)
                        actual = observed.get(forecast_key)
                        if forecast is not None and actual is not None:
                            add_error(bucket, field, forecast - actual)
                            scored.add(key)
                            new_scored.add(key)
                rain_key = base_key + "|precipitation"
                try:
                    end_at = datetime.fromisoformat((hour.get("precipitation_end_at") or hour["valid_at"]).replace("Z", "+00:00")).astimezone(timezone.utc)
                    start_at = datetime.fromisoformat(hour["precipitation_start_at"].replace("Z", "+00:00")).astimezone(timezone.utc)
                except (ValueError, TypeError, KeyError, AttributeError):
                    end_at = start_at = None
                if start_at is not None and end_at is not None and end_at - start_at == timedelta(hours=1):
                    rain_observation = observations.get(end_at.replace(minute=0, second=0, microsecond=0))
                    forecast_rain = hour.get("precipitation_mm")
                    actual_rain = rain_observation.get("precipitation_mm") if rain_observation else None
                    if forecast_rain is not None and actual_rain is not None:
                        if rain_key not in scored:
                            add_error(bucket, "precipitation", forecast_rain - actual_rain)
                            scored.add(rain_key)
                            new_scored.add(rain_key)
                        event_key = base_key + "|precipitation_event"
                        if event_key not in scored:
                            add_event_score(bucket["precipitation_event"], forecast_rain, actual_rain)
                            lead_field = "precipitation_event_0_6h" if lead <= 6 else "precipitation_event_6_24h"
                            add_event_score(bucket[lead_field], forecast_rain, actual_rain)
                            scored.add(event_key)
                            new_scored.add(event_key)
    return aggregates, new_scored


def metric(value):
    n = value["n"]
    if not n:
        return {"samples": 0, "mae": None, "bias": None, "rmse": None}
    return {
        "samples": n,
        "mae": round(value["abs_sum"] / n, 3),
        "bias": round(value["sum"] / n, 3),
        "rmse": round(math.sqrt(value["sq_sum"] / n), 3),
    }


def main():
    config = load_json(CONFIG, {})
    cities = build_reference_cities(config)
    if not cities:
        raise RuntimeError("Aucune commune de référence disponible pour la collecte.")

    now = datetime.now(timezone.utc).replace(minute=0, second=0, microsecond=0)
    issued_at = now.isoformat()
    archive = load_forecast_archive()
    records = archive.get("records", [])
    city_status = []
    persisted = load_json(ROOT / "data/reliability-aggregates.json", {"version": 1, "monthly": {}})
    already_scored = set(persisted.get("scored_keys", []))
    for entry in persisted.get("monthly", {}).values():
        entry.setdefault("precipitation", {"n": 0, "abs_sum": 0.0, "sum": 0.0, "sq_sum": 0.0})
        entry.setdefault("precipitation_event", empty_event_stats())
        entry.setdefault("precipitation_event_0_6h", empty_event_stats())
        entry.setdefault("precipitation_event_6_24h", empty_event_stats())
    all_aggregates = defaultdict(lambda: {})
    national_data = collect_national_observations(cities)
    forecasts_by_city, forecast_errors = fetch_forecasts_for_cities(cities, now, national_data)
    print("Prévisions et observations récupérées ; consolidation des scores.", flush=True)

    for city in cities:
        city_id = city["id"]
        departments = department_codes_for_city(city)
        city_data = national_data[city_id]
        department_observations = city_data["observations"]
        observation_files = city_data["files"]
        department_errors = city_data["errors"]
        candidates = city_data["station_candidates"]
        station = choose_reference_station(city, candidates)
        status = {
            "city_id": city_id, "city": city["name"],
            "latitude": city["latitude"], "longitude": city["longitude"],
            "observation_source": "Météo-France / data.gouv.fr",
            "observation_file": observation_files[0]["resource"] if observation_files else None,
            "observation_files": observation_files,
            "departments_searched": departments,
            "department_errors": department_errors,
            "station_candidates": candidates, "selected_station": station,
            "model_errors": [],
        }
        new_models = forecasts_by_city.get(city_id, {})
        status["model_errors"] = forecast_errors.get(city_id, [])
        if new_models:
            records.append({
                "city_id": city_id, "city": city["name"], "issued_at": issued_at,
                "models": new_models,
            })

        if candidates:
            oldest = now - timedelta(days=RETENTION_DAYS + OBSERVATION_DELAY_HOURS // 24 + 2)
            relevant = [
                record for record in records
                if record.get("city_id") == city_id and
                datetime.fromisoformat(record["issued_at"].replace("Z", "+00:00")) >= oldest
            ]
            station_observations = []
            total_newly_scored = 0
            for candidate in candidates:
                observations = department_observations.get(candidate["id"], {})
                station_status = {
                    "station_id": candidate["id"],
                    "station_name": candidate["name"],
                    "observation_count_loaded": len(observations),
                    "newly_scored_pairs": 0,
                    "observation_status": "ok" if observations else "no_recent_observations",
                }
                if observations:
                    aggregates, newly_scored = score_records(
                        relevant, observations, city_id, city["name"], candidate, already_scored
                    )
                    for key, values in aggregates.items():
                        month_key = "|".join(str(part) for part in key)
                        target = persisted.setdefault("monthly", {}).setdefault(month_key, {
                            "city_id": key[0], "city": key[1],
                            "station_id": key[2], "station_name": key[3],
                            "provider": key[4], "month": key[5],
                            "temperature": {"n": 0, "abs_sum": 0.0, "sum": 0.0, "sq_sum": 0.0},
                            "wind": {"n": 0, "abs_sum": 0.0, "sum": 0.0, "sq_sum": 0.0},
                            "precipitation": {"n": 0, "abs_sum": 0.0, "sum": 0.0, "sq_sum": 0.0},
                            "precipitation_event": empty_event_stats(),
                            "precipitation_event_0_6h": empty_event_stats(),
                            "precipitation_event_6_24h": empty_event_stats(),
                        })
                        for field in ("temperature", "wind", "precipitation"):
                            for metric_key in ("n", "abs_sum", "sum", "sq_sum"):
                                target[field][metric_key] += values[field][metric_key]
                        for field in ("precipitation_event", "precipitation_event_0_6h", "precipitation_event_6_24h"):
                            for metric_key in ("n", "hits", "misses", "false_alarms"):
                                target[field][metric_key] += values.get(field, empty_event_stats())[metric_key]
                    already_scored.update(newly_scored)
                    station_status["newly_scored_pairs"] = len(newly_scored)
                    total_newly_scored += len(newly_scored)
                station_observations.append(station_status)
            status["station_observations"] = station_observations
            status["newly_scored_pairs"] = total_newly_scored
            selected_observation = next(
                (item for item in station_observations if item["station_id"] == station["id"]),
                None,
            )
            if selected_observation and selected_observation["observation_status"] == "ok":
                status["observation_status"] = "ok"
                status["observation_count_loaded"] = selected_observation["observation_count_loaded"]
            else:
                status["observation_status"] = "selected_station_no_recent_observations"
                status["observation_error"] = (
                    f"Aucun relevé récent exploitable pour la station sélectionnée "
                    f"{station['name']} ({station['id']}). Les deux stations sont toutefois archivées séparément."
                )
        else:
            status["observation_status"] = "no_station_within_80km"
        city_status.append(status)

    records = prune_forecast_records(records, now)
    write_forecast_archive(records, now)

    retained_keys = set()
    station_ids_by_city = {
        item["city_id"]: [candidate["id"] for candidate in item.get("station_candidates", [])]
        for item in city_status
    }
    for record in records:
        issue = record["issued_at"]
        for station_id in station_ids_by_city.get(record["city_id"], []):
            for model, hours in record.get("models", {}).items():
                for hour in hours:
                    retained_keys.add("|".join((record["city_id"], station_id, model, issue, hour["valid_at"], "temperature")))
                    retained_keys.add("|".join((record["city_id"], station_id, model, issue, hour["valid_at"], "wind")))
                    retained_keys.add("|".join((record["city_id"], station_id, model, issue, hour["valid_at"], "precipitation")))
                    retained_keys.add("|".join((record["city_id"], station_id, model, issue, hour["valid_at"], "precipitation_event")))
    persisted["scored_keys"] = sorted(already_scored.intersection(retained_keys))
    (ROOT / "data").mkdir(parents=True, exist_ok=True)
    (ROOT / "data/reliability-aggregates.json").write_text(
        json.dumps(persisted, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8"
    )
    monthly_scores = []
    for values in persisted.get("monthly", {}).values():
        monthly_scores.append({
            "city_id": values["city_id"], "city": values["city"],
            "station_id": values.get("station_id"), "station_name": values.get("station_name"),
            "provider": values["provider"], "month": values["month"],
            "temperature": metric(values["temperature"]), "wind": metric(values["wind"]),
            "precipitation": metric(values["precipitation"]),
            "precipitation_event": event_metric(values.get("precipitation_event", empty_event_stats())),
            "precipitation_event_0_6h": event_metric(values.get("precipitation_event_0_6h", empty_event_stats())),
            "precipitation_event_6_24h": event_metric(values.get("precipitation_event_6_24h", empty_event_stats())),
        })
    city_totals = defaultdict(lambda: {
        "temperature": {"n": 0, "abs_sum": 0.0, "sum": 0.0, "sq_sum": 0.0},
        "wind": {"n": 0, "abs_sum": 0.0, "sum": 0.0, "sq_sum": 0.0},
        "precipitation": {"n": 0, "abs_sum": 0.0, "sum": 0.0, "sq_sum": 0.0},
        "precipitation_event": empty_event_stats(),
        "precipitation_event_0_6h": empty_event_stats(),
        "precipitation_event_6_24h": empty_event_stats(),
    })
    for values in persisted.get("monthly", {}).values():
        target = city_totals[(
            values["city_id"], values["city"], values.get("station_id"),
            values.get("station_name"), values["provider"]
        )]
        for field in ("temperature", "wind", "precipitation"):
            for metric_key in ("n", "abs_sum", "sum", "sq_sum"):
                target[field][metric_key] += values[field][metric_key]
        for field in ("precipitation_event", "precipitation_event_0_6h", "precipitation_event_6_24h"):
            source_stats = values.get(field, empty_event_stats())
            for metric_key in ("n", "hits", "misses", "false_alarms"):
                target[field][metric_key] += source_stats[metric_key]
    general_scores = []
    for (city_id, city_name, station_id, station_name, provider), values in city_totals.items():
        temp_result = metric(values["temperature"])
        wind_result = metric(values["wind"])
        rain_result = metric(values["precipitation"])
        general_scores.append({
            "city_id": city_id, "city": city_name,
            "station_id": station_id, "station_name": station_name,
            "provider": provider,
            "temperature_mae_equal_city": temp_result["mae"] if temp_result["samples"] >= MIN_SAMPLES_FOR_RANKING else None,
            "temperature_samples": temp_result["samples"],
            "temperature_cities": 1 if temp_result["samples"] >= MIN_SAMPLES_FOR_RANKING else 0,
            "wind_mae_equal_city": wind_result["mae"] if wind_result["samples"] >= MIN_SAMPLES_FOR_RANKING else None,
            "wind_samples": wind_result["samples"],
            "wind_cities": 1 if wind_result["samples"] >= MIN_SAMPLES_FOR_RANKING else 0,
            "precipitation_mae_equal_city": rain_result["mae"] if rain_result["samples"] >= MIN_SAMPLES_FOR_RANKING else None,
            "precipitation_samples": rain_result["samples"],
            "precipitation_cities": 1 if rain_result["samples"] >= MIN_SAMPLES_FOR_RANKING else 0,
            "precipitation_event": event_metric(values.get("precipitation_event", empty_event_stats())),
            "precipitation_event_0_6h": event_metric(values.get("precipitation_event_0_6h", empty_event_stats())),
            "precipitation_event_6_24h": event_metric(values.get("precipitation_event_6_24h", empty_event_stats())),
        })
    summary = {
        "schema_version": 2,
        "updated_at": now.isoformat(),
        "collection_interval_hours": 6,
        "observation_delay_hours": OBSERVATION_DELAY_HOURS,
        "raw_retention_days": RETENTION_DAYS,
        "minimum_samples_for_ranking": MIN_SAMPLES_FOR_RANKING,
        "rain_event_threshold_mm": RAIN_EVENT_THRESHOLD_MM,
        "minimum_rain_events_for_ranking": MIN_RAIN_EVENTS_FOR_RANKING,
        "station_selection": "Les deux stations Météo-France les plus proches (80 km maximum) sont évaluées séparément. L'application peut choisir localement la station dont elle affiche les scores ; reference_station_id définit la station par défaut.",
        "method": "Scores calculés séparément pour chacune des deux stations candidates, sur échéances horaires communes, observations Météo-France CSV en UTC avec contrôle qualité et délai de 96 h. Température, vent et cumul de pluie : MAE/biais/RMSE. Pluie événementielle : CSI (hits / hits + misses + fausses alertes), seuil 0,1 mm, heures sèches correctes exclues, séparé en échéances 0-6 h et 6-24 h. Les moyennes nationales donnent le même poids à chaque ville.",
        "cities": city_status,
        "general_scores": general_scores,
        "monthly_scores": monthly_scores,
    }
    SUMMARY.parent.mkdir(parents=True, exist_ok=True)
    SUMMARY.write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Collecte terminée : {len(cities)} ville(s), {len(records)} exécutions conservées.")
    for item in city_status:
        print(f"- {item['city']}: Météo-France={item.get('observation_status')}, départements={','.join(item.get('departments_searched', []))}, stations={len(item.get('station_candidates', []))}, erreurs modèles={len(item['model_errors'])}")
        for error in item.get("department_errors", []):
            print(f"  Avertissement source voisine: {error}")
        for error in item.get("model_errors", []):
            print(f"  Modèle {error['model']}: {error['error']}")
        if item.get("observation_error"):
            print(f"  Observations: {item['observation_error']}")


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"ERREUR COLLECTE: {exc}", file=sys.stderr)
        raise
