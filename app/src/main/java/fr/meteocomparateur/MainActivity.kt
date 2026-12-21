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
        content.addView(label("Météo actuelle", 21f, ink, true).apply { setPadding(0, dp(18), 0, dp(8)) })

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
        menu.menu.add("Paramètres").setOnMenuItemClickListener { showSettings(); true }
        menu.menu.add("Aide").setOnMenuItemClickListener { showHelp(); true }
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

        heading("Aide", true)
        heading("Configuration des fournisseurs", true)

        heading("Météo-France")
        paragraph("Créer un compte sur le portail Météo-France, choisir « PaquetAROME », accepter la licence puis souscrire gratuitement. Dans la configuration de l'API, choisir « API Key » et générer une clé (durée maximale : 3 ans). Copier cette clé dans Paramètres de l'application.")
        paragraph("Conditions : respecter les quotas affichés sur le portail. Mentionner Météo-France comme source et afficher la date de dernière mise à jour des données. Les données sont réutilisables sous la Licence Ouverte Etalab 2.0.")
        link("Portail API : portail-api.meteofrance.fr")

        heading("Infoclimat")
        paragraph("Aucune clé à saisir. L'application utilise directement l'exemple de lien API de prévisions au format JSON fourni par Infoclimat. Elle remplace automatiquement les coordonnées par celles de la ville choisie.")
        paragraph("Conditions : usage raisonnable et non commercial ; moins de 5 000 requêtes par 24 h et moins d'une requête par seconde. L'application limite les appels et conserve les réponses en cache. Mentionner Infoclimat comme source.")
        link("API de prévisions : infoclimat.fr/api-previsions-meteo.html")

        heading("Open-Meteo")
        paragraph("Aucun compte ni aucune clé pour l'offre gratuite non commerciale : l'application envoie automatiquement les coordonnées de la ville.")
        paragraph("Conditions : usage non commercial pour l'offre gratuite, respect des quotas et attribution Open-Meteo avec un lien vers le fournisseur (licence CC BY 4.0).")
        link("Documentation et conditions : open-meteo.com")

        heading("MET Norway")
        paragraph("Aucun compte, aucune clé ni aucun jeton à créer. L'application s'identifie automatiquement dans ses requêtes avec un User-Agent dédié.")
        paragraph("Conditions : respecter les règles de cache et de fréquence. Pour une même localisation hors zone nordique, ne pas répéter une requête identique plus souvent que toutes les trois heures. Afficher l'attribution MET Norway.")
        link("Documentation : api.met.no")

        AlertDialog.Builder(this).setView(ScrollView(this).apply { addView(panel) })
            .setPositiveButton("Fermer", null).show()
    }

    private fun toggleCitySearch() {
        searchVisible = !searchVisible
        searchPanel.visibility = if (searchVisible) View.VISIBLE else View.GONE
        if (searchVisible) cityInput.requestFocus()
    }

    private fun showSettings() {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        panel.addView(TextView(this).apply {
            text = "MÉTÉO-FRANCE"
            textSize = 13f
            setTextColor(blue)
            setTypeface(null, Typeface.BOLD)
        })
        panel.addView(label("Jeton d’accès temporaire", 13f, ink).apply {
            setPadding(0, dp(8), 0, dp(4))
        })
        val tokenInput = EditText(this).apply {
            hint = "Coller la clé API Météo-France"
            textSize = 13f
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            setSingleLine(true)
            setText(SecureSecretStore.read(this@MainActivity, "meteofrance_token").orEmpty())
        }
        panel.addView(tokenInput, LinearLayout.LayoutParams(-1, dp(48)))
        panel.addView(label("La clé est conservée chiffrée sur cet appareil. Elle expirera à la fin de la durée choisie sur le portail.", 11f, muted))
        AlertDialog.Builder(this).setTitle("Paramètres").setView(panel)
            .setPositiveButton("Enregistrer") { _, _ ->
                SecureSecretStore.save(this, "meteofrance_token", tokenInput.text.toString())
                weatherStatus.text = if (tokenInput.text.isNullOrBlank()) "Clé API Météo-France effacée." else "Clé API Météo-France enregistrée sur cet appareil."
            }
            .setNegativeButton("Annuler", null)
            .setNeutralButton("Effacer") { _, _ ->
                SecureSecretStore.save(this, "meteofrance_token", "")
                weatherStatus.text = "Jeton Météo-France effacé."
            }.show()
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
            var infoclimatForecasts = emptyList<ForecastCardData>()
            var openMeteoForecasts = emptyList<ForecastCardData>()
            var metNorwayForecasts = emptyList<ForecastCardData>()
            var infoclimatStatus = "Prévisions Infoclimat • échéances du modèle"
            var openMeteoStatus = "Prévisions horaires disponibles"
            var metNorwayStatus = "Prévisions MET Norway"

            try {
                infoclimatForecasts = InfoclimatClient.fetchCached(this, latitude, longitude, timezone).map {
                    ForecastCardData(formatHour(it.validAt, timezone), it.temperatureC, it.humidityPercent, it.windKmh, it.precipitationMm, null, null, null)
                }
                if (infoclimatForecasts.isEmpty()) infoclimatStatus = "Aucune échéance exploitable."
            } catch (error: Exception) {
                infoclimatStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            try {
                val weather = OpenMeteoClient.fetch(latitude, longitude, timezone)
                openMeteoForecasts = weather.hourly.map {
                    ForecastCardData(it.time, it.temperature, it.humidityPercent, it.windKmh, it.precipitationMm, it.precipitationProbability, it.feelsLike, it.weatherCode?.let { code -> OpenMeteoClient.description(code) })
                }
                if (openMeteoForecasts.isEmpty()) openMeteoStatus = "Aucune échéance horaire disponible."
            } catch (error: Exception) {
                openMeteoStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            try {
                val met = MetNorwayClient.fetchCached(this, latitude, longitude)
                metNorwayForecasts = met.hourly.map {
                    ForecastCardData(formatHour(it.validAt, timezone), it.temperatureC, it.humidityPercent?.toInt(), it.windKmh, it.precipitationMm, null, null, null)
                }
                if (metNorwayForecasts.isEmpty()) metNorwayStatus = "Aucune échéance exploitable."
            } catch (error: Exception) {
                metNorwayStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            val allTimes = (infoclimatForecasts + openMeteoForecasts + metNorwayForecasts)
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
                addProviderSection("MÉTÉO-FRANCE", "API officielle Météo-France", emptyList(), "Connecteur en cours d’intégration.")
                addProviderSection("INFOCLIMAT", "Modèle GFS • source : infoclimat.fr", align(infoclimatForecasts), infoclimatStatus)
                addProviderSection("OPEN-METEO", "Modèle météo Open-Meteo", align(openMeteoForecasts), openMeteoStatus)
                addProviderSection("MET NORWAY", "MET Norway Locationforecast", align(metNorwayForecasts), metNorwayStatus)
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
