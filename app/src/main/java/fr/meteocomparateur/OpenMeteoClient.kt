package fr.meteocomparateur

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale

data class HourlyForecast(
    val time: String,
    val temperature: Double,
    val precipitationProbability: Int?,
    val humidityPercent: Int?,
    val windKmh: Double?,
    val precipitationMm: Double?,
    val feelsLike: Double?,
    val weatherCode: Int?,
    val validAt: Instant,
    val gustKmh: Double?
)
data class WeatherSnapshot(val hourly: List<HourlyForecast>)

object OpenMeteoClient {
    private const val CACHE_TTL_MS = 20 * 60 * 1000L

    fun fetchCached(context: Context, latitude: Double, longitude: Double, timezone: String, model: String, forceRefresh: Boolean = false): WeatherSnapshot {
        val prefs = context.getSharedPreferences("open_meteo_cache", Context.MODE_PRIVATE)
        val key = "forecast_" + model + "_" + String.format(Locale.US, "%.4f_%.4f", latitude, longitude).replace('.', '_')
        val cached = prefs.getString(key, null)
        val fetchedAt = prefs.getLong(key + "_at", 0L)
        if (!forceRefresh && cached != null && System.currentTimeMillis() - fetchedAt in 0L until CACHE_TTL_MS) {
            return decode(JSONObject(cached), timezone)
        }
        val fresh = fetch(latitude, longitude, timezone, model)
        prefs.edit().putString(key, encode(fresh).toString())
            .putLong(key + "_at", System.currentTimeMillis()).apply()
        return fresh
    }

    private fun encode(snapshot: WeatherSnapshot) = JSONObject().put("hourly", JSONArray().apply {
        snapshot.hourly.forEach { h ->
            put(JSONObject().apply {
                put("time", h.time); put("temperature", h.temperature)
                put("probability", h.precipitationProbability ?: JSONObject.NULL)
                put("humidity", h.humidityPercent ?: JSONObject.NULL)
                put("wind", h.windKmh ?: JSONObject.NULL)
                put("rain", h.precipitationMm ?: JSONObject.NULL)
                put("feels", h.feelsLike ?: JSONObject.NULL)
                put("code", h.weatherCode ?: JSONObject.NULL)
                put("validAt", h.validAt.toString())
                put("gust", h.gustKmh ?: JSONObject.NULL)
            })
        }
    })

    private fun decode(json: JSONObject, timezone: String): WeatherSnapshot {
        val array = json.optJSONArray("hourly") ?: JSONArray()
        val zone = ZoneId.of(timezone)
        val hours = buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val instant = try { Instant.parse(item.getString("validAt")) } catch (_: Exception) { continue }
                add(HourlyForecast(
                    item.optString("time"), item.optDouble("temperature"),
                    item.optInt("probability", -1).takeIf { !item.isNull("probability") && it >= 0 },
                    item.optInt("humidity", -1).takeIf { !item.isNull("humidity") && it >= 0 },
                    item.optDouble("wind").takeIf { !item.isNull("wind") },
                    item.optDouble("rain").takeIf { !item.isNull("rain") },
                    item.optDouble("feels").takeIf { !item.isNull("feels") },
                    item.optInt("code", -1).takeIf { !item.isNull("code") && it >= 0 },
                    instant,
                    item.optDouble("gust").takeIf { !item.isNull("gust") }
                ))
            }
        }
        return WeatherSnapshot(hours)
    }

    private fun fetch(latitude: Double, longitude: Double, timezone: String, model: String): WeatherSnapshot {
        val encodedTimezone = URLEncoder.encode(timezone, "UTF-8")
        val address = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$latitude&longitude=$longitude" +
            "&hourly=temperature_2m,relative_humidity_2m,wind_speed_10m,wind_gusts_10m,precipitation,precipitation_probability,apparent_temperature,weather_code&models=$model&forecast_days=2&timezone=$encodedTimezone"
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 12000; readTimeout = 12000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "MeteoComparateur/0.9 (Android)")
        }
        try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (status !in 200..299) throw IllegalStateException("Open-Meteo a répondu HTTP $status.")
            val root = JSONObject(body)
            val hourlyData = root.optJSONObject("hourly")
            val times = hourlyData?.optJSONArray("time")
            val temperatures = hourlyData?.optJSONArray("temperature_2m")
            val probabilities = hourlyData?.optJSONArray("precipitation_probability")
            val humidities = hourlyData?.optJSONArray("relative_humidity_2m")
            val winds = hourlyData?.optJSONArray("wind_speed_10m")
            val gusts = hourlyData?.optJSONArray("wind_gusts_10m")
            val rains = hourlyData?.optJSONArray("precipitation")
            val feels = hourlyData?.optJSONArray("apparent_temperature")
            val codes = hourlyData?.optJSONArray("weather_code")
            val zone = ZoneId.of(timezone)
            val startHour = java.time.ZonedDateTime.now(zone).withMinute(0).withSecond(0).withNano(0)
            val endHour = startHour.plusHours(24)
            val selected = if (times == null) emptyList() else (0 until times.length()).filter { index ->
                try {
                    val local = LocalDateTime.parse(times.getString(index))
                    !local.isBefore(startHour.toLocalDateTime()) && local.isBefore(endHour.toLocalDateTime())
                } catch (_: Exception) { false }
            }
            val hourly: List<HourlyForecast> = buildList {
                if (times != null && temperatures != null) {
                    for (i in selected) {
                        if (i >= temperatures.length() || temperatures.isNull(i)) continue
                        val localTime = times.optString(i).substringAfter('T')
                        add(HourlyForecast(
                            localTime, temperatures.optDouble(i),
                            probabilities?.let { values -> values.optInt(i, -1).takeIf { i < values.length() && !values.isNull(i) && it >= 0 } },
                            humidities?.let { values -> values.optInt(i, -1).takeIf { i < values.length() && !values.isNull(i) && it >= 0 } },
                            winds?.let { values -> values.optDouble(i).takeIf { i < values.length() && !values.isNull(i) } },
                            rains?.let { values -> values.optDouble(i).takeIf { i < values.length() && !values.isNull(i) } },
                            feels?.let { values -> values.optDouble(i).takeIf { i < values.length() && !values.isNull(i) } },
                            codes?.let { values -> values.optInt(i, -1).takeIf { i < values.length() && !values.isNull(i) && it >= 0 } },
                            LocalDateTime.parse(times.getString(i)).atZone(zone).toInstant(),
                            gusts?.let { values -> values.optDouble(i).takeIf { i < values.length() && !values.isNull(i) } }
                        ))
                    }
                }
            }
            return WeatherSnapshot(hourly)
        } finally { connection.disconnect() }
    }

    fun description(code: Int): String = when (code) {
        0 -> "Ciel dégagé"
        1 -> "Principalement dégagé"
        2 -> "Partiellement nuageux"
        3 -> "Couvert"
        45, 48 -> "Brouillard"
        51, 53, 55 -> "Bruine"
        56, 57 -> "Bruine verglaçante"
        61, 63, 65 -> "Pluie"
        66, 67 -> "Pluie verglaçante"
        71, 73, 75, 77 -> "Neige"
        80, 81, 82 -> "Averses"
        85, 86 -> "Averses de neige"
        95 -> "Orage"
        96, 99 -> "Orage avec grêle"
        else -> "Conditions variables"
    }
}