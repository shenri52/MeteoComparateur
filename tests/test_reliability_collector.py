import sys
import unittest
from datetime import datetime, timedelta, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))

from reliability_collector import (\n    choose_reference_station, score_records, department_codes_for_city, nearest_stations,\n)



class NeighbourDepartmentTests(unittest.TestCase):
    def test_department_list_is_normalized_and_deduplicated(self):
        city = {"department_code": "52", "neighbor_departments": ["10", "021", "52", "88", "88"]}
        self.assertEqual(department_codes_for_city(city), ["52", "10", "21", "88"])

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


if __name__ == "__main__":
    unittest.main()
