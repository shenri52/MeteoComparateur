package fr.meteocomparateur

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class HourlyForecast(
    val time: String,
    val temperature: Double,
    val precipitationProbability: Int?,
    val humidityPercent: Int?,
    val windKmh: Double?,
    val precipitationMm: Double?,
    val feelsLike: Double?,
    val weatherCode: Int?
)
data class WeatherSnapshot(
    val temperature: Double, val feelsLike: Double, val humidity: Int,
    val windSpeed: Double, val precipitation: Double, val weatherCode: Int,
    val hourly: List<HourlyForecast>
)

object OpenMeteoClient {
    fun fetch(latitude: Double, longitude: Double, timezone: String, model: String): WeatherSnapshot {
        val encodedTimezone = URLEncoder.encode(timezone, "UTF-8")
        val address = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$latitude&longitude=$longitude" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m" +
            "&hourly=temperature_2m,relative_humidity_2m,wind_speed_10m,precipitation,precipitation_probability,apparent_temperature,weather_code&models=$model&forecast_days=2&timezone=$encodedTimezone"
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 12000; readTimeout = 12000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "MeteoComparateur/0.4 (Android)")
        }
        try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (status !in 200..299) throw IllegalStateException("Open-Meteo a répondu HTTP $status.")
            val root = JSONObject(body)
            val current = root.getJSONObject("current")
            val hourlyData = root.optJSONObject("hourly")
            val times = hourlyData?.optJSONArray("time")
            val temperatures = hourlyData?.optJSONArray("temperature_2m")
            val probabilities = hourlyData?.optJSONArray("precipitation_probability")
            val humidities = hourlyData?.optJSONArray("relative_humidity_2m")
            val winds = hourlyData?.optJSONArray("wind_speed_10m")
            val rains = hourlyData?.optJSONArray("precipitation")
            val feels = hourlyData?.optJSONArray("apparent_temperature")
            val codes = hourlyData?.optJSONArray("weather_code")
            val zone = java.time.ZoneId.of(timezone)
            val startHour = java.time.ZonedDateTime.now(zone).withMinute(0).withSecond(0).withNano(0)
            val endHour = startHour.plusHours(24)
            val selected = if (times == null) emptyList() else (0 until times.length()).filter { index ->
                try {
                    val local = java.time.LocalDateTime.parse(times.getString(index))
                    !local.isBefore(startHour.toLocalDateTime()) && local.isBefore(endHour.toLocalDateTime())
                } catch (_: Exception) { false }
            }
            // Les tableaux optionnels peuvent être absents ou plus courts que la liste des heures ; chaque accès est donc contrôlé.
            val hourly: List<HourlyForecast> = buildList {
                if (times != null && temperatures != null) {
                    for (i in selected) {
                        if (i >= temperatures.length() || temperatures.isNull(i)) continue
                        val localTime = times.optString(i).substringAfter('T')
                        add(HourlyForecast(
                            localTime,
                            temperatures.optDouble(i),
                            probabilities?.let { values -> values.optInt(i, -1).takeIf { i < values.length() && !values.isNull(i) && it >= 0 } },
                            humidities?.let { values -> values.optInt(i, -1).takeIf { i < values.length() && !values.isNull(i) && it >= 0 } },
                            winds?.let { values -> values.optDouble(i).takeIf { i < values.length() && !values.isNull(i) } },
                            rains?.let { values -> values.optDouble(i).takeIf { i < values.length() && !values.isNull(i) } },
                            feels?.let { values -> values.optDouble(i).takeIf { i < values.length() && !values.isNull(i) } },
                            codes?.let { values -> values.optInt(i, -1).takeIf { i < values.length() && !values.isNull(i) && it >= 0 } }
                        ))
                    }
                }
            }
            return WeatherSnapshot(
                current.getDouble("temperature_2m"),
                current.getDouble("apparent_temperature"),
                current.getInt("relative_humidity_2m"),
                current.getDouble("wind_speed_10m"),
                current.optDouble("precipitation", 0.0),
                current.getInt("weather_code"),
                hourly
            )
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
