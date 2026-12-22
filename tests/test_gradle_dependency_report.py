from __future__ import annotations

import unittest

from scripts.check_gradle_dependency_report import scan_reports


class GradleDependencyReportTests(unittest.TestCase):
    def test_detects_currently_observed_build_tool_versions(self) -> None:
        report = """
        org.bouncycastle:bcprov-jdk18on:1.79
        io.netty:netty-handler:4.1.110.Final
        com.google.guava:guava:33.3.1-jre
        com.google.protobuf:protobuf-java:3.25.5
        """
        findings = scan_reports([report])
        self.assertEqual(len(findings), 3)
        self.assertTrue(any("Bouncy Castle" in item for item in findings))
        self.assertTrue(any("Netty" in item for item in findings))
        self.assertTrue(any("Guava" in item for item in findings))
        self.assertFalse(any("protobuf" in item for item in findings))

    def test_uses_resolved_version_after_gradle_arrow(self) -> None:
        report = "io.netty:netty-handler:4.1.110.Final -> 4.1.137.Final"
        self.assertEqual(scan_reports([report]), [])

    def test_accepts_fixed_versions(self) -> None:
        report = """
        org.bouncycastle:bcprov-jdk18on:1.85
        org.bouncycastle:bcpkix-jdk18on:1.85
        io.netty:netty-handler:4.1.137.Final
        com.google.guava:guava:33.7.2-jre
        com.google.protobuf:protobuf-java:3.25.5
        """
        self.assertEqual(scan_reports([report]), [])

    def test_does_not_match_unrelated_artifacts(self) -> None:
        report = """
        com.google.guava:failureaccess:1.0.2
        io.netty:netty-tcnative-boringssl-static:2.0.65.Final
        com.google.protobuf:protobuf-kotlin:3.20.0
        """
        self.assertEqual(scan_reports([report]), [])


if __name__ == "__main__":
    unittest.main()
