import sys
import tempfile
import unittest
from datetime import datetime, timedelta, timezone
from pathlib import Path
from unittest.mock import patch

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import reliability_collector as collector

from reliability_collector import (
    choose_reference_station, score_records, department_codes_for_city, nearest_stations, build_reference_cities, parse_meteofrance_hourly,
)


class CompressedForecastArchiveTests(unittest.TestCase):
    def test_compressed_archive_round_trip_and_legacy_cleanup(self):
        now = datetime(2026, 12, 23, 12, tzinfo=timezone.utc)
        record = {"issued_at": now.isoformat(), "city_id": "test", "models": {}}
        with tempfile.TemporaryDirectory() as temp_dir:
            root = Path(temp_dir)
            compressed = root / "reliability-forecasts.json.gz"
            legacy = root / "reliability-forecasts.json"
            legacy.write_text('{"version":1,"records":[]}', encoding="utf-8")
            collector.write_forecast_archive([record], now, compressed, legacy)
            self.assertTrue(compressed.read_bytes().startswith(b"\\x1f\\x8b"))
            self.assertFalse(legacy.exists())
            loaded = collector.load_forecast_archive(compressed, legacy)
            self.assertEqual(loaded["records"], [record])
            self.assertEqual(loaded["retention_days"], collector.RETENTION_DAYS)

    def test_legacy_json_archive_is_read_before_migration(self):
        with tempfile.TemporaryDirectory() as temp_dir:
            root = Path(temp_dir)
            compressed = root / "reliability-forecasts.json.gz"
            legacy = root / "reliability-forecasts.json"
            legacy.write_text('{"version":1,"records":[{"city_id":"legacy"}]}', encoding="utf-8")
            loaded = collector.load_forecast_archive(compressed, legacy)
            self.assertEqual(loaded["records"], [{"city_id": "legacy"}])


class ForecastRetentionTests(unittest.TestCase):
    def test_retention_keeps_recent_records_and_drops_old_or_invalid_records(self):
        now = datetime(2026, 12, 23, 12, tzinfo=timezone.utc)
        records = [
            {"issued_at": (now - timedelta(days=6)).isoformat()},
            {"issued_at": (now - timedelta(days=8)).isoformat()},
            {"issued_at": "date-invalide"},
            {},
        ]
        kept = collector.prune_forecast_records(records, now, retention_days=7)
        self.assertEqual(len(kept), 1)
        self.assertEqual(kept[0]["issued_at"], records[0]["issued_at"])


class NeighbourDepartmentTests(unittest.TestCase):
    def test_department_list_is_normalized_and_deduplicated(self):
        city = {"department_code": "52", "neighbor_departments": ["10", "021", "52", "88", "88"]}
        self.assertEqual(department_codes_for_city(city), ["52", "10", "21", "88"])

    def test_corsican_departments_share_the_legacy_hourly_file_code(self):
        ajaccio = {"department_code": "2A", "neighbor_departments": ["2B", "06"]}
        bastia = {"department_code": "2B", "neighbor_departments": ["2A", "06"]}
        self.assertEqual(department_codes_for_city(ajaccio), ["20", "06"])
        self.assertEqual(department_codes_for_city(bastia), ["20", "06"])

    def test_nearest_station_can_come_from_neighbouring_department(self):
        city = {"latitude": 48.111, "longitude": 5.139}
        stations = [
            {"id": "far", "name": "Far", "latitude": 48.8, "longitude": 5.1},
            {"id": "near-neighbour", "name": "Near neighbour", "latitude": 48.112, "longitude": 5.140},
            {"id": "near-primary", "name": "Near primary", "latitude": 48.12, "longitude": 5.15},
        ]
        result = nearest_stations(city, stations)
        self.assertEqual([item["id"] for item in result], ["near-neighbour", "near-primary"])


