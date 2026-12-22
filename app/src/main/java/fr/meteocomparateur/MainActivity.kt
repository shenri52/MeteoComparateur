package fr.meteocomparateur

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ScrollView
import android.widget.TextView
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.Geocoder
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private val ink = Color.rgb(28, 43, 66)
    private val muted = Color.rgb(103, 119, 142)
    private val blue = Color.rgb(38, 112, 220)
    private val page = Color.rgb(244, 247, 252)
    private val worker = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private lateinit var cityInput: EditText
    private lateinit var searchStatus: TextView
    private lateinit var searchResults: LinearLayout
    private lateinit var searchPanel: LinearLayout
    private lateinit var selectedCity: TextView
    private lateinit var weatherStatus: TextView
    private lateinit var providersContainer: LinearLayout
    private lateinit var comparisonContainer: LinearLayout
    private val providerHourScrolls = mutableListOf<HorizontalScrollView>()
    private lateinit var refreshButton: Button
    private var refreshInProgress = false
    private var firstResume = true
    private var searchVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = page
        window.navigationBarColor = page
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(page) }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(28))
        }
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)

        val header = card().apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(13), dp(12), dp(13))
            background = rounded(Color.WHITE, 18)
        }
        header.addView(ComparisonLogoView(this), LinearLayout.LayoutParams(dp(56), dp(48)))
        val brandText = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(8), 0, 0, 0) }
        brandText.addView(title("Météo Comparateur", 15f).apply {
            setTextColor(blue); includeFontPadding = false; maxLines = 1; isSingleLine = true
            ellipsize = android.text.TextUtils.TruncateAt.END
        })
        header.addView(brandText, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(TextView(this).apply {
            text = "☰"; textSize = 25f; setTextColor(ink); gravity = Gravity.CENTER
            contentDescription = "Ouvrir le menu"
            setOnClickListener { showMainMenu(this) }
        }, LinearLayout.LayoutParams(dp(42), dp(46)))
        content.addView(header, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(18) })
        content.addView(label("Météo sur 24 h", 22f, ink, true).apply { setPadding(0, 0, 0, dp(10)) })

        val cityLine = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(8), dp(8))
            background = rounded(Color.WHITE, 16)
            elevation = dp(1).toFloat()
        }
        selectedCity = label("Aucune ville sélectionnée", 14f, muted).apply {
            setSingleLine(true); ellipsize = android.text.TextUtils.TruncateAt.END
            setOnClickListener { if (!searchVisible) toggleCitySearch() }
        }
        cityLine.addView(selectedCity, LinearLayout.LayoutParams(0, -2, 1f))
        cityLine.addView(TextView(this).apply {
            text = "📍"; textSize = 22f; gravity = Gravity.CENTER
            contentDescription = "Utiliser ma position"
            setOnClickListener { locateMe() }
        }, LinearLayout.LayoutParams(dp(42), dp(40)))
        content.addView(cityLine)

        searchPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(0, dp(10), 0, dp(4))
        }
        cityInput = EditText(this).apply {
            hint = "Ville ou code postal (ex. : Metz)"
            textSize = 15f
            setSingleLine(true)
            setPadding(dp(14), 0, dp(14), 0)
            background = rounded(Color.WHITE, 12)
        }
        searchPanel.addView(cityInput, LinearLayout.LayoutParams(-1, dp(50)))
        searchPanel.addView(Button(this).apply {
            text = "Rechercher"; isAllCaps = false; textSize = 14f
            setTextColor(Color.WHITE); background = rounded(blue, 12)
            setOnClickListener { searchCities() }
        }, LinearLayout.LayoutParams(-1, dp(44)).apply { topMargin = dp(8) })
        searchStatus = label("", 12f, muted).apply { setPadding(0, dp(6), 0, dp(4)) }
        searchPanel.addView(searchStatus)
        searchResults = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        searchPanel.addView(searchResults)
        content.addView(searchPanel)

        refreshButton = Button(this).apply {
            text = "Actualiser"; isAllCaps = false; textSize = 14f
            setTextColor(Color.WHITE); background = rounded(blue, 12)
            setOnClickListener { refreshWeather(forceRefresh = true) }
        }
        content.addView(refreshButton, LinearLayout.LayoutParams(-1, dp(46)).apply {
            topMargin = dp(2); bottomMargin = dp(12)
        })
        weatherStatus = label("Chargement des prévisions…", 13f, muted)
        content.addView(weatherStatus)
        val quickNavigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(12))
        }
        fun quickAction(caption: String, action: () -> Unit) {
            quickNavigation.addView(Button(this).apply {
                text = caption
                isAllCaps = false
                textSize = 11f
                setTextColor(blue)
                background = rounded(Color.WHITE, 12)
                setOnClickListener { action() }
            }, LinearLayout.LayoutParams(0, dp(42), 1f).apply { rightMargin = dp(5) })
        }
        quickAction("Résumé") { showSummary() }
        quickAction("Détail horaire") { showHourlyDetail() }
        quickAction("Fiabilité") { showReliability() }
        content.addView(quickNavigation, LinearLayout.LayoutParams(-1, -2))
        comparisonContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(comparisonContainer)
        providersContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        content.addView(providersContainer)
        content.addView(label("Version 0.14.1", 11f, muted).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(22), 0, dp(4))
        })

        val savedCity = prefs.getString("city", null)
        selectedCity.text = savedCity?.substringBefore("\n") ?: "Aucune ville sélectionnée"
        if (!savedCity.isNullOrBlank()) {
            cityInput.setText(savedCity.substringBefore(","))
        } else {
            weatherStatus.text = "Choisissez une ville pour afficher les prévisions."
            searchVisible = true
            searchPanel.visibility = View.VISIBLE
        }
        if (!savedCity.isNullOrBlank()) refreshWeather()
    }

    override fun onResume() {
        super.onResume()
        if (firstResume) firstResume = false else if (::providersContainer.isInitialized) refreshWeather()
    }

    private fun archiveForecasts(
        provider: String,
        forecasts: List<ForecastCardData>,
        precipitationStartOffsetSeconds: Long,
        precipitationEndOffsetSeconds: Long
    ): List<ArchivedForecast> = forecasts.mapNotNull { forecast ->
        val validAt = try { Instant.parse(forecast.slotKey) } catch (_: Exception) { null } ?: return@mapNotNull null
        ArchivedForecast(
            provider, Instant.now(), validAt, forecast.temperature, forecast.windKmh, forecast.precipitationMm,
            forecast.precipitationMm?.let { validAt.plusSeconds(precipitationStartOffsetSeconds) },
            forecast.precipitationMm?.let { validAt.plusSeconds(precipitationEndOffsetSeconds) }
        )
    }
    private fun showMainMenu(anchor: View) {
        val menu = PopupMenu(this, anchor)
        menu.menu.add("Paramètres").setOnMenuItemClickListener { showSettings(); true }
        menu.menu.add("À propos").setOnMenuItemClickListener { showHelp(); true }
        menu.show()
    }

    private fun showSummary() {
        comparisonContainer.visibility = View.VISIBLE
        providersContainer.visibility = View.GONE
    }

    private fun showHourlyDetail() {
        comparisonContainer.visibility = View.GONE
        providersContainer.visibility = View.VISIBLE
    }
    private fun showSettings() {
        val loading = AlertDialog.Builder(this).setTitle("Paramètres")
            .setMessage("Chargement des villes disponibles…")
            .setNegativeButton("Fermer", null).create()
        loading.show()
        worker.execute {
            try {
                val url = java.net.URL("https://raw.githubusercontent.com/shenri52/MeteoComparateur/main/data/reliability-summary.json")
                val connection = url.openConnection() as java.net.HttpURLConnection
                connection.connectTimeout = 12000
                connection.readTimeout = 15000
                val summary = try {
                    if (connection.responseCode !in 200..299) throw IllegalStateException("Statistiques centrales indisponibles.")
                    org.json.JSONObject(connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
                } finally { connection.disconnect() }
                val cities = summary.optJSONArray("cities") ?: org.json.JSONArray()
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    loading.dismiss()
                    val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
                    val selected = prefs.getStringSet("reliability_cities", emptySet())?.toMutableSet() ?: mutableSetOf()
                    var settingsDialog: AlertDialog? = null
                    val checks = linkedMapOf<String, CheckBox>()
                    val panel = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(dp(20), dp(12), dp(20), dp(8))
                    }
                    panel.addView(title("Ville météo principale", 16f))
                    panel.addView(label(prefs.getString("city", "Aucune ville sélectionnée") ?: "Aucune ville sélectionnée", 13f, muted))
                    panel.addView(Button(this).apply {
                        text = "Choisir une autre ville"; isAllCaps = false
                        setOnClickListener {
                            settingsDialog?.dismiss()
                            if (!searchVisible) toggleCitySearch()
                        }
                    }, LinearLayout.LayoutParams(-1, dp(44)).apply { topMargin = dp(5); bottomMargin = dp(16) })
                    panel.addView(title("Villes suivies pour la fiabilité", 16f))
                    panel.addView(label("Sélectionnez jusqu'à cinq villes parmi celles configurées pour la collecte centralisée.", 12f, muted))
                    if (cities.length() == 0) panel.addView(label("Aucune ville disponible dans l'archive.", 13f, muted))
                    for (i in 0 until cities.length()) {
                        val city = cities.optJSONObject(i) ?: continue
                        val id = city.optString("city_id")
                        val station = city.optJSONObject("selected_station")
                        val detail = station?.let { " • " + it.optString("name") + " (" + it.optString("distance_km") + " km)" } ?: " • station à valider"
                        val check = CheckBox(this).apply {
                            text = city.optString("city") + detail
                            textSize = 13f
                            setTextColor(ink)
                            isChecked = selected.isEmpty() || selected.contains(id)
                        }
                        checks[id] = check
                        panel.addView(check, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(5) })

                        val candidates = city.optJSONArray("station_candidates") ?: org.json.JSONArray()
                        val configuredStation = city.optJSONObject("selected_station")?.optString("id").orEmpty()
                        val stationKey = "reliability_station_$id"
                        val stationPrefs = prefs.getString(stationKey, configuredStation).orEmpty()
                        val currentStation = (0 until candidates.length()).mapNotNull { candidates.optJSONObject(it) }
                            .firstOrNull { it.optString("id") == stationPrefs }
                        val stationButton = Button(this).apply {
                            isAllCaps = false
                            textSize = 11f
                            text = currentStation?.let {
                                "Station : ${it.optString("name")} • ${it.optString("distance_km")} km"
                            } ?: "Choisir la station de référence"
                            setOnClickListener {
                                val options = (0 until candidates.length()).mapNotNull { candidates.optJSONObject(it) }
                                if (options.isEmpty()) {
                                    android.widget.Toast.makeText(this@MainActivity, "Aucune station proposée.", android.widget.Toast.LENGTH_SHORT).show()
                                } else {
                                    val labels = options.map { "${it.optString("name")} — ${it.optString("distance_km")} km" }.toTypedArray()
                                    val checkedIndex = options.indexOfFirst { it.optString("id") == prefs.getString(stationKey, configuredStation) }
                                    AlertDialog.Builder(this@MainActivity)
                                        .setTitle("Station de référence — ${city.optString("city")}")
                                        .setSingleChoiceItems(labels, checkedIndex) { stationDialog, selectedIndex ->
                                            val chosen = options[selectedIndex]
                                            prefs.edit().putString(stationKey, chosen.optString("id")).apply()
                                            text = "Station : ${chosen.optString("name")} • ${chosen.optString("distance_km")} km"
                                            stationDialog.dismiss()
                                        }
                                        .setNegativeButton("Annuler", null).show()
                                }
                            }
                        }
                        panel.addView(stationButton, LinearLayout.LayoutParams(-1, dp(40)).apply {
                            leftMargin = dp(20); rightMargin = dp(4); bottomMargin = dp(8)
                        })
                    }
                    panel.addView(Button(this).apply {
                        text = "Ajouter une ville de collecte"; isAllCaps = false; textSize = 13f
                        setTextColor(blue); background = rounded(Color.rgb(239, 245, 255), 12)
                        setOnClickListener { requestCollectionCity() }
                    }, LinearLayout.LayoutParams(-1, dp(44)).apply { topMargin = dp(14) })
                    panel.addView(label("La sélection des villes et stations est enregistrée sur ce téléphone. Pour créer une nouvelle collecte centrale, l'application ouvre une demande GitHub préremplie : le référentiel ne peut pas être modifié directement depuis le téléphone sans identifiant sécurisé.", 11f, muted).apply {
                        setPadding(0, dp(12), 0, 0)
                    })
                    val scroll = ScrollView(this).apply { addView(panel) }
                    val dialog = AlertDialog.Builder(this)
                        .setTitle("Paramètres").setView(scroll)
                        .setNegativeButton("Annuler", null).setPositiveButton("Enregistrer", null).create()
                    settingsDialog = dialog
                    dialog.show()
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val chosen = checks.filterValues { it.isChecked }.keys.toMutableSet()
                        if (chosen.size > 5) {
                            android.widget.Toast.makeText(this, "Cinq villes maximum.", android.widget.Toast.LENGTH_SHORT).show()
                            return@setOnClickListener
                        }
                        prefs.edit().putStringSet("reliability_cities", chosen).apply()
                        dialog.dismiss()
                        android.widget.Toast.makeText(this, "Paramètres enregistrés.", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (error: Exception) {
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    loading.dismiss()
                    AlertDialog.Builder(this).setTitle("Paramètres")
                        .setMessage(error.message ?: "Impossible de charger les villes.")
                        .setPositiveButton("Fermer", null).show()
                }
            }
        }
    }

    private fun showReliability() {
        val progress = AlertDialog.Builder(this).setTitle("Fiabilité des modèles")
            .setMessage("Récupération des statistiques centralisées…")
            .setNegativeButton("Fermer", null).create()
        progress.show()
        worker.execute {
            try {
                val address = "https://raw.githubusercontent.com/shenri52/MeteoComparateur/main/data/reliability-summary.json"
                val connection = (java.net.URL(address).openConnection() as java.net.HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12000
                    readTimeout = 15000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Cache-Control", "no-cache")
                }
                val summary = try {
                    val status = connection.responseCode
                    val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                    val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                    if (status !in 200..299) throw IllegalStateException("Serveur de statistiques : HTTP $status.")
                    org.json.JSONObject(body)
                } finally { connection.disconnect() }

                val generalRows = summary.optJSONArray("general_scores") ?: org.json.JSONArray()
                val allCities = summary.optJSONArray("cities") ?: org.json.JSONArray()
                val monthly = summary.optJSONArray("monthly_scores") ?: org.json.JSONArray()
                val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
                val selectedIds = prefs.getStringSet("reliability_cities", emptySet())?.toSet().orEmpty()
                val cities = org.json.JSONArray().apply {
                    for (i in 0 until allCities.length()) {
                        val item = allCities.optJSONObject(i) ?: continue
                        if (selectedIds.isEmpty() || selectedIds.contains(item.optString("city_id"))) put(item)
                    }
                }
                val stationByCity = linkedMapOf<String, String>()
                for (i in 0 until cities.length()) {
                    val city = cities.optJSONObject(i) ?: continue
                    val cityId = city.optString("city_id")
                    val candidates = city.optJSONArray("station_candidates") ?: org.json.JSONArray()
                    val configured = city.optJSONObject("selected_station")?.optString("id").orEmpty()
                    val saved = prefs.getString("reliability_station_$cityId", configured).orEmpty()
                    val chosen = (0 until candidates.length()).mapNotNull { candidates.optJSONObject(it) }
                        .firstOrNull { it.optString("id") == saved }
                    stationByCity[cityId] = chosen?.optString("id") ?: configured
                }

                val tempByProvider = linkedMapOf<String, MutableList<Double>>()
                val windByProvider = linkedMapOf<String, MutableList<Double>>()
                for (i in 0 until generalRows.length()) {
                    val item = generalRows.optJSONObject(i) ?: continue
                    val cityId = item.optString("city_id")
                    if (stationByCity[cityId] != item.optString("station_id")) continue
                    val provider = item.optString("provider")
                    val temp = item.optDouble("temperature_mae_equal_city", Double.NaN)
                    val wind = item.optDouble("wind_mae_equal_city", Double.NaN)
                    if (temp.isFinite()) tempByProvider.getOrPut(provider) { mutableListOf() }.add(temp)
                    if (wind.isFinite()) windByProvider.getOrPut(provider) { mutableListOf() }.add(wind)
                }

                val report = buildString {
                    append("Statistiques centralisées sur GitHub\n")
                    append("Mise à jour : ").append(summary.optString("updated_at", "inconnue")).append("\n")
                    append("Collecte toutes les 6 heures • délai observations : 96 h\n")
                    append("Les deux stations sont évaluées séparément. Le choix de station est enregistré sur cet appareil.\n\n")
                    append("FIABILITÉ GÉNÉRALE (moyenne équilibrée par ville)\n")
                    val providers = (tempByProvider.keys + windByProvider.keys).distinct()
                    if (providers.isEmpty()) append("Pas encore de score exploitable : les observations doivent s'accumuler pendant au moins 96 h et atteindre 24 échantillons.\n")
                    for (provider in providers) {
                        val temps = tempByProvider[provider].orEmpty()
                        val winds = windByProvider[provider].orEmpty()
                        append(provider).append("\n")
                        append("Température : ")
                        append(if (temps.isEmpty()) "—" else String.format(Locale.FRANCE, "MAE %.2f °C", temps.average()))
                        append(" • villes : ").append(temps.size).append("\n")
                        append("Vent : ")
                        append(if (winds.isEmpty()) "—" else String.format(Locale.FRANCE, "MAE %.2f km/h", winds.average()))
                        append(" • villes : ").append(winds.size).append("\n\n")
                    }
                    append("VILLES ET STATIONS\n")
                    for (i in 0 until cities.length()) {
                        val city = cities.optJSONObject(i) ?: continue
                        val cityId = city.optString("city_id")
                        val chosenId = stationByCity[cityId].orEmpty()
                        val candidates = city.optJSONArray("station_candidates") ?: org.json.JSONArray()
                        val chosen = (0 until candidates.length()).mapNotNull { candidates.optJSONObject(it) }
                            .firstOrNull { it.optString("id") == chosenId }
                        append("\n").append(city.optString("city")).append("\n")
                        if (chosen != null) {
                            append("Station choisie : ").append(chosen.optString("name"))
                                .append(" • ").append(chosen.optString("distance_km")).append(" km\n")
                        } else append("Station de référence non disponible.\n")
                        append("Stations proposées :\n")
                        for (j in 0 until candidates.length()) {
                            val station = candidates.optJSONObject(j) ?: continue
                            append(if (station.optString("id") == chosenId) "  ✓ " else "  • ")
                                .append(station.optString("name"))
                                .append(" : ").append(station.optString("distance_km")).append(" km\n")
                        }
                        val stationStatuses = city.optJSONArray("station_observations") ?: org.json.JSONArray()
                        for (j in 0 until stationStatuses.length()) {
                            val stationStatus = stationStatuses.optJSONObject(j) ?: continue
                            if (stationStatus.optString("station_id") == chosenId) {
                                append("Observations station choisie : ")
                                    .append(stationStatus.optString("observation_status"))
                                    .append(" • ").append(stationStatus.optInt("observation_count_loaded"))
                                    .append(" relevés chargés\n")
                            }
                        }
                    }
                    var shownMonthly = 0
                    for (i in 0 until monthly.length()) {
                        val item = monthly.optJSONObject(i) ?: continue
                        if (stationByCity[item.optString("city_id")] != item.optString("station_id")) continue
                        if (shownMonthly == 0) append("\nDÉTAIL MENSUEL (station choisie)\n")
                        shownMonthly++
                        append(item.optString("city")).append(" • ").append(item.optString("station_name"))
                            .append(" • ").append(item.optString("provider"))
                            .append(" • ").append(item.optString("month")).append("\n")
                        val temp = item.optJSONObject("temperature")
                        val wind = item.optJSONObject("wind")
                        if (temp != null) append("Température : ").append(temp.optString("mae", "—"))
                            .append(" °C • n=").append(temp.optInt("samples")).append("\n")
                        if (wind != null) append("Vent : ").append(wind.optString("mae", "—"))
                            .append(" km/h • n=").append(wind.optInt("samples")).append("\n")
                    }
                    if (shownMonthly == 0) append("\nAucun détail mensuel disponible pour le moment.\n")
                    append("\nMAE = erreur absolue moyenne ; plus elle est faible, mieux c'est. Les résultats restent indicatifs tant que l'échantillon est limité.")
                }
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    progress.dismiss()
                    AlertDialog.Builder(this).setTitle("Fiabilité des modèles")
                        .setMessage(report)
                        .setNeutralButton("Choisir une station") { _, _ -> showStationChooser(cities) }
                        .setPositiveButton("Fermer", null).show()
                }
            } catch (error: Exception) {
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    progress.dismiss()
                    AlertDialog.Builder(this).setTitle("Fiabilité indisponible")
                        .setMessage(error.message ?: "Impossible de récupérer les statistiques centralisées.")
                        .setPositiveButton("Fermer", null).show()
                }
            }
        }
    }

    private fun showStationChooser(cities: org.json.JSONArray) {
        val availableCities = (0 until cities.length()).mapNotNull { cities.optJSONObject(it) }
        if (availableCities.isEmpty()) {
            AlertDialog.Builder(this).setMessage("Aucune ville disponible pour choisir une station.")
                .setPositiveButton("Fermer", null).show()
            return
        }
        AlertDialog.Builder(this).setTitle("Choisir une ville")
            .setItems(availableCities.map { it.optString("city") }.toTypedArray()) { _, cityIndex ->
                val city = availableCities[cityIndex]
                val cityId = city.optString("city_id")
                val candidates = city.optJSONArray("station_candidates") ?: org.json.JSONArray()
                val stations = (0 until candidates.length()).mapNotNull { candidates.optJSONObject(it) }
                if (stations.isEmpty()) {
                    android.widget.Toast.makeText(this, "Aucune station candidate pour cette ville.", android.widget.Toast.LENGTH_SHORT).show()
                    return@setItems
                }
                val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
                val configured = city.optJSONObject("selected_station")?.optString("id").orEmpty()
                val selectedId = prefs.getString("reliability_station_$cityId", configured)
                val checked = stations.indexOfFirst { it.optString("id") == selectedId }
                val labels = stations.map {
                    "${it.optString("name")} — ${it.optString("distance_km")} km"
                }.toTypedArray()
                AlertDialog.Builder(this).setTitle("Station de référence — ${city.optString("city")}")
                    .setSingleChoiceItems(labels, checked) { dialog, stationIndex ->
                        prefs.edit().putString("reliability_station_$cityId", stations[stationIndex].optString("id")).apply()
                        dialog.dismiss()
                        showReliability()
                    }
                    .setNegativeButton("Annuler", null).show()
            }
            .setNegativeButton("Fermer", null).show()
    }

    private fun showHelp() {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(8))
        }
        fun centered(text: String, size: Float, color: Int, bold: Boolean = false) {
            panel.addView(TextView(this).apply {
                this.text = text; textSize = size; setTextColor(color)
                gravity = Gravity.CENTER
                if (bold) setTypeface(null, Typeface.BOLD)
                setPadding(0, dp(4), 0, dp(6))
            })
        }
        centered("À propos", 17f, blue, true)
        centered("Météo Comparateur", 19f, blue, true)
        centered("Compare les prévisions de quatre sources sur les prochaines 24 heures. Les horaires sont affichés en heure locale.", 13f, ink)
        centered("Samuel HENRI • développement IA", 12f, ink)
        val repoLink = TextView(this).apply {
            text = "Dépôt GitHub : github.com/shenri52/MeteoComparateur"
            textSize = 12f; setTextColor(blue); gravity = Gravity.CENTER
            setOnClickListener {
                startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,
                    android.net.Uri.parse("https://github.com/shenri52/MeteoComparateur")))
            }
        }
        panel.addView(repoLink)
        panel.addView(View(this).apply { setBackgroundColor(Color.rgb(215, 223, 234)) },
            LinearLayout.LayoutParams(-1, dp(1)).apply { topMargin = dp(12); bottomMargin = dp(10) })

        val sourceRows = listOf(
            listOf(
                "Météo-France" to "Modèle AROME France HD de Météo-France, distribué par Open-Meteo. Aucune clé ni aucun compte à créer. AROME est le modèle français à haute résolution.\n\nAttribution : modèle Météo-France, distribution Open-Meteo. Licence Ouverte Etalab 2.0.\n\nDocumentation : open-meteo.com/en/docs/meteofrance-api",
                "Météo Allemagne" to "Modèle ICON EU du service météorologique allemand, distribué par Open-Meteo. Aucune clé ni aucun compte à créer.\n\nCe modèle apporte une comparaison indépendante d'AROME et d'ECMWF.\n\nDocumentation : open-meteo.com/en/docs"
            ),
            listOf(
                "Infoclimat" to "Prévisions du modèle GFS diffusées par Infoclimat. Aucune clé à saisir : l'application adapte automatiquement les coordonnées à la ville choisie.\n\nLes précipitations sont des cumuls sur 3 heures ; elles ne sont donc pas directement équivalentes aux cumuls horaires des autres modèles.\n\nConditions : usage raisonnable et non commercial ; moins de 5 000 requêtes par 24 h et moins d'une requête par seconde. L'application limite les appels et conserve les réponses en cache.\n\nAPI : infoclimat.fr/api-previsions-meteo.html",
                "MET Norway" to "Prévisions du service MET Norway. Pour la France, elles reposent notamment sur le modèle global ECMWF HRES. L'application s'identifie automatiquement avec un User-Agent dédié.\n\nConditions : respecter les règles de cache et de fréquence et afficher l'attribution MET Norway.\n\nDocumentation : api.met.no"
            )
        )
        sourceRows.forEach { row ->
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            row.forEach { (name, description) ->
                line.addView(Button(this).apply {
                    text = name; isAllCaps = false; textSize = 12f
                    setTextColor(blue); background = rounded(Color.WHITE, 12)
                    setOnClickListener {
                        AlertDialog.Builder(this@MainActivity).setTitle(name).setMessage(description)
                            .setPositiveButton("Fermer", null).show()
                    }
                }, LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                    if (name == "Météo-France" || name == "Infoclimat") rightMargin = dp(6)
                    else leftMargin = dp(6)
                })
            }
            panel.addView(line, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        }
        centered("Open-Meteo distribue les données AROME et ICON utilisées dans l'application.", 11f, muted)
        AlertDialog.Builder(this).setView(ScrollView(this).apply { addView(panel) })
            .setPositiveButton("Fermer", null).show()
    }

    private fun requestCollectionCity() {
        val input = EditText(this).apply {
            hint = "Nom de la commune ou code postal"
            textSize = 15f; setSingleLine(true); setPadding(dp(12), 0, dp(12), 0)
        }
        val dialog = AlertDialog.Builder(this).setTitle("Ajouter une ville de collecte")
            .setMessage("Recherchez la commune. Une demande GitHub préremplie sera ouverte pour l'ajouter au référentiel central.")
            .setView(input).setNegativeButton("Annuler", null).setPositiveButton("Rechercher", null).create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val query = input.text.toString().trim()
            if (query.length < 2) {
                input.error = "Saisissez au moins deux caractères."
                return@setOnClickListener
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
            worker.execute {
                try {
                    val matches = CitySearchClient.search(query)
                    mainHandler.post {
                        if (isFinishing || isDestroyed) return@post
                        dialog.dismiss()
                        if (matches.isEmpty()) {
                            AlertDialog.Builder(this).setMessage("Aucune commune trouvée en France.")
                                .setPositiveButton("Fermer", null).show()
                            return@post
                        }
                        val labels = matches.map { it.displayName() }.toTypedArray()
                        AlertDialog.Builder(this).setTitle("Choisir la commune")
                            .setItems(labels) { _, index ->
                                val city = matches[index]
                                val title = java.net.URLEncoder.encode("Ajout collecte : ${city.name}", "UTF-8")
                                val bodyText = "Commune : ${city.name}\nRégion / département retourné par la recherche : ${city.admin1 ?: "à déterminer"}\nPays : ${city.country}\nLatitude : ${city.latitude}\nLongitude : ${city.longitude}\nFuseau horaire : ${city.timezone}\n\nMerci d'ajouter cette ville au référentiel de collecte et de définir les départements limitrophes ainsi que les deux stations candidates."
                                val body = java.net.URLEncoder.encode(bodyText, "UTF-8")
                                val url = "https://github.com/shenri52/MeteoComparateur/issues/new?title=$title&body=$body"
                                startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)))
                            }.setNegativeButton("Annuler", null).show()
                    }
                } catch (error: Exception) {
                    mainHandler.post {
                        if (isFinishing || isDestroyed) return@post
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = true
                        input.error = error.message ?: "Recherche impossible."
                    }
                }
            }
        }
    }

    private fun toggleCitySearch() {
        searchVisible = !searchVisible
        searchPanel.visibility = if (searchVisible) View.VISIBLE else View.GONE
        if (searchVisible) cityInput.requestFocus()
    }

    private fun searchCities() {
        val query = cityInput.text.toString().trim()
        searchResults.removeAllViews()
        if (query.length < 2) { searchStatus.text = "Saisissez au moins deux caractères."; return }
        searchStatus.text = "Recherche en cours…"
        worker.execute {
            try {
                val matches = CitySearchClient.search(query)
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    searchResults.removeAllViews()
                    if (matches.isEmpty()) searchStatus.text = "Aucune ville trouvée en France."
                    else {
                        searchStatus.text = "Choisissez une commune :"
                        matches.forEach { city ->
                            val item = TextView(this).apply {
                                text = city.displayName(); textSize = 14f; setTextColor(ink)
                                setPadding(dp(13), dp(12), dp(13), dp(12))
                                background = rounded(Color.WHITE, 10); isClickable = true
                                setOnClickListener { selectCity(city) }
                            }
                            searchResults.addView(item, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(6) })
                        }
                    }
                }
            } catch (error: Exception) {
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    searchStatus.text = "Recherche impossible : ${error.message ?: "erreur réseau"}"
                }
            }
        }
    }

    private fun selectCity(city: CityLocation) {
        getSharedPreferences("meteo_preferences", MODE_PRIVATE).edit()
            .putString("city", city.displayName()).putLong("geonames_id", city.id)
            .putString("latitude", city.latitude.toString()).putString("longitude", city.longitude.toString())
            .putString("timezone", city.timezone).putString("country", city.country).apply()
        selectedCity.text = city.displayName()
        cityInput.setText(city.name)
        cityInput.clearFocus()
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(cityInput.windowToken, 0)
        searchStatus.text = "Ville enregistrée."
        searchResults.removeAllViews()
        searchVisible = false
        searchPanel.visibility = View.GONE
        refreshWeather(forceRefresh = true)
    }

    private fun refreshWeather(forceRefresh: Boolean = false) {
        if (refreshInProgress) return
        val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
        val latitude = prefs.getString("latitude", null)?.toDoubleOrNull()
        val longitude = prefs.getString("longitude", null)?.toDoubleOrNull()
        val timezone = prefs.getString("timezone", "Europe/Paris") ?: "Europe/Paris"
        if (latitude == null || longitude == null) {
            weatherStatus.text = "Choisissez d’abord une ville dans Paramètres."
            return
        }
        refreshInProgress = true
        refreshButton.isEnabled = false
        refreshButton.text = "Actualisation…"
        weatherStatus.visibility = View.VISIBLE
        weatherStatus.text = "Mise à jour des prévisions…"
        providersContainer.removeAllViews()
        worker.execute {
            val periodStart = java.time.ZonedDateTime.now(ZoneId.of(timezone)).withMinute(0).withSecond(0).withNano(0).toInstant()
            val forecastIssuedAt = Instant.now()
            val periodEnd = periodStart.plusSeconds(24 * 3600)
            var infoclimatForecasts = emptyList<ForecastCardData>()
            var aromeForecasts = emptyList<ForecastCardData>()
            var iconForecasts = emptyList<ForecastCardData>()
            var metNorwayForecasts = emptyList<ForecastCardData>()
            var infoclimatStatus = ""
            var aromeStatus = ""
            var iconStatus = ""
            var metNorwayStatus = ""

            try {
                infoclimatForecasts = InfoclimatClient.fetchCached(this, latitude, longitude, timezone)
                    .filter { !it.validAt.isBefore(periodStart) && !it.validAt.isAfter(periodEnd) }
                    .map {
                        ForecastCardData(formatHour(it.validAt, timezone), it.temperatureC, it.humidityPercent, it.windKmh, it.precipitationMm, null, null, "Cumul de pluie sur 3 h", it.validAt.toString(), null, it.validAt.toString())
                    }
                if (infoclimatForecasts.isEmpty()) infoclimatStatus = "Aucune échéance exploitable."
            } catch (error: Exception) {
                infoclimatStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            try {
                val weather = OpenMeteoClient.fetchCached(this, latitude, longitude, timezone, "meteofrance_arome_france_hd", forceRefresh)
                aromeForecasts = weather.hourly.map {
                    ForecastCardData(it.time, it.temperature, it.humidityPercent, it.windKmh, it.precipitationMm, it.precipitationProbability, it.feelsLike, it.weatherCode?.let { code -> OpenMeteoClient.description(code) }, it.validAt.toString(), it.gustKmh, it.validAt.toString())
                }
                if (aromeForecasts.isEmpty()) aromeStatus = "Aucune échéance horaire disponible."
            } catch (error: Exception) {
                aromeStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            try {
                val weather = OpenMeteoClient.fetchCached(this, latitude, longitude, timezone, "icon_eu", forceRefresh)
                iconForecasts = weather.hourly.map {
                    ForecastCardData(it.time, it.temperature, it.humidityPercent, it.windKmh, it.precipitationMm, it.precipitationProbability, it.feelsLike, it.weatherCode?.let { code -> OpenMeteoClient.description(code) }, it.validAt.toString(), it.gustKmh)
                }
                if (iconForecasts.isEmpty()) iconStatus = "Aucune échéance horaire disponible."
            } catch (error: Exception) {
                iconStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            try {
                val met = MetNorwayClient.fetchCached(this, latitude, longitude)
                metNorwayForecasts = met.hourly.filter { !it.validAt.isBefore(periodStart) && it.validAt.isBefore(periodEnd) }.map {
                    ForecastCardData(formatHour(it.validAt, timezone), it.temperatureC, it.humidityPercent?.roundToInt(), it.windKmh, it.precipitationMm, null, null, metNorwayDescription(it.symbolCode), it.validAt.toString(), it.gustKmh, it.validAt.plusSeconds(3600).toString())
                }
                if (metNorwayForecasts.isEmpty()) metNorwayStatus = "Aucune échéance exploitable."
            } catch (error: Exception) {
                metNorwayStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            ForecastHistoryStore.saveRun(
                this,
                "${latitude},${longitude}",
                forecastIssuedAt,
                mapOf(
                    "Météo-France" to archiveForecasts("Météo-France", aromeForecasts, -3600L, 0L),
                    "DWD / ICON EU" to archiveForecasts("DWD / ICON EU", iconForecasts, -3600L, 0L),
                    "Infoclimat" to archiveForecasts("Infoclimat", infoclimatForecasts, -10800L, 0L),
                    "MET Norway" to archiveForecasts("MET Norway", metNorwayForecasts, 0L, 3600L)
                )
            )
            // Les comparaisons utilisent l'instant exact, pas seulement HH:mm :
            // cela évite de confondre deux échéances de dates différentes.
            val allInstants = (infoclimatForecasts + aromeForecasts + iconForecasts + metNorwayForecasts)
                .mapNotNull { forecast -> try { Instant.parse(forecast.slotKey) } catch (_: Exception) { null } }
                .distinct()
                .sorted()
            fun align(forecasts: List<ForecastCardData>, instants: List<Instant> = allInstants): List<ForecastCardData> {
                val byInstant = forecasts.associateBy { it.slotKey }
                return instants.map { instant ->
                    val label = formatHour(instant, timezone)
                    byInstant[instant.toString()] ?: ForecastCardData(label, null, null, null, null, null, null, null, instant.toString())
                }
            }

            mainHandler.post {
                if (isFinishing || isDestroyed) return@post
                providerHourScrolls.clear()
                val arome = align(aromeForecasts)
                val icon = align(iconForecasts)
                val info = align(infoclimatForecasts)
                val met = align(metNorwayForecasts)
                val detailInstants = allInstants.filter { it.isBefore(periodEnd) }
                val aromeDetail = align(aromeForecasts, detailInstants)
                val iconDetail = align(iconForecasts, detailInstants)
                val infoDetail = align(infoclimatForecasts, detailInstants)
                val metDetail = align(metNorwayForecasts, detailInstants)
                renderComparison(periodStart, listOf("Météo-France" to arome, "DWD / ICON EU" to icon, "Infoclimat" to info, "MET Norway" to met))
                renderProviderGrid(listOf(
                    ProviderSection("Météo-France", "", aromeDetail, aromeStatus),
                    ProviderSection("Météo Allemagne", "", iconDetail, iconStatus),
                    ProviderSection("Infoclimat", "", infoDetail, infoclimatStatus),
                    ProviderSection("MET Norway", "", metDetail, metNorwayStatus)
                ))
                weatherStatus.text = if (allInstants.isEmpty()) "Aucune échéance horaire reçue" else ""
                weatherStatus.visibility = if (allInstants.isEmpty()) View.VISIBLE else View.GONE
                refreshInProgress = false
                refreshButton.isEnabled = true
                refreshButton.text = "Actualiser"
            }
        }
    }

    private fun renderProviderGrid(items: List<ProviderSection>) {
        providersContainer.removeAllViews()
        providersContainer.addView(sectionTitle("Détail horaire"))
        items.forEach { item ->
            providersContainer.addView(providerCard(item), LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(10)
            })
        }
    }

    private fun providerCard(item: ProviderSection): LinearLayout {
        val section = card().apply { setPadding(dp(8), dp(10), dp(8), dp(10)) }
        section.addView(title(item.name, 13f))
        if (item.status.isNotBlank()) section.addView(label(item.status, 10f, muted))
        if (item.forecasts.isEmpty()) {
            section.addView(label("Aucune donnée horaire.", 11f, muted))
        } else {
            val horizontal = HorizontalScrollView(this).apply {
                isHorizontalScrollBarEnabled = false
                clipToPadding = false
                setOnScrollChangeListener { view: View, scrollX: Int, _: Int, _: Int, _: Int ->
                    providerHourScrolls.forEach { other -> if (other !== view && other.scrollX != scrollX) other.scrollTo(scrollX, 0) }
                }
            }
            providerHourScrolls.add(horizontal)
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            item.forecasts.forEach { forecast -> row.addView(hourCard(forecast, compact = true), LinearLayout.LayoutParams(dp(116), -2).apply { rightMargin = dp(5) }) }
            horizontal.addView(row)
            section.addView(horizontal)
        }
        return section
    }
    private fun hourCard(data: ForecastCardData, compact: Boolean = false): LinearLayout {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(if (compact) 7 else 10), dp(if (compact) 8 else 12), dp(if (compact) 7 else 10), dp(if (compact) 8 else 12))
            background = rounded(Color.rgb(245, 248, 253), 12)
        }
        val timeAndTemperature = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        timeAndTemperature.addView(label(data.time, 12f, blue, true), LinearLayout.LayoutParams(0, -2, 1f))
        timeAndTemperature.addView(title(data.temperature?.let { String.format(Locale.FRANCE, "%.1f°", it) } ?: "—", if (compact) 19f else 22f).apply { gravity = Gravity.END })
        item.addView(timeAndTemperature, LinearLayout.LayoutParams(-1, -2))
        if (!compact) item.addView(label("Ressenti : ${data.feelsLike?.let { String.format(Locale.FRANCE, "%.1f°", it) } ?: "—"}", 10f, muted))
        item.addView(label("Humidité : ${data.humidityPercent?.let { "$it %" } ?: "—"}", 9f, ink))
        item.addView(label("Vent : ${data.windKmh?.let { String.format(Locale.FRANCE, "%.1f km/h", it) } ?: "—"}", 9f, ink))
        if (!compact) item.addView(label("Rafales : ${data.gustKmh?.let { String.format(Locale.FRANCE, "%.1f km/h", it) } ?: "—"}", 10f, ink))
        item.addView(label("Pluie : ${data.precipitationMm?.let { String.format(Locale.FRANCE, "%.1f mm", it) } ?: data.precipitationProbability?.let { "$it %" } ?: "—"}", 9f, ink))
        data.description?.let { item.addView(label(it, 10f, muted)) }
        return item
    }

    private fun metNorwayDescription(code: String?): String? {
        val key = code?.substringBefore('_') ?: return null
        return when (key) {
            "clearsky" -> "Ciel dégagé"; "fair" -> "Beau temps"; "partlycloudy" -> "Partiellement nuageux"
            "cloudy" -> "Nuageux"; "fog" -> "Brouillard"
            "lightrain", "rain", "heavyrain", "rainshowers", "heavyrainshowers" -> "Pluie"
            "lightsnow", "snow", "heavysnow", "snowshowers" -> "Neige"
            "sleet", "lightsleet", "heavysleet" -> "Pluie et neige mêlées"
            "thunderstorm", "rainandthunder" -> "Orage"
            else -> code.replace('_', ' ')
        }
    }

    private fun renderComparison(start: Instant, sources: List<Pair<String, List<ForecastCardData>>>) {
        comparisonContainer.removeAllViews()
        if (sources.all { it.second.none { f -> f.temperature != null || f.precipitationMm != null } }) return
        val table = card()
        fun tableRow(values: List<String>, header: Boolean = false, shaded: Boolean = false) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                if (header) setBackgroundColor(Color.rgb(235, 241, 249))
                else if (shaded) setBackgroundColor(Color.rgb(248, 250, 253))
                setPadding(dp(5), dp(10), dp(5), dp(10))
            }
            val weights = listOf(1.45f, 1.25f, 0.85f, 0.95f)
            values.forEachIndexed { index, value ->
                val cell = label(value, if (header) 10f else 11f, if (header) muted else ink, header || index == 0)
                cell.gravity = if (index == 0) Gravity.CENTER_VERTICAL else Gravity.CENTER
                cell.maxLines = 2
                row.addView(cell, LinearLayout.LayoutParams(0, -2, weights[index]))
            }
            table.addView(row, LinearLayout.LayoutParams(-1, -2))
        }
        tableRow(listOf("Modèle", "Temp. min/max", "Pluie", "Vent max"), header = true)
        sources.forEachIndexed { index, (name, values) ->
            val t = values.mapNotNull { it.temperature?.takeIf { temp -> temp.isFinite() } }
            val horizonEnd = start.plusSeconds(24 * 3600L)
            val p = values.filter { forecast ->
                val intervalEnd = try { Instant.parse(forecast.precipitationEndAt ?: forecast.slotKey) } catch (_: Exception) { null }
                intervalEnd != null && intervalEnd.isAfter(start) && !intervalEnd.isAfter(horizonEnd)
            }.mapNotNull { it.precipitationMm?.takeIf { amount -> amount.isFinite() && amount >= 0.0 } }
            val w = values.mapNotNull { it.windKmh?.takeIf { speed -> speed.isFinite() && speed >= 0.0 } }
            val temp = if (t.isEmpty()) "—" else String.format(Locale.FRANCE, "%.1f / %.1f°", t.minOrNull(), t.maxOrNull())
            val rain = if (p.isEmpty()) "—" else String.format(Locale.FRANCE, "%.1f mm", p.sum())
            val wind = w.maxOrNull()?.let { String.format(Locale.FRANCE, "%.0f km/h", it) } ?: "—"
            val shortName = when (name) {
                "Météo-France" -> "Météo-France"
                "DWD / ICON EU" -> "Météo Allemagne"
                else -> name
            }
            tableRow(listOf(shortName, temp, rain, wind), shaded = index % 2 == 1)
        }
        comparisonContainer.addView(table, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        comparisonContainer.addView(sectionTitle("Évolution des températures"))
        val chart = card()
        chart.addView(TemperatureChartView(sources))
        val colors = listOf(Color.rgb(38,112,220), Color.rgb(225,126,40), Color.rgb(35,150,100), Color.rgb(145,90,190))
        val legend = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        for (rowIndex in 0..1) {
            val legendRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (column in 0..1) {
                val index = rowIndex * 2 + column
                val item = sources.getOrNull(index) ?: continue
                val name = when (item.first) { "DWD / ICON EU" -> "Météo Allemagne"; else -> item.first }
                val entry = label("●  $name", 10f, colors[index])
                entry.maxLines = 1
                legendRow.addView(entry, LinearLayout.LayoutParams(0, -2, 1f))
            }
            legend.addView(legendRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(3) })
        }
        chart.addView(legend)
        comparisonContainer.addView(chart, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = dp(10) })
        comparisonContainer.addView(sectionTitle("Pluie annoncée • par tranche de 3 h"))
        val rainCard = card().apply { setPadding(dp(6), dp(10), dp(6), dp(10)) }
        val zone = getSharedPreferences("meteo_preferences", MODE_PRIVATE).getString("timezone", "Europe/Paris") ?: "Europe/Paris"
        for (block in 0 until 8) {
            val from = start.plusSeconds(block * 10800L); val until = from.plusSeconds(10800)
            val blockResults = sources.map { source ->
                val amounts = source.second.filter { f ->
                    val intervalEnd = try { Instant.parse(f.precipitationEndAt ?: f.slotKey) } catch (_: Exception) { null }
                    intervalEnd != null && intervalEnd.isAfter(from) && !intervalEnd.isAfter(until)
                }.mapNotNull { it.precipitationMm?.takeIf { amount -> amount.isFinite() && amount >= 0.0 } }
                val expectedIntervals = if (source.first == "Infoclimat") 1 else 3
                if (amounts.size < expectedIntervals) null else amounts.sum() >= 0.1
            }
            val available = blockResults.count { it != null }
            val count = blockResults.count { it == true }
            val rainLabel = if (available == 4) "$count/4" else "$count/$available dispo."
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            row.addView(label(formatHour(from, zone), 11f, ink, true), LinearLayout.LayoutParams(dp(56),-2))
            val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (i in 0..3) bar.addView(View(this@MainActivity).apply {
                setBackgroundColor(if (i < count) Color.rgb(41,151,213) else Color.rgb(225,231,239))
            }, LinearLayout.LayoutParams(0,dp(13),1f).apply { rightMargin = dp(2) })
            row.addView(bar, LinearLayout.LayoutParams(0,dp(16),1f).apply { leftMargin = dp(4); rightMargin = dp(5) })
            row.addView(label(rainLabel,11f,ink,true),LinearLayout.LayoutParams(dp(68),-2))
            rainCard.addView(row,LinearLayout.LayoutParams(-1,dp(28)))
        }
        rainCard.addView(label("X/4 indique le nombre de modèles qui prévoient au moins 0,1 mm de pluie sur cette période de 3 h.",10f,muted))
        comparisonContainer.addView(rainCard,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = dp(12) })
    }

    private inner class ComparisonLogoView(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            val cardW = w * 0.30f
            val top = h * 0.18f
            val bottom = h * 0.82f
            paint.color = Color.rgb(226, 239, 255)
            canvas.drawRoundRect(w * 0.08f, top, w * 0.08f + cardW, bottom, dp(6).toFloat(), dp(6).toFloat(), paint)
            paint.color = Color.rgb(232, 246, 239)
            canvas.drawRoundRect(w * 0.62f, top, w * 0.62f + cardW, bottom, dp(6).toFloat(), dp(6).toFloat(), paint)
            paint.color = Color.rgb(244, 174, 54)
            canvas.drawCircle(w * 0.23f, h * 0.37f, dp(4).toFloat(), paint)
            paint.color = Color.rgb(72, 143, 204)
            canvas.drawCircle(w * 0.77f, h * 0.38f, dp(4).toFloat(), paint)
            paint.strokeWidth = dp(2).toFloat()
            paint.strokeCap = Paint.Cap.ROUND
            paint.color = blue
            canvas.drawLine(w * 0.23f, h * 0.64f, w * 0.34f, h * 0.64f, paint)
            canvas.drawLine(w * 0.66f, h * 0.64f, w * 0.77f, h * 0.64f, paint)
            paint.color = ink
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = dp(15).toFloat()
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("↔", w * 0.50f, h * 0.65f, paint)
        }
    }

    private inner class TemperatureChartView(private val sources: List<Pair<String,List<ForecastCardData>>>) : View(this@MainActivity) {
        private val colors = listOf(Color.rgb(38,112,220), Color.rgb(225,126,40), Color.rgb(35,150,100), Color.rgb(145,90,190))
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onMeasure(w: Int, h: Int) { setMeasuredDimension(MeasureSpec.getSize(w), dp(190)) }
        override fun onDraw(canvas: Canvas) {
            val all = sources.flatMap { it.second }.mapNotNull { f ->
                val x = try { Instant.parse(f.slotKey).epochSecond.toDouble() } catch (_: Exception) { null }
                if (x != null && f.temperature != null && f.temperature.isFinite()) x to f.temperature.toFloat() else null
            }
            if (all.size < 2) {
                paint.color = muted; paint.textSize = dp(12).toFloat()
                canvas.drawText("Données insuffisantes pour le graphique.", 0f, dp(40).toFloat(), paint)
                return
            }
            val minX = all.minOf { it.first }
            val maxX = all.maxOf { it.first }
            val minY = all.minOf { it.second } - 1f
            val maxY = all.maxOf { it.second } + 1f
            val left = dp(30).toFloat()
            val right = width - dp(96).toFloat()
            val top = dp(10).toFloat()
            val bottom = dp(145).toFloat()
            val plotWidth = (right - left).coerceAtLeast(dp(30).toFloat())
            val plotHeight = bottom - top

            paint.color = Color.LTGRAY; paint.strokeWidth = dp(1).toFloat()
            canvas.drawLine(left, top, left, bottom, paint)
            canvas.drawLine(left, bottom, right, bottom, paint)
            for (tick in 0..4) {
                val y = bottom - plotHeight * tick / 4f
                paint.color = Color.rgb(229,234,241)
                canvas.drawLine(left, y, right, y, paint)
                paint.color = muted; paint.textSize = dp(9).toFloat()
                canvas.drawText(String.format(Locale.FRANCE, "%.0f°", minY + (maxY-minY)*tick/4f), 0f, y + dp(3), paint)
            }

            val zone = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
                .getString("timezone", "Europe/Paris") ?: "Europe/Paris"
            for (tick in 1..3) {
                val instant = minX + tick * 6.0 * 3600.0
                if (instant >= maxX) continue
                val x = left + ((instant - minX) / (maxX - minX).coerceAtLeast(1.0)).toFloat() * plotWidth
                paint.color = Color.rgb(232,237,244); paint.strokeWidth = dp(1).toFloat()
                canvas.drawLine(x, top, x, bottom, paint)
                val tickLabel = formatHour(Instant.ofEpochSecond(instant.toLong()), zone)
                paint.color = muted; paint.textSize = dp(9).toFloat(); paint.textAlign = Paint.Align.CENTER
                canvas.drawText(tickLabel, x, bottom + dp(15), paint)
            }

            sources.forEachIndexed { index, src ->
                val pts = src.second.mapNotNull { f ->
                    val x = try { Instant.parse(f.slotKey).epochSecond.toDouble() } catch (_: Exception) { null }
                    if (x != null && f.temperature != null && f.temperature.isFinite()) x to f.temperature.toFloat() else null
                }.sortedBy { it.first }
                if (pts.isEmpty()) return@forEachIndexed
                val path = Path()
                paint.color = colors[index]; paint.strokeWidth = dp(2).toFloat(); paint.style = Paint.Style.STROKE
                var lastX = left
                var lastY = bottom
                pts.forEachIndexed { i, point ->
                    val x = left + ((point.first-minX)/(maxX-minX).coerceAtLeast(1.0)).toFloat()*plotWidth
                    val y = bottom - ((point.second-minY)/(maxY-minY).coerceAtLeast(1f))*plotHeight
                    if (i == 0) path.moveTo(x,y) else path.lineTo(x,y)
                    lastX = x; lastY = y
                }
                canvas.drawPath(path, paint)
                paint.style = Paint.Style.FILL
                val values = pts.map { it.second }
                val minTemp = values.minOrNull() ?: return@forEachIndexed
                val maxTemp = values.maxOrNull() ?: return@forEachIndexed
                val text = "max ${String.format(Locale.FRANCE, "%.0f", maxTemp)}° · min ${String.format(Locale.FRANCE, "%.0f", minTemp)}°"
                paint.color = colors[index]; paint.textSize = dp(8).toFloat(); paint.textAlign = Paint.Align.LEFT
                val labelY = (lastY + dp((index - 1) * 11)).coerceIn(top + dp(8).toFloat(), bottom - dp(3).toFloat())
                canvas.drawText(text, maxOf(lastX + dp(3), right + dp(3)), labelY, paint)
            }
            paint.color = muted; paint.textSize = dp(9).toFloat(); paint.textAlign = Paint.Align.RIGHT
            val endLabel = formatHour(Instant.ofEpochSecond(maxX.toLong()), zone)
            canvas.drawText(endLabel, right, height - dp(2).toFloat(), paint)
        }
    }

    private fun locateMe() {
        if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION),4102);return
        }
        val manager=getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val provider=listOf(LocationManager.NETWORK_PROVIDER,LocationManager.GPS_PROVIDER).firstOrNull{try{manager.isProviderEnabled(it)}catch(_:Exception){false}}
        if(provider==null){weatherStatus.text="Activez la localisation pour utiliser Ma position.";return}
        weatherStatus.text="Localisation ponctuelle en cours…"
        val listener=object:LocationListener{
            override fun onLocationChanged(location:Location){manager.removeUpdates(this);saveCurrentLocation(location)}
            override fun onProviderEnabled(provider:String) {}
            override fun onProviderDisabled(provider:String) {}
            @Suppress("DEPRECATION")
            override fun onStatusChanged(provider:String?, status:Int, extras:android.os.Bundle?) {}
        }
        try{
            if(Build.VERSION.SDK_INT>=30)manager.getCurrentLocation(provider,null,mainExecutor){loc->if(loc!=null)saveCurrentLocation(loc)else weatherStatus.text="Position indisponible. Réessayez."}
            else manager.requestSingleUpdate(provider,listener,Looper.getMainLooper())
        }catch(_:SecurityException){weatherStatus.text="Autorisation de localisation refusée."}
    }

    private fun saveCurrentLocation(location:Location) {
        weatherStatus.text = "Recherche du nom de la commune…"
        worker.execute {
            val cityName = try {
                @Suppress("DEPRECATION")
                val addresses = Geocoder(this, Locale.FRANCE).getFromLocation(location.latitude, location.longitude, 1)
                val address = addresses?.firstOrNull()
                listOfNotNull(
                    (address?.locality ?: address?.subLocality ?: address?.subAdminArea)?.takeIf { it.isNotBlank() },
                    address?.subAdminArea?.takeIf { it.isNotBlank() && it != address?.locality },
                    address?.adminArea?.takeIf { it.isNotBlank() },
                    address?.countryName?.takeIf { it.isNotBlank() }
                ).distinct().joinToString(", ").ifBlank { "Position actuelle" }
            } catch (_: Exception) { "Position actuelle" }
            mainHandler.post {
                if (isFinishing || isDestroyed) return@post
                getSharedPreferences("meteo_preferences", MODE_PRIVATE).edit()
                    .putString("city", cityName)
                    .putString("latitude", location.latitude.toString())
                    .putString("longitude", location.longitude.toString())
                    .putString("timezone", java.time.ZoneId.systemDefault().id)
                    .putString("country", "France")
                    .apply()
                selectedCity.text = cityName
                cityInput.setText(cityName.substringBefore(","))
                searchVisible = false
                searchPanel.visibility = View.GONE
                refreshWeather(forceRefresh = true)
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode:Int,permissions:Array<out String>,grantResults:IntArray){
        super.onRequestPermissionsResult(requestCode,permissions,grantResults)
        if(requestCode==4102){if(grantResults.any{it==PackageManager.PERMISSION_GRANTED})locateMe()else weatherStatus.text="Autorisation refusée. Choisissez une ville manuellement."}
    }

    private fun formatHour(instant: Instant, timezone: String): String =
        DateTimeFormatter.ofPattern("HH:mm", Locale.FRANCE).withZone(ZoneId.of(timezone)).format(instant)

    private fun formatDateTime(instant: Instant, timezone: String): String =
        DateTimeFormatter.ofPattern("dd/MM HH:mm", Locale.FRANCE).withZone(ZoneId.of(timezone)).format(instant)

    override fun onDestroy() { worker.shutdownNow(); super.onDestroy() }

    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value; textSize = 18f; setTextColor(ink); setTypeface(null, Typeface.BOLD)
        setPadding(0, dp(22), 0, dp(10))
    }
    private fun title(value: String, size: Float) = TextView(this).apply {
        text = value; textSize = size; setTextColor(ink); setTypeface(null, Typeface.BOLD); setPadding(0, dp(3), 0, dp(4))
    }
    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color); if (bold) setTypeface(null, Typeface.BOLD); setPadding(0, dp(2), 0, dp(2))
    }
    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(14), dp(14), dp(14))
        background = rounded(Color.WHITE, 16); elevation = dp(1).toFloat()
    }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private data class ProviderSection(val name: String, val subtitle: String, val forecasts: List<ForecastCardData>, val status: String)

    private data class ForecastCardData(
        val time: String,
        val temperature: Double?,
        val humidityPercent: Int?,
        val windKmh: Double?,
        val precipitationMm: Double?,
        val precipitationProbability: Int?,
        val feelsLike: Double?,
        val description: String?,
        val slotKey: String = time,
        val gustKmh: Double? = null,
        val precipitationEndAt: String? = null
    )
}
