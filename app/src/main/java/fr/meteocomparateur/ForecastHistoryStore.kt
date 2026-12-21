package fr.meteocomparateur

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

data class ArchivedForecast(
    val provider: String,
    val issuedAt: Instant,
    val validAt: Instant,
    val temperatureC: Double?,
    val windKmh: Double?,
    val precipitationMm: Double?,
    val precipitationStartAt: Instant?,
    val precipitationEndAt: Instant?
)

object ForecastHistoryStore {
    private const val PREFS = "forecast_history"
    private const val MAX_RUNS_PER_CITY = 42
    private const val MIN_RUN_INTERVAL_SECONDS = 6 * 60 * 60L

    fun saveRun(
        context: Context,
        cityKey: String,
        issuedAt: Instant,
        providers: Map<String, List<ArchivedForecast>>
    ) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val key = "runs_" + cityKey.hashCode().toUInt().toString(16)
        val existing = try { JSONArray(prefs.getString(key, "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
        val lastIssue = if (existing.length() > 0) {
            try { Instant.parse(existing.getJSONObject(existing.length() - 1).getString("issuedAt")) } catch (_: Exception) { null }
        } else null
        if (lastIssue != null && kotlin.math.abs(issuedAt.epochSecond - lastIssue.epochSecond) < MIN_RUN_INTERVAL_SECONDS) return

        val run = JSONObject().put("issuedAt", issuedAt.toString()).put("providers", JSONArray().apply {
            providers.forEach { (name, forecasts) ->
                put(JSONObject().put("name", name).put("hours", JSONArray().apply {
                    forecasts.forEach { forecast ->
                        put(JSONObject().apply {
                            put("validAt", forecast.validAt.toString())
                            put("temperatureC", forecast.temperatureC ?: JSONObject.NULL)
                            put("windKmh", forecast.windKmh ?: JSONObject.NULL)
                            put("precipitationMm", forecast.precipitationMm ?: JSONObject.NULL)
                            put("precipitationStartAt", forecast.precipitationStartAt?.toString() ?: JSONObject.NULL)
                            put("precipitationEndAt", forecast.precipitationEndAt?.toString() ?: JSONObject.NULL)
                        })
                    }
                }))
            }
        })
        val updated = JSONArray()
        for (i in maxOf(0, existing.length() - MAX_RUNS_PER_CITY + 1) until existing.length()) {
            updated.put(existing.getJSONObject(i))
        }
        updated.put(run)
        prefs.edit().putString(key, updated.toString()).apply()
    }

    fun read(context: Context, cityKey: String): List<ArchivedForecast> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val key = "runs_" + cityKey.hashCode().toUInt().toString(16)
        val runs = try { JSONArray(prefs.getString(key, "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
        return buildList {
            for (i in 0 until runs.length()) {
                val run = runs.optJSONObject(i) ?: continue
                val issuedAt = try { Instant.parse(run.getString("issuedAt")) } catch (_: Exception) { continue }
                val providers = run.optJSONArray("providers") ?: continue
                for (p in 0 until providers.length()) {
                    val provider = providers.optJSONObject(p) ?: continue
                    val name = provider.optString("name")
                    val hours = provider.optJSONArray("hours") ?: continue
                    for (h in 0 until hours.length()) {
                        val item = hours.optJSONObject(h) ?: continue
                        val validAt = try { Instant.parse(item.getString("validAt")) } catch (_: Exception) { continue }
                        fun optionalInstant(field: String): Instant? = try {
                            item.optString(field).takeIf { it.isNotBlank() && it != "null" }?.let(Instant::parse)
                        } catch (_: Exception) { null }
                        add(ArchivedForecast(
                            name, issuedAt, validAt,
                            item.optDouble("temperatureC").takeIf { !item.isNull("temperatureC") },
                            item.optDouble("windKmh").takeIf { !item.isNull("windKmh") },
                            item.optDouble("precipitationMm").takeIf { !item.isNull("precipitationMm") },
                            optionalInstant("precipitationStartAt"),
                            optionalInstant("precipitationEndAt")
                        ))
                    }
                }
            }
        }
    }
}
