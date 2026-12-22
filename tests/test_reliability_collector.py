import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))

from reliability_collector import choose_reference_station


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


if __name__ == "__main__":
    unittest.main()
