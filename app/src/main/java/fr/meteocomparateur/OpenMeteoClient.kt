package fr.meteocomparateur

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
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

data class Minutely15Forecast(val validAt: Instant, val temperature: Double?, val windKmh: Double?, val precipitationMm: Double?)
data class Minutely15Snapshot(val forecasts: List<Minutely15Forecast>)

object OpenMeteoClient {
    private const val CACHE_TTL_MS = 20 * 60 * 1000L

    fun fetchCached(context: Context, latitude: Double, longitude: Double, timezone: String, model: String, forceRefresh: Boolean = false): WeatherSnapshot {
        val prefs = context.getSharedPreferences("open_meteo_cache", Context.MODE_PRIVATE)
        WeatherCachePruner.prune(prefs, "forecast_utc_v2_", "_at", CACHE_TTL_MS, maxEntries = 24)
        val key = cacheKey(latitude, longitude, timezone, model)
        val cached = prefs.getString(key, null)
        val fetchedAt = prefs.getLong(key + "_at", 0L)
        if (!forceRefresh && cached != null && System.currentTimeMillis() - fetchedAt in 0L until CACHE_TTL_MS) {
            val decoded = runCatching { decode(JSONObject(cached), timezone) }.getOrNull()
            if (decoded != null && decoded.hourly.isNotEmpty()) return decoded
            // A malformed or unusable cache must not block a fresh provider request.
            prefs.edit().remove(key).remove(key + "_at").apply()
        }
        val fresh = fetch(latitude, longitude, timezone, model)
        prefs.edit().putString(key, encode(fresh).toString())
            .putLong(key + "_at", System.currentTimeMillis()).apply()
        return fresh
    }


    fun fetchMinutely15Cached(context: Context, latitude: Double, longitude: Double, timezone: String, forceRefresh: Boolean = false): Minutely15Snapshot {
        val prefs = context.getSharedPreferences("open_meteo_cache", Context.MODE_PRIVATE)
        WeatherCachePruner.prune(prefs, "forecast_utc_v2_", "_at", CACHE_TTL_MS, maxEntries = 24)
        val model = "meteofrance_arome_france_15min"
        val key = cacheKey(latitude, longitude, timezone, model + "_minutely15")
        val cached = prefs.getString(key, null)
        val fetchedAt = prefs.getLong(key + "_at", 0L)
        if (!forceRefresh && cached != null && System.currentTimeMillis() - fetchedAt in 0L until CACHE_TTL_MS) {
            val decoded = runCatching { decodeMinutely15(JSONObject(cached)) }.getOrNull()
            if (decoded != null && decoded.forecasts.isNotEmpty()) return decoded
            prefs.edit().remove(key).remove(key + "_at").apply()
        }
        val fresh = fetchMinutely15(latitude, longitude)
        prefs.edit().putString(key, encodeMinutely15(fresh).toString())
            .putLong(key + "_at", System.currentTimeMillis()).apply()
        return fresh
    }

    fun lastMinutely15FetchedAt(context: Context, latitude: Double, longitude: Double, timezone: String): Long? {
        val prefs = context.getSharedPreferences("open_meteo_cache", Context.MODE_PRIVATE)
        return prefs.getLong(cacheKey(latitude, longitude, timezone, "meteofrance_arome_france_15min_minutely15") + "_at", 0L)
            .takeIf { it > 0L }
    }

    private fun encodeMinutely15(snapshot: Minutely15Snapshot) = JSONObject().put("minutely_15", JSONArray().apply {
        snapshot.forecasts.forEach { f ->
            put(JSONObject().apply {
                put("validAt", f.validAt.toString())
                put("temperature", f.temperature ?: JSONObject.NULL)
                put("wind", f.windKmh ?: JSONObject.NULL)
                put("precipitation", f.precipitationMm ?: JSONObject.NULL)
            })
        }
    })