class ReferenceStationSelectionTests(unittest.TestCase):
    def setUp(self):
        self.candidates = [
            {"id": "52469001", "name": "CHAUMONT-SEMOUTIERS", "distance_km": 7.2},
            {"id": "52061002", "name": "BOURDONS_SAPC", "distance_km": 16.6},
        ]

    def test_nearest_station_is_default(self):
        city = {"name": "Chaumont"}
        self.assertEqual(choose_reference_station(city, self.candidates)["id"], "52469001")

    def test_explicit_second_station_is_respected(self):
        city = {"name": "Chaumont", "reference_station_id": "52061002"}
        self.assertEqual(choose_reference_station(city, self.candidates)["id"], "52061002")

    def test_invalid_station_does_not_silently_fallback(self):
        city = {"name": "Chaumont", "reference_station_id": "99999999"}
        with self.assertRaisesRegex(ValueError, "absente des deux candidates"):
            choose_reference_station(city, self.candidates)

    def test_no_candidates_returns_none(self):
        self.assertIsNone(choose_reference_station({"name": "Test"}, []))

    def test_station_scores_are_kept_separate(self):
        issued = datetime.now(timezone.utc).replace(minute=0, second=0, microsecond=0) - timedelta(days=7)
        valid = issued + timedelta(hours=1)
        record = {
            "city_id": "chaumont-52",
            "issued_at": issued.isoformat(),
            "models": {
                "Test model": [{
                    "valid_at": valid.isoformat(),
                    "temperature_c": 12.0,
                    "wind_kmh": 15.0,
                }]
            },
        }
        observations = {
            valid: {"temperature_c": 10.0, "wind_kmh": 12.0}
        }
        first = {"id": "52469001", "name": "CHAUMONT-SEMOUTIERS"}
        second = {"id": "52061002", "name": "BOURDONS_SAPC"}
        first_aggregates, first_keys = score_records(
            [record], observations, "chaumont-52", "Chaumont", first, set()
        )
        second_aggregates, second_keys = score_records(
            [record], observations, "chaumont-52", "Chaumont", second, set()
        )
        self.assertEqual(next(iter(first_aggregates))[2], "52469001")
        self.assertEqual(next(iter(second_aggregates))[2], "52061002")
        self.assertNotEqual(first_keys, second_keys)



class AutomaticReferenceCommuneTests(unittest.TestCase):
    def test_one_central_commune_per_metropolitan_department_and_manual_city_is_kept(self):
        communes = []
        for department, base_lat, base_lon in (("01", 46.0, 5.0), ("02", 49.0, 3.0)):
            for index in range(5):
                communes.append({
                    "code": department + str(index).zfill(3),
                    "nom": "Commune {} {}".format(department, index),
                    "codeDepartement": department,
                    "centre": {"coordinates": [base_lon + index * 0.2, base_lat + index * 0.2]},
                    "population": 10000 - index * 100,
                })
        communes.extend([
            {"code":"97101","nom":"Commune outre-mer","codeDepartement":"971",
             "centre":{"coordinates":[-61.5,16.2]},"population":10000},
            {"code":"97601","nom":"Commune Mayotte","codeDepartement":"976",
             "centre":{"coordinates":[45.2,-12.8]},"population":10000},
        ])
        manual = {
            "id":"chaumont-01","name":"Commune repère","department_code":"01",
            "latitude":46.1,"longitude":5.1,"neighbor_departments":["02"],
        }
        with patch.object(collector,"request",return_value=__import__("json").dumps(communes).encode()):
            result=build_reference_cities({"cities":[manual]})
        self.assertEqual(len(result),2)
        self.assertEqual({city["department_code"] for city in result},{"01","02"})
        self.assertIn("chaumont-01",[city["id"] for city in result])
        automatic=next(city for city in result if city["department_code"]=="02")
        self.assertEqual(automatic["id"],"auto-02-02002")
        self.assertEqual(automatic["name"],"Commune 02 2")
        self.assertEqual(next(city for city in result if city["id"]=="chaumont-01")["neighbor_departments"],["02"])

    def test_metropolitan_department_filter_keeps_corsica_and_excludes_overseas(self):
        self.assertTrue(collector.is_metropolitan_department("2A"))
        self.assertTrue(collector.is_metropolitan_department("2B"))
        self.assertTrue(collector.is_metropolitan_department("52"))
        self.assertFalse(collector.is_metropolitan_department("20"))
        self.assertFalse(collector.is_metropolitan_department("971"))
        self.assertFalse(collector.is_metropolitan_department("976"))


