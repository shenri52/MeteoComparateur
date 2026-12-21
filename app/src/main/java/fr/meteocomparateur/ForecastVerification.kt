package fr.meteocomparateur

import java.time.Duration
import kotlin.math.sqrt

data class ProviderAccuracy(
    val provider: String,
    val temperatureSamples: Int,
    val temperatureMae: Double?,
    val temperatureBias: Double?,
    val windSamples: Int,
    val windMae: Double?
)

object ForecastVerification {
    fun calculate(forecasts: List<ArchivedForecast>, observations: List<StationObservation>): List<ProviderAccuracy> {
        val eligible = forecasts.filter {
            !it.validAt.isAfter(java.time.Instant.now().minusSeconds(72 * 3600L)) &&
                Duration.between(it.issuedAt, it.validAt).toHours() in 0..24
        }
        return eligible.groupBy { it.provider }.map { (provider, rows) ->
            val temperatureErrors = mutableListOf<Double>()
            val windErrors = mutableListOf<Double>()
            rows.forEach { forecast ->
                val observation = observations.minByOrNull { kotlin.math.abs(Duration.between(it.validAt, forecast.validAt).toMinutes()) }
                    ?.takeIf { kotlin.math.abs(Duration.between(it.validAt, forecast.validAt).toMinutes()) <= 30 } ?: return@forEach
                if (forecast.temperatureC != null && observation.temperatureC != null) temperatureErrors += forecast.temperatureC - observation.temperatureC
                if (forecast.windKmh != null && observation.windKmh != null) windErrors += forecast.windKmh - observation.windKmh
            }
            fun mae(errors: List<Double>) = errors.takeIf { it.isNotEmpty() }?.map { kotlin.math.abs(it) }?.average()
            fun bias(errors: List<Double>) = errors.takeIf { it.isNotEmpty() }?.average()
            ProviderAccuracy(provider, temperatureErrors.size, mae(temperatureErrors), bias(temperatureErrors), windErrors.size, mae(windErrors))
        }.sortedBy { it.temperatureMae ?: Double.MAX_VALUE }
    }
}
