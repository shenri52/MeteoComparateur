package fr.meteocomparateur

import android.content.Context
import android.net.Uri
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class InfoclimatHour(
    val validAt: Instant,
    val temperatureC: Double?,
    val humidityPercent: Int?,
    val windKmh: Double?,
    val precipitationMm: Double?
)

object InfoclimatClient {
    private const val CACHE_TTL_MS = 60 * 60 * 1000L
    private var lastRequestAt = 0L

    @Synchronized
    private fun respectRateLimit() {
        val wait = 1100L - (System.currentTimeMillis() - lastRequestAt)
        if (wait > 0) Thread.sleep(wait)
        lastRequestAt = System.currentTimeMillis()
    }

    fun fetchCached(
        context: Context,
        latitude: Double,
        longitude: Double,
        timezone: String,
        auth: String
    ): List<InfoclimatHour> {
        val token = extractAuth(auth)
        require(token.isNotEmpty()) { "Collez le lien API JSON Infoclimat dans Paramètres." }
        val prefs = context.getSharedPreferences("infoclimat_cache", Context.MODE_PRIVATE)
        val key = "gfs_" + String.format(Locale.US, "%.3f_%.3f", latitude, longitude).replace('.', '_')
        val cached = prefs.getString(key, null)
        val fetchedAt = prefs.getLong(key + "_at", 0L)
        if (cached != null && System.currentTimeMillis() - fetchedAt in 0L until CACHE_TTL_MS) {
            return decodeCached(JSONObject(cached))
        }
        val fresh = fetch(latitude, longitude, token, timezone)
        prefs.edit().putString(key, encode(fresh).toString())
            .putLong(key + "_at", System.currentTimeMillis()).apply()
        return fresh
    }

    private fun extractAuth(value: String): String {
        val input = value.trim()
        require(input.isNotEmpty()) { "Collez le lien API JSON Infoclimat dans Paramètres." }
        if (!input.startsWith("http://") && !input.startsWith("https://")) return input
        val uri = Uri.parse(input)
        require(uri.host == "www.infoclimat.fr" && uri.path == "/public-api/gfs/json") {
            "Le lien doit être celui de la ligne « API JSON » d’Infoclimat."
        }
        return uri.getQueryParameter("_auth").orEmpty().also {
            require(it.isNotBlank()) { "Le lien API JSON ne contient pas le paramètre _auth." }
        }
    }

    private fun fetch(latitude: Double, longitude: Double, auth: String, timezone: String): List<InfoclimatHour> {
        respectRateLimit()
        val ll = String.format(Locale.US, "%.5f,%.5f", latitude, longitude)
        val address = "https://www.infoclimat.fr/public-api/gfs/json?_ll=" +
            URLEncoder.encode(ll, "UTF-8") + "&_auth=" + URLEncoder.encode(auth, "UTF-8")
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "MeteoComparateur/0.6 (https://github.com/shenri52/MeteoComparateur)")
        }
        try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                val reason = when (status) {
                    400 -> "jeton _auth invalide ou requête incorrecte"
                    409 -> "calcul du modèle en cours, réessayez plus tard"
                    509 -> "quota Infoclimat dépassé"
                    else -> "réponse HTTP $status"
                }
                throw IllegalStateException("Infoclimat : $reason.")
            }
            val json = JSONObject(body)
            val state = json.optInt("request_state", 200)
            if (state != 200) {
                val reason = when (state) {
                    400 -> "jeton _auth invalide"
                    409 -> "modèle en cours de calcul"
                    509 -> "quota de requêtes dépassé"
                    else -> "état de requête $state"
                }
                throw IllegalStateException("Infoclimat : $reason.")
            }
            val hours = decodeForecast(json, timezone)
            if (hours.isEmpty()) throw IllegalStateException("Infoclimat n’a renvoyé aucune échéance exploitable.")
            return hours
        } finally {
            connection.disconnect()
        }
    }

    private fun decodeForecast(json: JSONObject, timezone: String): List<InfoclimatHour> {
        val zone = ZoneId.of(timezone)
        val output = mutableListOf<InfoclimatHour>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val instant = parseDate(key, zone) ?: continue
            val row = json.optJSONObject(key) ?: continue
            val temperatureK = nestedNumber(row, "temperature", "2m")
            val temperatureC = temperatureK?.minus(273.15)
            val humidity = nestedNumber(row, "humidite", "2m")?.toInt()
            val wind = nestedNumber(row, "vent_moyen", "10m")
            val rain = numberValue(row.opt("pluie"))
            output.add(InfoclimatHour(instant, temperatureC, humidity, wind, rain))
        }
        return output.sortedBy { it.validAt }
    }

    private fun parseDate(value: String, zone: ZoneId): Instant? {
        try { return Instant.parse(value) } catch (_: Exception) { }
        val patterns = listOf("yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM-dd'T'HH:mm:ss")
        for (pattern in patterns) {
            try {
                return LocalDateTime.parse(value, DateTimeFormatter.ofPattern(pattern, Locale.ROOT))
                    .atZone(zone).toInstant()
            } catch (_: Exception) { }
        }
        return null
    }

    private fun nestedNumber(row: JSONObject, key: String, level: String): Double? {
        val value = row.optJSONObject(key)?.opt(level)
        return numberValue(value)
    }

    private fun numberValue(value: Any?): Double? = when (value) {
        is Number -> value.toDouble()
        is String -> value.replace(',', '.').toDoubleOrNull()
        else -> null
    }

    private fun encode(hours: List<InfoclimatHour>) = JSONObject().put("hours", org.json.JSONArray().apply {
        hours.forEach { hour ->
            put(JSONObject().apply {
                put("time", hour.validAt.toString())
                put("temperature", hour.temperatureC ?: JSONObject.NULL)
                put("humidity", hour.humidityPercent ?: JSONObject.NULL)
                put("wind", hour.windKmh ?: JSONObject.NULL)
                put("rain", hour.precipitationMm ?: JSONObject.NULL)
            })
        }
    })

    private fun decodeCached(json: JSONObject): List<InfoclimatHour> {
        val array = json.optJSONArray("hours") ?: org.json.JSONArray()
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val time = try { Instant.parse(item.getString("time")) } catch (_: Exception) { continue }
                add(InfoclimatHour(
                    time,
                    item.optDouble("temperature").takeIf { !item.isNull("temperature") },
                    item.optInt("humidity").takeIf { !item.isNull("humidity") },
                    item.optDouble("wind").takeIf { !item.isNull("wind") },
                    item.optDouble("rain").takeIf { !item.isNull("rain") }
                ))
            }
        }
    }

}
