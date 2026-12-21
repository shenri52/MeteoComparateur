package fr.meteocomparateur

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException
import java.util.Locale

data class ProviderCurrent(
    val provider: String,
    val temperatureC: Double?,
    val humidityPercent: Double?,
    val windKmh: Double?,
    val precipitationMm: Double?,
    val validAt: Instant?
)

object MetNorwayClient {
    fun fetch(latitude: Double, longitude: Double): ProviderCurrent {
        // MET Norway requires a descriptive, application-specific User-Agent.
        val address = "https://api.met.no/weatherapi/locationforecast/2.0/compact" +
            "?lat=${String.format(Locale.US, "%.4f", latitude)}" +
            "&lon=${String.format(Locale.US, "%.4f", longitude)}"
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "MeteoComparateur/0.3 (https://github.com/shenri52/MeteoComparateur)")
        }
        try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (status !in 200..299) {
                val reason = when (status) {
                    403 -> "accès refusé (vérification de l’identifiant de l’application)"
                    429 -> "limite de requêtes atteinte"
                    else -> "réponse HTTP $status"
                }
                throw IllegalStateException("MET Norway : $reason.")
            }
            val root = JSONObject(body)
            val properties = root.getJSONObject("properties")
            val series = properties.getJSONArray("timeseries")
            if (series.length() == 0) throw IllegalStateException("MET Norway n’a renvoyé aucune échéance.")
            val point = series.getJSONObject(0)
            val validAt = try {
                OffsetDateTime.parse(point.getString("time")).toInstant()
            } catch (_: DateTimeParseException) { null }
            val data = point.getJSONObject("data")
            val details = data.getJSONObject("instant").getJSONObject("details")
            val nextHour = data.optJSONObject("next_1_hours")?.optJSONObject("details")
            val windMs = details.optDouble("wind_speed").takeIf { details.has("wind_speed") }
            ProviderCurrent(
                provider = "MET Norway",
                temperatureC = details.optDouble("air_temperature").takeIf { details.has("air_temperature") },
                humidityPercent = details.optDouble("relative_humidity").takeIf { details.has("relative_humidity") },
                windKmh = windMs?.times(3.6),
                precipitationMm = nextHour?.optDouble("precipitation_amount")?.takeIf { nextHour.has("precipitation_amount") },
                validAt = validAt
            )
        } finally {
            connection.disconnect()
        }
    }
}
