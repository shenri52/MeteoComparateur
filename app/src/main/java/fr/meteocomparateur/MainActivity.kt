package fr.meteocomparateur

import android.app.Activity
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
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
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
    private lateinit var selectedCity: TextView
    private lateinit var weatherStatus: TextView
    private lateinit var weatherDetails: TextView
    private lateinit var hourlyDetails: TextView
    private lateinit var comparisonDetails: TextView
    private lateinit var refreshButton: Button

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
            setPadding(dp(22), dp(28), dp(22), dp(28))
        }
        scroll.addView(content); root.addView(scroll); setContentView(root)

        content.addView(label("MÉTÉO • COMPARATEUR", 12f, blue, true))
        content.addView(title("MeteoComparateur", 30f))
        content.addView(label("Les prévisions météo réunies au même endroit.", 15f, muted))
        content.addView(sectionTitle("Votre ville"))
        cityInput = EditText(this).apply {
            hint = "Ville ou code postal (ex. : Metz)"
            textSize = 16f; setSingleLine(true); setPadding(dp(16), 0, dp(16), 0)
            background = rounded(Color.WHITE, 14)
        }
        content.addView(cityInput, LinearLayout.LayoutParams(-1, dp(54)))
        content.addView(Button(this).apply {
            text = "Rechercher une ville"; isAllCaps = false; textSize = 15f
            setTextColor(Color.WHITE); background = rounded(blue, 14)
            setOnClickListener { searchCities() }
        }, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(10) })
        searchStatus = label("", 13f, muted).apply { setPadding(0, dp(8), 0, dp(4)) }
        content.addView(searchStatus)
        searchResults = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(searchResults)

        content.addView(sectionTitle("Ville sélectionnée"))
        selectedCity = label("", 14f, ink); content.addView(selectedCity)
        content.addView(label("Recherche de lieux : Open-Meteo Geocoding / GeoNames.", 11f, muted))
        val savedCity = prefs.getString("city", null)
        if (!savedCity.isNullOrBlank()) {
            val latitude = prefs.getString("latitude", null)
            val longitude = prefs.getString("longitude", null)
            val timezone = prefs.getString("timezone", null)
            selectedCity.text = if (latitude != null && longitude != null) {
                "$savedCity\nCoordonnées : $latitude, $longitude\nFuseau horaire : ${timezone ?: "non renseigné"}"
            } else savedCity
            cityInput.setText(savedCity.substringBefore(","))
        } else selectedCity.text = "Aucune ville sélectionnée."

        content.addView(sectionTitle("Météo actuelle"))
        val forecastCard = card()
        weatherStatus = title("Sélectionnez une ville pour charger la météo.", 19f)
        weatherDetails = label("", 14f, ink)
        hourlyDetails = label("", 13f, muted)
        comparisonDetails = label("La comparaison des fournisseurs apparaîtra ici.", 13f, ink)
        refreshButton = Button(this).apply {
            text = "Actualiser la météo"; isAllCaps = false; setTextColor(Color.WHITE)
            background = rounded(blue, 12); setOnClickListener { refreshWeather() }
        }
        forecastCard.addView(weatherStatus); forecastCard.addView(weatherDetails)
        forecastCard.addView(hourlyDetails)
        forecastCard.addView(sectionTitle("Comparaison des fournisseurs"))
        forecastCard.addView(comparisonDetails)
        forecastCard.addView(label("Sources : Open-Meteo et MET Norway.", 11f, muted))
        forecastCard.addView(refreshButton, LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(14) })
        content.addView(forecastCard)

        content.addView(sectionTitle("Comparer"))
        content.addView(actionCard("Comparaison heure par heure", "Mettre les prévisions des fournisseurs côte à côte.") { showComingSoon() })
        content.addView(actionCard("Fournisseurs météo", "Open-Meteo et MET Norway sont connectés. Météo-France et Infoclimat restent à intégrer.") { showComingSoon() })
        content.addView(actionCard("Paramètres", "Configurer vos accès API et les préférences de l’application.") { showComingSoon() })
        content.addView(label("Version de test 0.4.0 • Deux sources météo connectées.", 12f, muted).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(24), 0, dp(8))
        })
        if (!savedCity.isNullOrBlank()) refreshWeather()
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
                    if (matches.isEmpty()) searchStatus.text = "Aucune ville trouvée en France. Essayez un nom plus précis."
                    else {
                        searchStatus.text = "Choisissez la bonne commune parmi les résultats :"
                        matches.forEach { city ->
                            val item = TextView(this).apply {
                                text = city.displayName(); textSize = 15f; setTextColor(ink)
                                setPadding(dp(14), dp(13), dp(14), dp(13))
                                background = rounded(Color.WHITE, 12); isClickable = true
                                setOnClickListener { selectCity(city) }
                            }
                            searchResults.addView(item, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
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
        selectedCity.text = "${city.displayName()}\nCoordonnées : ${city.latitude}, ${city.longitude}\nFuseau horaire : ${city.timezone}"
        cityInput.setText(city.name); searchStatus.text = "Ville enregistrée sur ce téléphone."
        searchResults.removeAllViews(); refreshWeather()
    }

    private fun refreshWeather() {
        val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
        val latitude = prefs.getString("latitude", null)?.toDoubleOrNull()
        val longitude = prefs.getString("longitude", null)?.toDoubleOrNull()
        val timezone = prefs.getString("timezone", "Europe/Paris") ?: "Europe/Paris"
        if (latitude == null || longitude == null) {
            weatherStatus.text = "Choisissez d’abord une ville."
            return
        }
        refreshButton.isEnabled = false
        refreshButton.text = "Chargement…"
        weatherStatus.text = "Récupération des conditions météo…"
        comparisonDetails.text = "Interrogation d’Open-Meteo et de MET Norway…"
        worker.execute {
            try {
                val weather = OpenMeteoClient.fetch(latitude, longitude, timezone)
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    weatherStatus.text = "${weather.temperature.toInt()} °C • ${OpenMeteoClient.description(weather.weatherCode)}"
                    weatherDetails.text = "Ressenti : ${weather.feelsLike.toInt()} °C\nHumidité : ${weather.humidity} %\nVent : ${weather.windSpeed.toInt()} km/h\nPrécipitations : ${weather.precipitation} mm"
                    hourlyDetails.text = if (weather.hourly.isEmpty()) "" else "PROCHAINES HEURES\n" + weather.hourly.joinToString("     ") {
                        "${it.time}  ${it.temperature.toInt()}°" + (it.precipitationProbability?.let { p -> "  $p%" } ?: "")
                    }
                    comparisonDetails.text = "Open-Meteo\nTempérature : ${weather.temperature} °C • Humidité : ${weather.humidity} % • Vent : ${weather.windSpeed} km/h\n\nRécupération de MET Norway…"
                }
                try {
                    val met = MetNorwayClient.fetchCached(this, latitude, longitude)
                    mainHandler.post {
                        if (isFinishing || isDestroyed) return@post
                        val metTemp = met.temperatureC?.let { String.format(java.util.Locale.FRANCE, "%.1f °C", it) } ?: "—"
                        val metHumidity = met.humidityPercent?.let { String.format(java.util.Locale.FRANCE, "%.0f %%", it) } ?: "—"
                        val metWind = met.windKmh?.let { String.format(java.util.Locale.FRANCE, "%.1f km/h", it) } ?: "—"
                        val openTemp = String.format(java.util.Locale.FRANCE, "%.1f °C", weather.temperature)
                        val openHumidity = "${weather.humidity} %"
                        val openWind = String.format(java.util.Locale.FRANCE, "%.1f km/h", weather.windSpeed)
                        val metValidAt = met.validAt?.toString() ?: "horaire non précisé"
                        comparisonDetails.text = "OPEN-METEO\nTempérature : $openTemp • Humidité : $openHumidity • Vent : $openWind\n\nMET NORWAY\nTempérature : $metTemp • Humidité : $metHumidity • Vent : $metWind\n\nÉchéance MET Norway : $metValidAt\nLes valeurs sont les dernières conditions disponibles ; leurs heures de référence peuvent différer."
                    }
                } catch (metError: Exception) {
                    mainHandler.post {
                        if (isFinishing || isDestroyed) return@post
                        comparisonDetails.text = "OPEN-METEO\nTempérature : ${weather.temperature} °C • Humidité : ${weather.humidity} % • Vent : ${weather.windSpeed} km/h\n\nMET NORWAY indisponible : ${metError.message ?: "erreur réseau"}"
                    }
                }
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    refreshButton.isEnabled = true
                    refreshButton.text = "Actualiser la météo"
                }
            } catch (error: Exception) {
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    weatherStatus.text = "Météo indisponible"
                    weatherDetails.text = error.message ?: "Vérifiez votre connexion Internet."
                    comparisonDetails.text = "Impossible de récupérer Open-Meteo."
                    refreshButton.isEnabled = true
                    refreshButton.text = "Réessayer"
                }
            }
        }
    }

    override fun onDestroy() { worker.shutdownNow(); super.onDestroy() }
    private fun showComingSoon() { Toast.makeText(this, "Cette fonction sera disponible dans une prochaine étape.", Toast.LENGTH_SHORT).show() }
    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value; textSize = 19f; setTextColor(ink); setTypeface(null, Typeface.BOLD); setPadding(0, dp(26), 0, dp(12))
    }
    private fun title(value: String, size: Float) = TextView(this).apply {
        text = value; textSize = size; setTextColor(ink); setTypeface(null, Typeface.BOLD); setPadding(0, dp(5), 0, dp(5))
    }
    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color); if (bold) setTypeface(null, Typeface.BOLD); setPadding(0, dp(3), 0, dp(3))
    }
    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(17), dp(18), dp(17))
        background = rounded(Color.WHITE, 18); elevation = dp(2).toFloat()
    }
    private fun actionCard(heading: String, description: String, action: () -> Unit): View {
        val item = card(); item.addView(title(heading, 17f)); item.addView(label(description, 13f, muted))
        item.setOnClickListener { action() }; item.isClickable = true; item.background = rounded(Color.WHITE, 18)
        item.layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }; return item
    }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