class PrecipitationScoringTests(unittest.TestCase):
    def test_precipitation_is_scored_only_for_a_complete_one_hour_window(self):
        issued = datetime.now(timezone.utc).replace(minute=0, second=0, microsecond=0) - timedelta(days=7)
        valid = issued + timedelta(hours=1)
        record = {
            "issued_at": issued.isoformat(),
            "models": {"Test model": [{
                "valid_at": valid.isoformat(),
                "temperature_c": 12.0,
                "wind_kmh": 15.0,
                "precipitation_mm": 2.0,
                "precipitation_start_at": (valid - timedelta(hours=1)).isoformat(),
                "precipitation_end_at": valid.isoformat(),
            }]},
        }
        observations = {
            valid: {"temperature_c": 10.0, "wind_kmh": 12.0, "precipitation_mm": 1.0}
        }
        station = {"id": "station-1", "name": "Station test"}
        aggregates, _ = score_records([record], observations, "city-1", "Ville test", station, set())
        values = next(iter(aggregates.values()))
        self.assertEqual(values["precipitation"]["n"], 1)
        self.assertEqual(values["precipitation"]["abs_sum"], 1.0)

    def test_precipitation_window_longer_than_one_hour_is_ignored(self):
        issued = datetime.now(timezone.utc).replace(minute=0, second=0, microsecond=0) - timedelta(days=7)
        valid = issued + timedelta(hours=1)
        record = {
            "issued_at": issued.isoformat(),
            "models": {"Test model": [{
                "valid_at": valid.isoformat(),
                "precipitation_mm": 2.0,
                "precipitation_start_at": (valid - timedelta(hours=3)).isoformat(),
                "precipitation_end_at": valid.isoformat(),
            }]},
        }
        aggregates, _ = score_records(
            [record], {valid: {"precipitation_mm": 1.0}},
            "city-1", "Ville test", {"id": "station-1", "name": "Station test"}, set()
        )
        self.assertEqual(next(iter(aggregates.values()))["precipitation"]["n"], 0)



class RainEventScoreTests(unittest.TestCase):
    def test_event_score_ignores_dry_hours_and_splits_by_lead_time(self):
        issued = datetime.now(timezone.utc).replace(minute=0, second=0, microsecond=0) - timedelta(days=7)
        cases = [
            (3, 1.0, 0.6),   # hit, short lead
            (4, 0.0, 0.4),   # miss, short lead
            (12, 0.8, 0.0),  # false alarm, longer lead
            (13, 0.0, 0.0),  # correct dry forecast: excluded from event score
        ]
        hours = []
        observations = {}
        for lead, forecast, actual in cases:
            valid = issued + timedelta(hours=lead)
            hours.append({
                "valid_at": valid.isoformat(),
                "precipitation_mm": forecast,
                "precipitation_start_at": (valid - timedelta(hours=1)).isoformat(),
                "precipitation_end_at": valid.isoformat(),
            })
            observations[valid] = {"precipitation_mm": actual}
        record = {"issued_at": issued.isoformat(), "models": {"Test model": hours}}
        aggregates, _ = score_records(
            [record], observations, "city-1", "Ville test",
            {"id": "station-1", "name": "Station test"}, set()
        )
        values = next(iter(aggregates.values()))
        overall = values["precipitation_event"]
        self.assertEqual(overall, {"n": 3, "hits": 1, "misses": 1, "false_alarms": 1})
        self.assertEqual(values["precipitation_event_0_6h"]["n"], 2)
        self.assertEqual(values["precipitation_event_0_6h"]["hits"], 1)
        self.assertEqual(values["precipitation_event_0_6h"]["misses"], 1)
        self.assertEqual(values["precipitation_event_6_24h"]["n"], 1)
        self.assertEqual(values["precipitation_event_6_24h"]["false_alarms"], 1)
        self.assertIsNone(collector.event_metric(overall)["csi"])

    def test_event_threshold_is_one_tenth_of_a_millimetre(self):
        stats = collector.empty_event_stats()
        collector.add_event_score(stats, 0.09, 0.10)
        self.assertEqual(stats, {"n": 1, "hits": 0, "misses": 1, "false_alarms": 0})


