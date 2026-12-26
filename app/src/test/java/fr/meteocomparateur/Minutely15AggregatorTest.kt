package fr.meteocomparateur

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class Minutely15AggregatorTest {
    private fun samples(start: String, count: Int): List<Minutely15Forecast> {
        val first = Instant.parse(start)
        return (0 until count).map { index ->
            Minutely15Forecast(
                validAt = first.plusSeconds(index * 900L),
                temperature = index.toDouble(),
                windKmh = (index * 2).toDouble(),
                precipitationMm = 0.1
            )
        }
    }

    @Test fun buildsSixClockAlignedHoursFromTwentyFourQuarterHours() {
        val result = Minutely15Aggregator.aggregate(
            samples("2026-12-26T06:15:00Z", 24),
            "Europe/Paris"
        )

        assertEquals(6, result.size)
        assertEquals("2026-12-26T07:00:00Z", result.first().slotKey)
        assertEquals("2026-12-26T12:00:00Z", result.last().slotKey)
        assertEquals(1.5, result.first().temperature!!, 0.000001)
        assertEquals(3.0, result.first().windKmh!!, 0.000001)
        assertEquals(0.4, result.first().precipitationMm!!, 0.000001)
        assertEquals(3600L, result.first().precipitationIntervalSeconds)
        assertEquals(Instant.parse("2026-12-26T06:00:00Z"), result.first().precipitationStartInstant)
        assertEquals(Instant.parse("2026-12-26T07:00:00Z"), result.first().precipitationEndInstant)
    }

    @Test fun buildsSixCompleteHoursWhenTwentyFiveSamplesStartOnTheHour() {
        val result = Minutely15Aggregator.aggregate(
            samples("2026-12-26T06:00:00Z", 25),
            "Europe/Paris"
        )

        assertEquals(6, result.size)
        assertEquals("2026-12-26T07:00:00Z", result.first().slotKey)
        assertEquals("2026-12-26T12:00:00Z", result.last().slotKey)
    }

    @Test fun doesNotCreateShiftedHourWhenSamplesStartOnTheHour() {
        val result = Minutely15Aggregator.aggregate(
            samples("2026-12-26T06:00:00Z", 24),
            "Europe/Paris"
        )

        assertEquals(5, result.size)
        assertEquals("2026-12-26T07:00:00Z", result.first().slotKey)
        assertEquals("2026-12-26T11:00:00Z", result.last().slotKey)
    }

    @Test fun rejectsWindowsContainingMissingQuarterHour() {
        val source = samples("2026-12-26T05:15:00Z", 4) +
            samples("2026-12-26T06:30:00Z", 4)

        val result = Minutely15Aggregator.aggregate(source, "UTC")

        assertEquals(1, result.size)
        assertEquals("2026-12-26T06:00:00Z", result.single().slotKey)
    }

    @Test fun missingVariableDoesNotProducePartialHourlyAverageOrTotal() {
        val source = samples("2026-12-26T06:15:00Z", 4).toMutableList()
        source[2] = source[2].copy(temperature = null, precipitationMm = null)

        val result = Minutely15Aggregator.aggregate(source, "UTC").single()

        assertNull(result.temperature)
        assertNull(result.precipitationMm)
        assertEquals(3.0, result.windKmh!!, 0.000001)
    }

    @Test fun ignoresFourSamplesThatDoNotEndOnAClockHour() {
        val result = Minutely15Aggregator.aggregate(
            samples("2026-12-26T06:00:00Z", 4),
            "UTC"
        )

        assertEquals(0, result.size)
    }
}
