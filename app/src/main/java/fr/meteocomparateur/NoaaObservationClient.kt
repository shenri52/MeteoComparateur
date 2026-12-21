package fr.meteocomparateur

import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.Locale

data class WeatherStation(val id: String, val name: String, val latitude: Double, val longitude: Double, val elevationM: Double?)
data class StationObservation(val validAt: Instant, val temperatureC: Double?, val windKmh: Double?)
data class ObservationSet(val station: WeatherStation, val distanceKm: Double, val observations: List<StationObservation>)

object NoaaObservationClient {
    private const val STATION_LIST_URL = "https://www.ncei.noaa.gov/oa/global-historical-climatology-network/hourly/doc/ghcnh-station-list.csv"
    private const val STATION_LIST_CACHE_MS = 30L * 24 * 60 * 60 * 1000

    fun fetch(context: android.content.Context, latitude: Double, longitude: Double, from: Instant, until: Instant): ObservationSet {
        val candidates = loadStations(context).filter { it.id.startsWith("FR", ignoreCase = true) }
            .map { it to distanceKm(latitude, longitude, it.latitude, it.longitude) }
            .filter { it.second <= 80.0 }.sortedBy { it.second }.take(8)
        if (candidates.isEmpty()) throw IllegalStateException("Aucune station NOAA française trouvée à moins de 80 km.")
        val years = (from.atZone(ZoneOffset.UTC).year..until.atZone(ZoneOffset.UTC).year)
        var lastError: Exception? = null
        for ((station, distance) in candidates) {
            try {
                val observations = years.flatMap { loadYearCached(context, station, it) }
                    .filter { !it.validAt.isBefore(from) && !it.validAt.isAfter(until) }
                if (observations.isNotEmpty()) return ObservationSet(station, distance, observations)
            } catch (error: Exception) { lastError = error }
        }
        throw IllegalStateException(lastError?.message ?: "Aucune station NOAA proche ne fournit de relevés horaires sur la période.")
    }

    private fun loadStations(context: android.content.Context): List<WeatherStation> {
        val file = java.io.File(context.filesDir, "ghcnh-station-list.csv")
        val prefs = context.getSharedPreferences("noaa_observations", android.content.Context.MODE_PRIVATE)
        val fetchedAt = prefs.getLong("station_list_fetched_at", 0L)
        if (!file.exists() || System.currentTimeMillis() - fetchedAt > STATION_LIST_CACHE_MS) {
            val body = get(STATION_LIST_URL)
            file.writeText(body, Charsets.UTF_8)
            prefs.edit().putLong("station_list_fetched_at", System.currentTimeMillis()).apply()
        }
        val lines = file.readLines(Charsets.UTF_8)
        if (lines.size < 2) throw IllegalStateException("Liste des stations NOAA vide ou invalide.")
        val header = parseCsv(lines.first()).map { it.trim().removePrefix("\uFEFF").uppercase(Locale.US) }
        fun index(vararg names: String): Int = names.firstNotNullOfOrNull { name -> header.indexOf(name).takeIf { it >= 0 } } ?: -1
        val idIndex = index("GHCN_ID", "STATION", "ID")
        val latIndex = index("LATITUDE")
        val lonIndex = index("LONGITUDE")
        val nameIndex = index("NAME", "STATION_NAME")
        val elevIndex = index("ELEVATION")
        if (idIndex < 0 || latIndex < 0 || lonIndex < 0) throw IllegalStateException("Format de la liste des stations NOAA non reconnu.")
        return lines.drop(1).mapNotNull { line ->
            val fields = parseCsv(line)
            val id = fields.getOrNull(idIndex)?.trim().orEmpty()
            val lat = fields.getOrNull(latIndex)?.toDoubleOrNull() ?: return@mapNotNull null
            val lon = fields.getOrNull(lonIndex)?.toDoubleOrNull() ?: return@mapNotNull null
            if (id.isBlank()) return@mapNotNull null
            WeatherStation(id, fields.getOrNull(nameIndex)?.trim().orEmpty().ifBlank { id }, lat, lon, fields.getOrNull(elevIndex)?.toDoubleOrNull())
        }
    }