class MeteoFranceRainFieldTests(unittest.TestCase):
    def test_hourly_rain_uses_rr1_and_qrr1_quality(self):
        stamp = datetime.now(timezone.utc).strftime("%Y%m%d%H")
        csv_body = (
            "NUM_POSTE;NOM_USUEL;LAT;LON;AAAAMMJJHH;T;QT;FF;QFF;RR1;QRR1\n"
            "01001001;STATION TEST;46.0;5.0;{};12.0;0;2.0;0;1.4;0\n"
            "01001002;STATION QUALITE;46.1;5.1;{};12.0;0;2.0;0;9.0;2\n"
        ).format(stamp, stamp).encode()
        stations, observations = parse_meteofrance_hourly(csv_body)
        station_ids = [station["id"] for station in stations]
        self.assertIn("01001001", station_ids)
        self.assertIn("01001002", station_ids)
        parsed = list(observations["01001001"].values())[0]
        self.assertEqual(parsed["precipitation_mm"], 1.4)
        rejected = list(observations.get("01001002", {}).values())
        self.assertTrue(not rejected or rejected[0]["precipitation_mm"] is None)


class NationalCollectionEfficiencyTests(unittest.TestCase):
    def test_department_csv_is_downloaded_once_and_observations_are_filtered(self):
        stamp = datetime.now(timezone.utc).strftime("%Y%m%d%H")
        csv_body = (
            "NUM_POSTE;NOM_USUEL;LAT;LON;AAAAMMJJHH;T;QT;FF;QFF;RR1;QRR1\n"
            "01001001;STATION A;46.0;5.0;{};12.0;0;2.0;0;1.4;0\n"
            "01001002;STATION B;46.1;5.1;{};13.0;0;3.0;0;0.4;0\n"
        ).format(stamp, stamp).encode()
        cities = [
            {
                "id": "city-01", "name": "Ville A", "department_code": "01",
                "neighbor_departments": ["02"], "latitude": 46.0, "longitude": 5.0,
            },
            {
                "id": "city-02", "name": "Ville B", "department_code": "02",
                "neighbor_departments": ["01"], "latitude": 46.1, "longitude": 5.1,
            },
        ]
        with tempfile.TemporaryDirectory() as temp_dir:
            with patch.object(collector, "DEPARTMENT_FILE_CACHE", Path(temp_dir)):
                with patch.object(collector, "fetch_dataset_resources", return_value=[]):
                    with patch.object(
                        collector, "department_hourly_resource",
                        side_effect=lambda code: (f"resource-{code}", f"https://example.test/{code}"),
                    ):
                        with patch.object(collector, "request", return_value=csv_body) as mocked_request:
                            result = collector.collect_national_observations(cities)

        self.assertEqual(mocked_request.call_count, 2)
        self.assertEqual(set(result), {"city-01", "city-02"})
        for city_data in result.values():
            self.assertLessEqual(len(city_data["station_candidates"]), 2)
            for candidate in city_data["station_candidates"]:
                self.assertIn(candidate["id"], city_data["observations"])
                self.assertTrue(city_data["observations"][candidate["id"]])


class MissingDepartmentCollectionTests(unittest.TestCase):
    def _collect_with_missing_primary(self, neighbour_station):
        city = {
            "id": "test-city", "name": "Ville test", "department_code": "01",
            "neighbor_departments": ["02"], "latitude": 46.0, "longitude": 5.0,
        }
        def load_department(code):
            if code == "01":
                raise RuntimeError("Aucun CSV horaire pour le département 01")
            return ("resource-02", Path("/tmp/02.csv.gz"), [neighbour_station])
        with patch.object(collector, "fetch_dataset_resources", return_value=[]):
            with patch.object(collector, "_load_department_metadata", side_effect=load_department):
                with patch.object(collector, "_load_department_observations", return_value={}):
                    return collector.collect_national_observations([city])["test-city"]

    def test_missing_primary_uses_a_valid_neighbouring_station(self):
        station = {
            "id": "02000001", "name": "STATION VOISINE",
            "latitude": 46.0, "longitude": 5.0,
        }
        result = self._collect_with_missing_primary(station)
        self.assertEqual([item["id"] for item in result["station_candidates"]], ["02000001"])
        self.assertTrue(any("Département 01" in error for error in result["errors"]))

    def test_missing_primary_without_nearby_station_keeps_city_without_scores(self):
        station = {
            "id": "2B000002", "name": "STATION ELOIGNEE",
            "latitude": 44.0, "longitude": 9.0,
        }
        result = self._collect_with_missing_primary(station)
        self.assertEqual(result["station_candidates"], [])
        self.assertTrue(any("Département 01" in error for error in result["errors"]))


if __name__ == "__main__":
    unittest.main()
