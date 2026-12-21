package fr.meteocomparateur

import android.content.Context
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
    private const val CACHE_TTL_MS = 3 * 60 * 60 * 1000L

    fun fetchCached(context: Context, latitude: Double, longitude: Double): ProviderCurrent {
        val prefs = context.getSharedPreferences("met_norway_cache", Context.MODE_PRIVATE)
        val locationKey = "forecast_" + String.format(Locale.US, "%.4f_%.4f", latitude, longitude).replace('.', '_')
        val fetchedAt = prefs.getLong("${locationKey}_fetched_at", 0L)
        val cachedJson = prefs.getString(locationKey, null)
        if (cachedJson != null && System.currentTimeMillis() - fetchedAt in 0L until CACHE_TTL_MS) {
            return fromJson(JSONObject(cachedJson))
        }
        val fresh = fetch(latitude, longitude)
        prefs.edit()
            .putString(locationKey, toJson(fresh).toString())
            .putLong("${locationKey}_fetched_at", System.currentTimeMillis())
            .apply()
        return fresh
    }

    private fun toJson(value: ProviderCurrent) = JSONObject().apply {
        put("provider", value.provider)
        put("temperatureC", value.temperatureC ?: JSONObject.NULL)
        put("humidityPercent", value.humidityPercent ?: JSONObject.NULL)
        put("windKmh", value.windKmh ?: JSONObject.NULL)
        put("precipitationMm", value.precipitationMm ?: JSONObject.NULL)
        put("validAt", value.validAt?.toString() ?: JSONObject.NULL)
    }

    private fun fromJson(json: JSONObject): ProviderCurrent = ProviderCurrent(
        provider = json.optString("provider", "MET Norway"),
        temperatureC = json.optDouble("temperatureC").takeIf { !json.isNull("temperatureC") },
        humidityPercent = json.optDouble("humidityPercent").takeIf { !json.isNull("humidityPercent") },
        windKmh = json.optDouble("windKmh").takeIf { !json.isNull("windKmh") },
        precipitationMm = json.optDouble("precipitationMm").takeIf { !json.isNull("precipitationMm") },
        validAt = json.optString("validAt").takeIf { it.isNotBlank() && it != "null" }?.let {
            try { Instant.parse(it) } catch (_: Exception) { null }
        }
    )

    private fun fetch(latitude: Double, longitude: Double): ProviderCurrent {
        // MET Norway requires a descriptive, application-specific User-Agent.
        val address = "https://api.met.no/weatherapi/locationforecast/2.0/compact" +
            "?lat=${String.format(Locale.US, "%.4f", latitude)}" +
            "&lon=${String.format(Locale.US, "%.4f", longitude)}"
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "MeteoComparateur/0.4 (https://github.com/shenri52/MeteoComparateur)")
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