    private fun loadYearCached(context: android.content.Context, station: WeatherStation, year: Int): List<StationObservation> {
        val file = java.io.File(context.cacheDir, "ghcnh_${station.id}_$year.psv")
        val stamp = java.io.File(context.cacheDir, "ghcnh_${station.id}_$year.stamp")
        val fresh = file.exists() && stamp.exists() && System.currentTimeMillis() - (stamp.readText().toLongOrNull() ?: 0L) < 24L * 60 * 60 * 1000
        if (!fresh) {
            val address = "https://noaa-ghcnh-pds.s3.amazonaws.com/hourly/access/by-year/$year/psv/GHCNh_${station.id}_$year.psv"
            file.writeText(get(address), Charsets.UTF_8)
            stamp.writeText(System.currentTimeMillis().toString())
        }
        return parseYear(station, year, file.readText(Charsets.UTF_8))
    }
    private fun loadYear(station: WeatherStation, year: Int): List<StationObservation> =
        parseYear(station, year, get("https://noaa-ghcnh-pds.s3.amazonaws.com/hourly/access/by-year/$year/psv/GHCNh_${station.id}_$year.psv"))

    private fun parseYear(station: WeatherStation, year: Int, body: String): List<StationObservation> {
        val lines = body.lineSequence().filter { it.isNotBlank() }.iterator()
        if (!lines.hasNext()) return emptyList()
        val header = lines.next().split('|').map { it.trim() }
        fun idx(name: String) = header.indexOf(name)
        val yearI = idx("Year").takeIf { it >= 0 } ?: idx("YEAR")
        val monthI = idx("Month").takeIf { it >= 0 } ?: idx("MONTH")
        val dayI = idx("Day").takeIf { it >= 0 } ?: idx("DAY")
        val hourI = idx("Hour").takeIf { it >= 0 } ?: idx("HOUR")
        val minuteI = idx("Minute").takeIf { it >= 0 } ?: idx("MINUTE")
        val tempI = idx("temperature")
        val tempQcI = idx("temperature_Quality_Code")
        val windI = idx("wind_speed")
        val windQcI = idx("wind_speed_Quality_Code")
        if (listOf(yearI, monthI, dayI, hourI, minuteI).any { it < 0 }) throw IllegalStateException("Horodatage NOAA non reconnu.")
        fun measure(fields: List<String>, valueIndex: Int, qcIndex: Int): Double? {
            if (valueIndex < 0) return null
            if (qcIndex >= 0 && fields.getOrNull(qcIndex)?.isNotBlank() == true) return null
            return fields.getOrNull(valueIndex)?.toDoubleOrNull()?.takeIf { it.isFinite() && it > -9000.0 }
        }
        return buildList {
            while (lines.hasNext()) {
                val fields = lines.next().split('|')
                val y = fields.getOrNull(yearI)?.toIntOrNull() ?: continue
                val m = fields.getOrNull(monthI)?.toIntOrNull() ?: continue
                val d = fields.getOrNull(dayI)?.toIntOrNull() ?: continue
                val h = fields.getOrNull(hourI)?.toIntOrNull() ?: continue
                val min = fields.getOrNull(minuteI)?.toIntOrNull() ?: continue
                val instant = try { LocalDateTime.of(y, m, d, h, min).toInstant(ZoneOffset.UTC) } catch (_: Exception) { continue }
                val temp = measure(fields, tempI, tempQcI)
                val windMs = measure(fields, windI, windQcI)
                if (temp == null && windMs == null) continue
                add(StationObservation(instant, temp, windMs?.times(3.6)))
            }
        }
    }

    private fun get(address: String): String {
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 20000; readTimeout = 30000
            setRequestProperty("Accept", "text/csv,text/plain,*/*")
            setRequestProperty("User-Agent", "MeteoComparateur/0.13 (https://github.com/shenri52/MeteoComparateur)")
        }
        try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (status !in 200..299) throw IllegalStateException("NOAA a répondu HTTP $status.")
            if (body.startsWith("<?xml", true) || body.contains("NoSuchKey")) throw IllegalStateException("Fichier d'observations NOAA indisponible pour cette station.")
            return body
        } finally { connection.disconnect() }
    }

    private fun parseCsv(line: String): List<String> {
        val values = mutableListOf<String>()
        val current = StringBuilder()
        var quoted = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '"') {
                if (quoted && i + 1 < line.length && line[i + 1] == '"') { current.append('"'); i++ } else quoted = !quoted
            } else if (c == ',' && !quoted) { values.add(current.toString()); current.setLength(0) } else current.append(c)
            i++
        }
        values.add(current.toString())
        return values
    }

    private fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val radius = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) + kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) * kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)
        return radius * 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
    }
}
