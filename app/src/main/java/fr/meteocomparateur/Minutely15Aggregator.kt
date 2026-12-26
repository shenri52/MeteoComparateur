package fr.meteocomparateur

import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Converts AROME 15-minute samples into exact one-hour windows.
 *
 * Open-Meteo precipitation values represent the preceding 15-minute interval.
 * Therefore a complete hour ending at H:00 uses samples at H-45, H-30, H-15
 * and H:00. Incomplete or irregular windows are discarded rather than shifted
 * and mislabeled as a clock hour.
 */
internal object Minutely15Aggregator {
    private const val STEP_SECONDS = 15L * 60L
    private const val HOUR_SECONDS = 60L * 60L
    private val hourFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.FRANCE)

    fun aggregate(
        forecasts: List<Minutely15Forecast>,
        timezone: String
    ): List<ForecastCardData> {
        val zone = ZoneId.of(timezone)
        val ordered = forecasts.sortedBy { it.validAt }

        return ordered.windowed(size = 4, step = 1, partialWindows = false)
            .mapNotNull { samples ->
                val consecutive = samples.zipWithNext().all { (first, second) ->
                    second.validAt.epochSecond - first.validAt.epochSecond == STEP_SECONDS
                }
                if (!consecutive) return@mapNotNull null

                val intervalEnd = samples.last().validAt
                if (intervalEnd.epochSecond % HOUR_SECONDS != 0L) return@mapNotNull null

                val intervalStart = intervalEnd.minusSeconds(HOUR_SECONDS)
                if (samples.first().validAt != intervalStart.plusSeconds(STEP_SECONDS)) {
                    return@mapNotNull null
                }

                val temperatures = samples.mapNotNull { it.temperature }
                val winds = samples.mapNotNull { it.windKmh }
                val rain = samples.mapNotNull { it.precipitationMm }

                ForecastCardData(
                    time = hourFormatter.withZone(zone).format(intervalEnd),
                    temperature = temperatures.takeIf { it.size == samples.size }?.average(),
                    humidityPercent = null,
                    windKmh = winds.takeIf { it.size == samples.size }?.average(),
                    precipitationMm = rain.takeIf { it.size == samples.size }?.sum(),
                    precipitationProbability = null,
                    feelsLike = null,
                    description = "Données AROME 15 min agrégées sur une heure complète",
                    slotKey = intervalEnd.toString(),
                    precipitationEndAt = intervalEnd.toString(),
                    precipitationStartAt = intervalStart.toString()
                )
            }
    }
}