    private fun decodeMinutely15(json: JSONObject): Minutely15Snapshot {
        val array = json.optJSONArray("minutely_15") ?: JSONArray()
        val forecasts = buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val instant = runCatching { Instant.parse(item.getString("validAt")) }.getOrNull() ?: continue
                val temperature = WeatherValueValidation.finite(item.optDouble("temperature").takeIf { !item.isNull("temperature") })
                val wind = WeatherValueValidation.nonNegative(item.optDouble("wind").takeIf { !item.isNull("wind") })
                val rain = WeatherValueValidation.nonNegative(item.optDouble("precipitation").takeIf { !item.isNull("precipitation") })
                if (temperature != null || wind != null || rain != null) add(Minutely15Forecast(instant, temperature, wind, rain))
            }
        }
        return Minutely15Snapshot(forecasts)
    }

    private fun fetchMinutely15(latitude: Double, longitude: Double): Minutely15Snapshot {
        val address = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$latitude&longitude=$longitude" +
            "&minutely_15=temperature_2m,wind_speed_10m,precipitation" +
            "&models=meteofrance_arome_france_15min&forecast_minutely_15=24&timezone=UTC&timeformat=unixtime" +
            "&temperature_unit=celsius&wind_speed_unit=kmh&precipitation_unit=mm"
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 12000; readTimeout = 12000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "MeteoVerif-Android")
        }
        try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = BoundedIo.readText(stream, 2L * 1024L * 1024L)
            if (status !in 200..299) throw IllegalStateException("Open-Meteo AROME 15 min : HTTP $status.")
            val root = JSONObject(body)
            val data = root.optJSONObject("minutely_15") ?: throw IllegalStateException("Réponse sans données minutely_15.")
            val times = data.optJSONArray("time") ?: JSONArray()
            val temperatures = data.optJSONArray("temperature_2m")
            val winds = data.optJSONArray("wind_speed_10m")
            val rains = data.optJSONArray("precipitation")
            val now = Instant.now().minusSeconds(900L)
            val end = Instant.now().plusSeconds(6 * 3600L)
            val forecasts = buildList {
                for (i in 0 until times.length()) {
                    val instant = runCatching { Instant.ofEpochSecond(times.getLong(i)) }.getOrNull() ?: continue
                    if (instant.isBefore(now) || instant.isAfter(end)) continue
                    fun read(array: JSONArray?, validate: (Double?) -> Double?): Double? {
                        if (array == null || i >= array.length() || array.isNull(i)) return null
                        return validate(array.optDouble(i))
                    }
                    val temperature = read(temperatures, WeatherValueValidation::finite)
                    val wind = read(winds, WeatherValueValidation::nonNegative)
                    val rain = read(rains, WeatherValueValidation::nonNegative)
                    if (temperature != null || wind != null || rain != null) add(Minutely15Forecast(instant, temperature, wind, rain))
                }
            }
            if (forecasts.isEmpty()) throw IllegalStateException("Aucune échéance AROME 15 min exploitable.")
            return Minutely15Snapshot(forecasts)
        } finally { connection.disconnect() }
    }

    fun lastFetchedAt(context: Context, latitude: Double, longitude: Double, timezone: String, model: String): Long? {
        val prefs = context.getSharedPreferences("open_meteo_cache", Context.MODE_PRIVATE)
        return prefs.getLong(cacheKey(latitude, longitude, timezone, model) + "_at", 0L).takeIf { it > 0L }
    }

    private fun cacheKey(latitude: Double, longitude: Double, timezone: String, model: String): String =
        "forecast_utc_v2_" + model + "_" + String.format(Locale.US, "%.4f_%.4f", latitude, longitude).replace('.', '_') + "_" + timezone.hashCode()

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
        val hours = buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val instant = try { Instant.parse(item.getString("validAt")) } catch (_: Exception) { continue }
                val temperature = WeatherValueValidation.finite(
                    item.optDouble("temperature").takeIf { !item.isNull("temperature") }
                ) ?: continue
                add(HourlyForecast(
                    item.optString("time"), temperature,
                    item.optInt("probability", -1).takeIf { !item.isNull("probability") },
                    WeatherValueValidation.percentageInt(item.optInt("humidity", -1).takeIf { !item.isNull("humidity") }),
                    WeatherValueValidation.nonNegative(item.optDouble("wind").takeIf { !item.isNull("wind") }),
                    item.optDouble("rain").takeIf { !item.isNull("rain") },
                    WeatherValueValidation.finite(item.optDouble("feels").takeIf { !item.isNull("feels") }),
                    item.optInt("code", -1).takeIf { !item.isNull("code") && it >= 0 },
                    instant,
                    WeatherValueValidation.nonNegative(item.optDouble("gust").takeIf { !item.isNull("gust") })
                ))
            }
        }
        return WeatherSnapshot(hours)
    }

    private fun fetch(latitude: Double, longitude: Double, timezone: String, model: String): WeatherSnapshot {
        val address = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$latitude&longitude=$longitude" +
            "&hourly=temperature_2m,relative_humidity_2m,wind_speed_10m,wind_gusts_10m,precipitation,precipitation_probability,apparent_temperature,weather_code" +
            "&models=$model&forecast_days=2&timezone=UTC&timeformat=unixtime" +
            "&temperature_unit=celsius&wind_speed_unit=kmh&precipitation_unit=mm"
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 12000; readTimeout = 12000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "MeteoComparateur/0.9 (Android)")
        }
        try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = BoundedIo.readText(stream, 4L * 1024L * 1024L)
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
            val startInstant = java.time.ZonedDateTime.now(zone).withMinute(0).withSecond(0).withNano(0).toInstant()
            val endInstant = startInstant.plusSeconds(27 * 3600L)
            val selected = if (times == null) emptyList() else (0 until times.length()).filter { index ->
                try {
                    val instant = Instant.ofEpochSecond(times.getLong(index))
                    !instant.isBefore(startInstant) && !instant.isAfter(endInstant)
                } catch (_: Exception) { false }
            }
            val localTimeFormatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm", Locale.FRANCE)
            val hourly: List<HourlyForecast> = buildList {
                if (times != null && temperatures != null) {
                    for (i in selected) {
                        if (i >= temperatures.length() || temperatures.isNull(i)) continue
                        val instant = Instant.ofEpochSecond(times.getLong(i))
                        val localTime = localTimeFormatter.format(instant.atZone(zone))
                        val temperature = WeatherValueValidation.finite(
                            temperatures.optDouble(i).takeIf { !temperatures.isNull(i) }
                        ) ?: continue
                        add(HourlyForecast(
                            localTime, temperature,
                            probabilities?.let { values -> values.optInt(i, -1).takeIf { i < values.length() && !values.isNull(i) } },
                            humidities?.let { values -> WeatherValueValidation.percentageInt(values.optInt(i, -1).takeIf { i < values.length() && !values.isNull(i) }) },
                            winds?.let { values -> WeatherValueValidation.nonNegative(values.optDouble(i).takeIf { i < values.length() && !values.isNull(i) }) },
                            rains?.let { values -> values.optDouble(i).takeIf { i < values.length() && !values.isNull(i) } },
                            feels?.let { values -> WeatherValueValidation.finite(values.optDouble(i).takeIf { i < values.length() && !values.isNull(i) }) },
                            codes?.let { values -> values.optInt(i, -1).takeIf { i < values.length() && !values.isNull(i) && it >= 0 } },
                            instant,
                            gusts?.let { values -> WeatherValueValidation.nonNegative(values.optDouble(i).takeIf { i < values.length() && !values.isNull(i) }) }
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