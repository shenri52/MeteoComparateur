package fr.meteocomparateur

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ScrollView
import android.widget.TextView
import android.view.inputmethod.InputMethodManager
import android.content.Context
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.Executors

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

        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val menuButton = TextView(this).apply {
            text = "☰"; textSize = 27f; setTextColor(ink); gravity = Gravity.CENTER
            setPadding(dp(4), 0, dp(12), 0)
            setOnClickListener { showMainMenu(this) }
        }
        header.addView(menuButton, LinearLayout.LayoutParams(dp(42), dp(44)))
        val appTitle = title("METEO - COMPARATEUR", 18f).apply {
            setTextColor(blue); maxLines = 1; isSingleLine = true
            ellipsize = android.text.TextUtils.TruncateAt.END; includeFontPadding = false
        }
        header.addView(appTitle, LinearLayout.LayoutParams(0, -2, 1f))
        content.addView(header)
        content.addView(label("Météo sur 24 h", 21f, ink, true).apply { setPadding(0, dp(18), 0, dp(8)) })

        val cityLine = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        selectedCity = label("Aucune ville sélectionnée", 14f, muted).apply { setSingleLine(true) }
        cityLine.addView(selectedCity, LinearLayout.LayoutParams(0, -2, 1f))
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
            setOnClickListener { refreshWeather() }
        }
        content.addView(refreshButton, LinearLayout.LayoutParams(-1, dp(46)).apply {
            topMargin = dp(2); bottomMargin = dp(12)
        })
        weatherStatus = label("Chargement des prévisions…", 13f, muted)
        content.addView(weatherStatus)
        providersContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(providersContainer)
        content.addView(label("Les prévisions de chaque fournisseur sont présentées séparément. Les horaires et unités sont harmonisés lorsque les données le permettent.", 11f, muted).apply {
            setPadding(0, dp(16), 0, 0)
        })
        content.addView(label("Version de test 0.7.0", 11f, muted).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(22), 0, dp(4))
        })

        val savedCity = prefs.getString("city", null)
        selectedCity.text = savedCity?.substringBefore("\n") ?: "Aucune ville sélectionnée"
        if (!savedCity.isNullOrBlank()) {
            cityInput.setText(savedCity.substringBefore(","))
        } else {
            weatherStatus.text = "Choisissez une ville pour afficher les prévisions."
        }
        if (!savedCity.isNullOrBlank()) refreshWeather()
    }

    override fun onResume() {
        super.onResume()
        if (firstResume) firstResume = false else if (::providersContainer.isInitialized) refreshWeather()
    }

    private fun showMainMenu(anchor: View) {
        val menu = PopupMenu(this, anchor)
        menu.menu.add("Changer de ville").setOnMenuItemClickListener { if (!searchVisible) toggleCitySearch(); true }
        menu.menu.add("À propos").setOnMenuItemClickListener { showHelp(); true }
        menu.show()
    }

    private fun showHelp() {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(8))
        }
        fun heading(text: String, main: Boolean = false) {
            panel.addView(TextView(this).apply {
                this.text = text
                textSize = if (main) 17f else 14f
                setTextColor(blue)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(0, if (main) dp(8) else dp(14), 0, dp(5))
            })
        }
        fun paragraph(text: String) {
            panel.addView(TextView(this).apply {
                this.text = text
                textSize = 13f
                setTextColor(ink)
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, dp(5))
            })
        }
        fun link(text: String) {
            panel.addView(TextView(this).apply {
                this.text = text
                textSize = 12f
                setTextColor(blue)
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, dp(3))
            })
        }

        heading("À propos", true)
        heading("MétéoComparateur", true)
        paragraph("MétéoComparateur compare les prévisions de quatre modèles ou sources sur les prochaines 24 heures. Les horaires sont affichés en heure locale.")
        paragraph("Développeur : shenri52")
        link("Dépôt GitHub : github.com/shenri52/MeteoComparateur")

        heading("Météo-France AROME HD")
        paragraph("Prévisions du modèle AROME France HD de Météo-France, récupérées par l'intermédiaire d'Open-Meteo. Aucune clé ni aucun compte à créer. AROME est le modèle français à haute résolution.")
        paragraph("Attribution : données du modèle Météo-France, distribuées par Open-Meteo. Les données Météo-France sont soumises à la Licence Ouverte Etalab 2.0.")
        link("Documentation : open-meteo.com/en/docs/meteofrance-api")

        heading("Infoclimat")
        paragraph("Aucune clé à saisir. L'application utilise directement l'exemple de lien API de prévisions au format JSON fourni par Infoclimat. Elle remplace automatiquement les coordonnées par celles de la ville choisie.")
        paragraph("Conditions : usage raisonnable et non commercial ; moins de 5 000 requêtes par 24 h et moins d'une requête par seconde. L'application limite les appels et conserve les réponses en cache. Mentionner Infoclimat comme source.")
        link("API de prévisions : infoclimat.fr/api-previsions-meteo.html")

        heading("ICON EU")
        paragraph("Prévisions du modèle ICON EU du service météorologique allemand DWD, récupérées par l'intermédiaire d'Open-Meteo. Aucune clé ni aucun compte à créer.")
        paragraph("Cette source apporte un modèle indépendant d'AROME et d'ECMWF. Attribution des données au DWD et du service de distribution à Open-Meteo.")
        link("Documentation : open-meteo.com/en/docs")

        heading("Infoclimat • GFS")
        paragraph("Prévisions du modèle GFS diffusées par Infoclimat. Aucune clé à saisir : l'application adapte automatiquement les coordonnées à la ville choisie.")
        paragraph("Les précipitations Infoclimat sont présentées comme des cumuls sur 3 heures ; elles ne sont donc pas directement équivalentes aux cumuls horaires des autres modèles.")
        paragraph("Conditions : usage raisonnable et non commercial ; moins de 5 000 requêtes par 24 h et moins d'une requête par seconde. L'application limite les appels et conserve les réponses en cache.")
        link("API : infoclimat.fr/api-previsions-meteo.html")

        heading("MET Norway • ECMWF HRES")
        paragraph("Prévisions du service MET Norway. Pour la France, elles reposent notamment sur le modèle global ECMWF HRES. L'application s'identifie automatiquement avec un User-Agent dédié.")
        paragraph("Conditions : respecter les règles de cache et de fréquence et afficher l'attribution MET Norway.")
        link("Documentation : api.met.no")

        heading("Open-Meteo")
        paragraph("Open-Meteo distribue les données AROME et ICON utilisées dans l'application. Aucun compte ni aucune clé pour l'offre gratuite non commerciale.")
        paragraph("Attribution Open-Meteo et respect des conditions d'utilisation : open-meteo.com")

        AlertDialog.Builder(this).setView(ScrollView(this).apply { addView(panel) })
            .setPositiveButton("Fermer", null).show()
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
        refreshWeather()
    }

    private fun refreshWeather() {
        if (refreshInProgress) return
        val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
        val latitude = prefs.getString("latitude", null)?.toDoubleOrNull()
        val longitude = prefs.getString("longitude", null)?.toDoubleOrNull()
        val timezone = prefs.getString("timezone", "Europe/Paris") ?: "Europe/Paris"
        if (latitude == null || longitude == null) {
            weatherStatus.text = "Choisissez d’abord une ville avec « Changer de ville »."
            return
        }
        refreshInProgress = true
        refreshButton.isEnabled = false
        refreshButton.text = "Actualisation…"
        weatherStatus.text = "Mise à jour des prévisions…"
        providersContainer.removeAllViews()
        worker.execute {
            val periodStart = java.time.ZonedDateTime.now(ZoneId.of(timezone)).withMinute(0).withSecond(0).withNano(0).toInstant()
            val periodEnd = periodStart.plusSeconds(24 * 3600)
            var infoclimatForecasts = emptyList<ForecastCardData>()
            var aromeForecasts = emptyList<ForecastCardData>()
            var iconForecasts = emptyList<ForecastCardData>()
            var metNorwayForecasts = emptyList<ForecastCardData>()
            var infoclimatStatus = "Prévisions Infoclimat • échéances du modèle"
            var aromeStatus = "Modèle Météo-France AROME France HD • via Open-Meteo"
            var iconStatus = "Modèle DWD ICON EU • via Open-Meteo"
            var metNorwayStatus = "Prévisions MET Norway"

            try {
                infoclimatForecasts = InfoclimatClient.fetchCached(this, latitude, longitude, timezone)
                    .filter { !it.validAt.isBefore(periodStart) && it.validAt.isBefore(periodEnd) }
                    .map {
                        ForecastCardData(formatHour(it.validAt, timezone), it.temperatureC, it.humidityPercent, it.windKmh, it.precipitationMm, null, null, "Cumul de pluie sur 3 h")
                    }
                if (infoclimatForecasts.isEmpty()) infoclimatStatus = "Aucune échéance exploitable."
            } catch (error: Exception) {
                infoclimatStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            try {
                val weather = OpenMeteoClient.fetch(latitude, longitude, timezone, "meteofrance_arome_france_hd")
                aromeForecasts = weather.hourly.map {
                    ForecastCardData(it.time, it.temperature, it.humidityPercent, it.windKmh, it.precipitationMm, it.precipitationProbability, it.feelsLike, it.weatherCode?.let { code -> OpenMeteoClient.description(code) })
                }
                if (aromeForecasts.isEmpty()) aromeStatus = "Aucune échéance horaire disponible."
            } catch (error: Exception) {
                aromeStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            try {
                val weather = OpenMeteoClient.fetch(latitude, longitude, timezone, "icon_eu")
                iconForecasts = weather.hourly.map {
                    ForecastCardData(it.time, it.temperature, it.humidityPercent, it.windKmh, it.precipitationMm, it.precipitationProbability, it.feelsLike, it.weatherCode?.let { code -> OpenMeteoClient.description(code) })
                }
                if (iconForecasts.isEmpty()) iconStatus = "Aucune échéance horaire disponible."
            } catch (error: Exception) {
                iconStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            try {
                val met = MetNorwayClient.fetchCached(this, latitude, longitude)
                metNorwayForecasts = met.hourly.filter { !it.validAt.isBefore(periodStart) && it.validAt.isBefore(periodEnd) }.map {
                    ForecastCardData(formatHour(it.validAt, timezone), it.temperatureC, it.humidityPercent?.toInt(), it.windKmh, it.precipitationMm, null, null, null)
                }
                if (metNorwayForecasts.isEmpty()) metNorwayStatus = "Aucune échéance exploitable."
            } catch (error: Exception) {
                metNorwayStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            val allTimes = (infoclimatForecasts + aromeForecasts + iconForecasts + metNorwayForecasts)
                .mapNotNull { forecast ->
                    try { java.time.LocalTime.parse(forecast.time) } catch (_: Exception) { null }
                }
                .distinct()
                .sorted()
            fun align(forecasts: List<ForecastCardData>): List<ForecastCardData> {
                val byTime = forecasts.associateBy { it.time }
                return allTimes.map { time ->
                    val label = time.toString().let { if (it.length == 5) it else it.substring(0, 5) }
                    byTime[label] ?: ForecastCardData(label, null, null, null, null, null, null, null)
                }
            }

            mainHandler.post {
                if (isFinishing || isDestroyed) return@post
                addProviderSection("MÉTÉO-FRANCE AROME HD", "Modèle français haute résolution • via Open-Meteo", align(aromeForecasts), aromeStatus)
                addProviderSection("ICON EU", "Modèle allemand DWD • via Open-Meteo", align(iconForecasts), iconStatus)
                addProviderSection("INFOCLIMAT • GFS", "Modèle américain • précipitations en cumul 3 h", align(infoclimatForecasts), infoclimatStatus)
                addProviderSection("MET NORWAY • ECMWF HRES", "Prévisions MET Norway basées sur ECMWF HRES", align(metNorwayForecasts), metNorwayStatus)
                weatherStatus.text = if (allTimes.isEmpty()) {
                    "Aucune échéance horaire reçue • ${selectedCity.text}"
                } else {
                    "Horaires alignés sur les mêmes créneaux locaux • ${selectedCity.text}"
                }
                refreshInProgress = false
                refreshButton.isEnabled = true
                refreshButton.text = "Actualiser"
            }
        }
    }

    private fun addProviderSection(name: String, subtitle: String, forecasts: List<ForecastCardData>, status: String) {
        val section = card()
        section.addView(title(name, 16f))
        section.addView(label(subtitle, 11f, muted))
        section.addView(label(status, 11f, muted).apply { setPadding(0, dp(4), 0, dp(8)) })
        if (forecasts.isEmpty()) {
            section.addView(label("Aucune prévision horaire disponible.", 13f, muted))
        } else {
            val horizontal = HorizontalScrollView(this).apply {
                isHorizontalScrollBarEnabled = false
                clipToPadding = false
            }
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            forecasts.forEach { forecast ->
                row.addView(hourCard(forecast), LinearLayout.LayoutParams(dp(132), -2).apply { rightMargin = dp(8) })
            }
            horizontal.addView(row)
            section.addView(horizontal)
        }
        providersContainer.addView(section, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
    }

    private fun hourCard(data: ForecastCardData): LinearLayout {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(12), dp(10), dp(12))
            background = rounded(Color.rgb(245, 248, 253), 12)
        }
        item.addView(label(data.time, 12f, blue, true))
        item.addView(title(data.temperature?.let { String.format(Locale.FRANCE, "%.1f°", it) } ?: "—", 22f))
        item.addView(label("Ressenti : ${data.feelsLike?.let { String.format(Locale.FRANCE, "%.1f°", it) } ?: "—"}", 10f, muted))
        item.addView(label("Humidité : ${data.humidityPercent?.let { "$it %" } ?: "—"}", 10f, ink))
        item.addView(label("Vent : ${data.windKmh?.let { String.format(Locale.FRANCE, "%.1f km/h", it) } ?: "—"}", 10f, ink))
        item.addView(label("Pluie : ${data.precipitationMm?.let { String.format(Locale.FRANCE, "%.1f mm", it) } ?: data.precipitationProbability?.let { "$it %" } ?: "—"}", 10f, ink))
        data.description?.let { item.addView(label(it, 10f, muted)) }
        return item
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

    private data class ForecastCardData(
        val time: String,
        val temperature: Double?,
        val humidityPercent: Int?,
        val windKmh: Double?,
        val precipitationMm: Double?,
        val precipitationProbability: Int?,
        val feelsLike: Double?,
        val description: String?
    )
}
