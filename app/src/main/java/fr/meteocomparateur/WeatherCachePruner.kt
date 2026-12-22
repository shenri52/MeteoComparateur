package fr.meteocomparateur

import android.content.SharedPreferences

/**
 * Keeps provider response caches bounded across all locations previously consulted.
 *
 * Cache values and their timestamp are stored as a pair:
 *   <data-key> + <timestamp-suffix>
 */
object WeatherCachePruner {
    fun prune(
        preferences: SharedPreferences,
        dataKeyPrefix: String,
        timestampSuffix: String,
        ttlMillis: Long,
        maxEntries: Int,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val all = preferences.all
        val editor = preferences.edit()
        val validEntries = mutableListOf<Pair<String, Long>>()

        all.keys
            .filter { it.startsWith(dataKeyPrefix) && !it.endsWith(timestampSuffix) }
            .forEach { dataKey ->
                val timestampKey = dataKey + timestampSuffix
                val fetchedAt = all[timestampKey] as? Long
                if (fetchedAt == null || fetchedAt > nowMillis || nowMillis - fetchedAt >= ttlMillis) {
                    editor.remove(dataKey)
                    editor.remove(timestampKey)
                } else {
                    validEntries += dataKey to fetchedAt
                }
            }

        // Remove timestamp records whose cache payload has already disappeared.
        all.keys
            .filter { it.startsWith(dataKeyPrefix) && it.endsWith(timestampSuffix) }
            .forEach { timestampKey ->
                val dataKey = timestampKey.removeSuffix(timestampSuffix)
                if (!all.containsKey(dataKey)) editor.remove(timestampKey)
            }

        // Bound storage even if the user has consulted many different cities.
        validEntries
            .sortedByDescending { it.second }
            .drop(maxEntries.coerceAtLeast(1))
            .forEach { (dataKey, _) ->
                editor.remove(dataKey)
                editor.remove(dataKey + timestampSuffix)
            }

        editor.apply()
    }
}
