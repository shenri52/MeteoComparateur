package fr.meteocomparateur

import android.text.Html
import java.net.HttpURLConnection
import java.net.URL

internal enum class DepartmentVigilance(val label: String) {
    GREEN("Vert"),
    YELLOW("Jaune"),
    ORANGE("Orange"),
    RED("Rouge")
}

internal fun meteoFranceWidgetPath(departmentCode: String): String? {
    if (!departmentCode.matches(Regex("(?:[0-9]{2,3}|2A|2B)"))) return null
    return when (departmentCode) {
        "974" -> "vigilance/reunion"
        "976" -> "vigilance/mayotte"
        else -> "vigilance-departement/$departmentCode"
    }
}

/**
 * Reads the current-day department level from Météo-France's official accessible
 * vigilance page. If the page structure cannot be recognized, returns null rather
 * than assuming green.
 */
internal data class DepartmentVigilanceDays(
    val today: DepartmentVigilance?,
    val tomorrow: DepartmentVigilance?
)

internal object MeteoFranceVigilanceClient {
    fun fetchCurrentDayLevel(departmentCode: String): DepartmentVigilance? =
        fetchCurrentAndNextDayLevels(departmentCode)?.today

    /**
     * Reads both official daily bulletins in one request. A missing or unreadable
     * tomorrow section remains null; it must never be copied from today's level.
     */
    fun fetchCurrentAndNextDayLevels(departmentCode: String): DepartmentVigilanceDays? {
        if (!departmentCode.matches(Regex("(?:[0-9]{2,3}|2A|2B)"))) return null

        val connection = (URL("https://vigilance.meteofrance.fr/fr/vigilance-accessible")
            .openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12000
            readTimeout = 15000
            setRequestProperty("Accept", "text/html")
            setRequestProperty("Accept-Language", "fr-FR,fr;q=0.9")
            setRequestProperty("User-Agent", "MeteoVerif-Android")
        }

        try {
            val status = connection.responseCode
            if (status !in 200..299) return null
            val html = BoundedIo.readText(connection.inputStream, 2L * 1024L * 1024L)
            val plainText = Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY).toString()
            return parseCurrentAndNextDayLevels(plainText, departmentCode)
        } finally {
            connection.disconnect()
        }
    }

    internal fun parseCurrentDayLevel(
        pageText: String,
        departmentCode: String
    ): DepartmentVigilance? = parseCurrentAndNextDayLevels(pageText, departmentCode)?.today

    internal fun parseCurrentAndNextDayLevels(
        pageText: String,
        departmentCode: String
    ): DepartmentVigilanceDays? {
        if (!departmentCode.matches(Regex("(?:[0-9]{2,3}|2A|2B)"))) return null

        val text = pageText.replace('\u00A0', ' ')
        val headings = Regex("Vigilance météo et crues pour", RegexOption.IGNORE_CASE)
            .findAll(text).toList()
        if (headings.isEmpty()) return null

        val todayStart = headings[0].range.first
        val todayEnd = headings.getOrNull(1)?.range?.first ?: text.length
        val today = parseDayLevel(text.substring(todayStart, todayEnd), departmentCode)

        val tomorrow = headings.getOrNull(1)?.let { heading ->
            val tomorrowEnd = headings.getOrNull(2)?.range?.first ?: text.length
            parseDayLevel(text.substring(heading.range.first, tomorrowEnd), departmentCode)
        }

        return DepartmentVigilanceDays(today, tomorrow)
    }

    private fun parseDayLevel(dayText: String, departmentCode: String): DepartmentVigilance? {
        val codePattern = Regex("\\(\\s*" + Regex.escape(departmentCode) + "\\s*\\)", RegexOption.IGNORE_CASE)

        fun section(startMarker: String, endMarker: String): String? {
            val start = dayText.indexOf(startMarker, ignoreCase = true)
            if (start < 0) return null
            val end = dayText.indexOf(endMarker, start + startMarker.length, ignoreCase = true)
            return dayText.substring(start, if (end >= 0) end else dayText.length)
        }

        val red = section(
            "Nom des départements en vigilance rouge",
            "Définition de la vigilance orange"
        ) ?: return null
        val orange = section(
            "Nom des départements en vigilance orange",
            "Définition de la vigilance jaune"
        ) ?: return null

        val yellowCountStart = Regex(
            "\\b[0-9]+\\s+départements?\\s+en\\s+jaune\\b",
            RegexOption.IGNORE_CASE
        ).find(dayText)?.range?.first
        val yellowListStart = dayText.indexOf(
            "nom des départements en vigilance jaune",
            ignoreCase = true
        ).takeIf { it >= 0 }
        val yellowStart = listOfNotNull(yellowCountStart, yellowListStart).minOrNull() ?: return null
        val yellow = dayText.substring(yellowStart)

        return when {
            codePattern.containsMatchIn(red) -> DepartmentVigilance.RED
            codePattern.containsMatchIn(orange) -> DepartmentVigilance.ORANGE
            codePattern.containsMatchIn(yellow) -> DepartmentVigilance.YELLOW
            // The accessible page has a separate overseas section; do not infer green
            // for an overseas department that is absent from the mainland lists.
            departmentCode.toIntOrNull()?.let { it >= 971 } == true -> null
            else -> DepartmentVigilance.GREEN
        }
    }
}
