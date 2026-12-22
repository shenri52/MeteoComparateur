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
    private lateinit var reliabilityContainer: LinearLayout
    private lateinit var comparisonContainer: LinearLayout
    private val providerHourScrolls = mutableListOf<HorizontalScrollView>()
    private lateinit var refreshButton: Button
    private var refreshInProgress = false
    private var firstResume = true
    private var searchVisible = false
    private var updateReceiverRegistered = false
    private val updateReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context, intent: android.content.Intent) {
            val id = intent.getLongExtra(android.app.DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
            val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
            if (id < 0 || id != prefs.getLong("update_download_id", -2L)) return
            val manager = getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
            val uri = manager.getUriForDownloadedFile(id)
            val apkFile = getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS)
                ?.let { java.io.File(it, "MeteoComparateur-update.apk") }
            if (uri == null || apkFile == null || !apkFile.isFile) {
                android.widget.Toast.makeText(this@MainActivity, "Téléchargement de la mise à jour impossible.", android.widget.Toast.LENGTH_LONG).show()
                return
            }
            if (!verifyDownloadedUpdate(apkFile, prefs.getString("update_expected_sha256", null))) {
                manager.remove(id)
                runCatching { apkFile.delete() }
                prefs.edit().remove("update_download_id").remove("pending_update_uri").remove("update_expected_sha256").apply()
                android.widget.Toast.makeText(this@MainActivity, "Mise à jour refusée : signature Android non reconnue.", android.widget.Toast.LENGTH_LONG).show()
                return
            }
            prefs.edit().putString("pending_update_uri", uri.toString()).putBoolean("update_permission_prompted", false).apply()
            installPendingUpdateIfAllowed()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = page
        window.navigationBarColor = page
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
        cleanupInstalledUpdateDownload()
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(page) }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(28))
        }
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
        val updateFilter = android.content.IntentFilter(android.app.DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(updateReceiver, updateFilter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(updateReceiver, updateFilter)
        }
        updateReceiverRegistered = true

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
            text = "🔍"; textSize = 19f; gravity = Gravity.CENTER
            contentDescription = "Rechercher une ville"
            setOnClickListener { if (!searchVisible) toggleCitySearch() }
        }, LinearLayout.LayoutParams(dp(36), dp(40)))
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
        reliabilityContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        content.addView(reliabilityContainer)
        val displayedVersion = runCatching {
            packageManager.getPackageInfo(packageName, 0).versionName
        }.getOrNull()?.let { "Version $it" } ?: "Version inconnue"
        content.addView(label(displayedVersion, 11f, muted).apply {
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
        installPendingUpdateIfAllowed()
        maybeCheckForUpdates()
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
            forecast.precipitationMm?.let {
                forecast.precipitationStartAt?.let { stamp -> runCatching { Instant.parse(stamp) }.getOrNull() }
                    ?: validAt.plusSeconds(precipitationStartOffsetSeconds)
            },
            forecast.precipitationMm?.let {
                forecast.precipitationEndAt?.let { stamp -> runCatching { Instant.parse(stamp) }.getOrNull() }
                    ?: validAt.plusSeconds(precipitationEndOffsetSeconds)
            }
        )
    }
    private fun showMainMenu(anchor: View) {
        val menu = PopupMenu(this, anchor)
        menu.menu.add("À propos").setOnMenuItemClickListener { showHelp(); true }
        menu.show()
    }

    private fun showSummary() {
        comparisonContainer.visibility = View.VISIBLE
        providersContainer.visibility = View.GONE
        reliabilityContainer.visibility = View.GONE
    }

    private fun showHourlyDetail() {
        comparisonContainer.visibility = View.GONE
        providersContainer.visibility = View.VISIBLE
        reliabilityContainer.visibility = View.GONE
    }

    private fun showReliability() {
        comparisonContainer.visibility = View.GONE
        providersContainer.visibility = View.GONE
        reliabilityContainer.visibility = View.VISIBLE
        reliabilityContainer.removeAllViews()
        reliabilityContainer.addView(sectionTitle("Fiabilité des modèles"))
        val status = label("Récupération des statistiques centralisées…", 13f, muted)
        reliabilityContainer.addView(status)
        worker.execute {
            try {
                val address = "https://raw.githubusercontent.com/shenri52/MeteoComparateur/reliability-data/data/reliability-summary.json"
                val connection = (java.net.URL(address).openConnection() as java.net.HttpURLConnection).apply {
                    connectTimeout = 12000
                    readTimeout = 20000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Cache-Control", "no-cache")
                }
                val summary = try {
                    val code = connection.responseCode
                    val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                    val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                    if (code !in 200..299) throw IllegalStateException("Serveur de statistiques : HTTP $code.")
                    org.json.JSONObject(body)
                } finally { connection.disconnect() }

                val cities = summary.optJSONArray("cities") ?: org.json.JSONArray()
                val defaultStations = mutableMapOf<String, String>()
                for (i in 0 until cities.length()) {
                    val city = cities.optJSONObject(i) ?: continue
                    val selected = city.optJSONObject("selected_station")?.optString("id").orEmpty()
                    if (selected.isNotBlank()) defaultStations[city.optString("city_id")] = selected
                }
                val rows = summary.optJSONArray("general_scores") ?: org.json.JSONArray()
                val grouped = linkedMapOf<String, MutableList<org.json.JSONObject>>()
                for (i in 0 until rows.length()) {
                    val item = rows.optJSONObject(i) ?: continue
                    val cityId = item.optString("city_id")
                    if (defaultStations[cityId] != item.optString("station_id")) continue
                    grouped.getOrPut(item.optString("provider")) { mutableListOf() }.add(item)
                }
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    reliabilityContainer.removeAllViews()
                    reliabilityContainer.addView(sectionTitle("Fiabilité des modèles"))
                    reliabilityContainer.addView(label(
                        "Résultats calculés automatiquement sur une commune proche du centre de chaque département métropolitain et les deux stations Météo-France les plus proches. Collecte toutes les 6 heures ; observations vérifiées après 96 h.",
                        12f, muted
                    ).apply { setPadding(0, 0, 0, dp(12)) })
                    val updated = summary.optString("updated_at", "")
                    reliabilityContainer.addView(label("Dernière collecte : $updated", 11f, muted))
                    val panel = card()
                    if (grouped.isEmpty()) {
                        panel.addView(label(
                            "Les premières statistiques sont en cours de constitution. Il faut au moins 96 h de recul et 24 observations valides par indicateur avant d'afficher un score.",
                            13f, ink
                        ))
                    } else {
                        val heading = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                        heading.addView(label("Modèle", 11f, muted, true), LinearLayout.LayoutParams(0, -2, 1.3f))
                        heading.addView(label("Température", 11f, muted, true), LinearLayout.LayoutParams(0, -2, 1f))
                        heading.addView(label("Vent", 11f, muted, true), LinearLayout.LayoutParams(0, -2, 0.8f))
                        heading.addView(label("Pluie", 11f, muted, true), LinearLayout.LayoutParams(0, -2, 0.8f))
                        panel.addView(heading)
                        grouped.forEach { (provider, values) ->
                            fun average(field: String): Pair<Double, Int> {
                                val scores = values.mapNotNull { it.optDouble(field, Double.NaN).takeIf(Double::isFinite) }
                                return (scores.average() to scores.size)
                            }
                            val temp = average("temperature_mae_equal_city")
                            val wind = average("wind_mae_equal_city")
                            val rain = average("precipitation_mae_equal_city")
                            fun fmt(value: Pair<Double, Int>, unit: String) =
                                if (value.second == 0) "—" else String.format(Locale.FRANCE, "%.2f %s", value.first, unit)
                            val line = LinearLayout(this).apply {
                                orientation = LinearLayout.HORIZONTAL
                                gravity = Gravity.CENTER_VERTICAL
                                setPadding(0, dp(9), 0, dp(9))
                            }
                            line.addView(label(provider, 11f, ink, true), LinearLayout.LayoutParams(0, -2, 1.3f))
                            line.addView(label(fmt(temp, "°C"), 11f, ink), LinearLayout.LayoutParams(0, -2, 1f))
                            line.addView(label(fmt(wind, "km/h"), 11f, ink), LinearLayout.LayoutParams(0, -2, 0.8f))
                            line.addView(label(fmt(rain, "mm"), 11f, ink), LinearLayout.LayoutParams(0, -2, 0.8f))
                            panel.addView(line)
                            panel.addView(View(this).apply { setBackgroundColor(Color.rgb(235, 239, 245)) },
                                LinearLayout.LayoutParams(-1, dp(1)))
                        }
                    }
                    reliabilityContainer.addView(panel, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
                    reliabilityContainer.addView(label(
                        "MAE : erreur absolue moyenne ; plus elle est faible, plus le modèle est précis. Les scores restent indicatifs tant que l'historique est limité.",
                        11f, muted
                    ).apply { setPadding(0, dp(10), 0, dp(8)) })
                }
            } catch (error: Exception) {
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    reliabilityContainer.removeAllViews()
                    reliabilityContainer.addView(sectionTitle("Fiabilité des modèles"))
                    reliabilityContainer.addView(label(
                        error.message ?: "Impossible de récupérer les statistiques centralisées.",
                        13f, muted
                    ))
                }
            }
        }
    }

    private fun maybeCheckForUpdates() {
        val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
        val lastCheck = prefs.getLong("last_successful_update_check", 0L)
        // Une vérification automatique par semaine ; une vérification manuelle reste disponible dans À propos.
        if (System.currentTimeMillis() - lastCheck < 7L * 24L * 60L * 60L * 1000L) return
        checkForUpdates(automatic = true)
    }

    private fun checkForUpdates(automatic: Boolean = false) {
        if (!automatic) android.widget.Toast.makeText(this, "Recherche d'une nouvelle version…", android.widget.Toast.LENGTH_SHORT).show()
        worker.execute {
            try {
                val connection = (java.net.URL("https://api.github.com/repos/shenri52/MeteoComparateur/releases/latest")
                    .openConnection() as java.net.HttpURLConnection).apply {
                    connectTimeout = 12000
                    readTimeout = 20000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "MeteoComparateur-Android")
                }
                val release = try {
                    val code = connection.responseCode
                    if (code !in 200..299) throw IllegalStateException("GitHub : HTTP $code")
                    org.json.JSONObject(connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
                } finally { connection.disconnect() }
                val tag = release.optString("tag_name")
                val assetList = release.optJSONArray("assets") ?: org.json.JSONArray()
                var apkUrl: String? = null
                var apkDigest: String? = null
                for (i in 0 until assetList.length()) {
                    val asset = assetList.optJSONObject(i) ?: continue
                    if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                        val candidate = asset.optString("browser_download_url")
                        val uri = runCatching { android.net.Uri.parse(candidate) }.getOrNull()
                        apkUrl = candidate.takeIf {
                            uri?.scheme == "https" &&
                                uri.host?.equals("github.com", ignoreCase = true) == true &&
                                uri.path?.startsWith("/shenri52/MeteoComparateur/releases/download/") == true
                        }
                        val digest = asset.optString("digest")
                        apkDigest = digest.removePrefix("sha256:").takeIf {
                            digest.startsWith("sha256:") && it.matches(Regex("[0-9a-fA-F]{64}"))
                        }
                        if (apkUrl != null) break
                    }
                }
                if (apkUrl == null) throw IllegalStateException("Aucun APK n'est attaché à la dernière Release GitHub.")
                if (apkDigest == null) throw IllegalStateException("GitHub ne fournit pas d'empreinte SHA-256 exploitable pour cet APK.")
                // N'enregistrer la date qu'après une réponse GitHub exploitable : une panne réseau
                // ne doit pas repousser la prochaine tentative automatique d'une semaine.
                if (automatic) {
                    getSharedPreferences("meteo_preferences", MODE_PRIVATE).edit()
                        .putLong("last_successful_update_check", System.currentTimeMillis()).apply()
                }
                val current = packageManager.getPackageInfo(packageName, 0).versionName ?: "0.0.0"
                fun parts(value: String) = Regex("[0-9]+").findAll(value).map { it.value.toInt() }.toList()
                val currentParts = parts(current)
                val latestParts = parts(tag)
                val newer = (0 until maxOf(currentParts.size, latestParts.size)).firstNotNullOfOrNull { index ->
                    val a = currentParts.getOrElse(index) { 0 }
                    val b = latestParts.getOrElse(index) { 0 }
                    if (a == b) null else b > a
                } ?: false
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    if (!newer) {
                        if (!automatic) android.widget.Toast.makeText(this, "L'application est déjà à jour ($current).", android.widget.Toast.LENGTH_LONG).show()
                    } else {
                        AlertDialog.Builder(this)
                            .setTitle("Mise à jour disponible")
                            .setMessage("Version installée : $current\nNouvelle version : $tag\n\nTélécharger l'APK et lancer son installation ?")
                            .setNegativeButton("Plus tard", null)
                            .setPositiveButton("Télécharger") { _, _ -> downloadUpdate(apkUrl!!, apkDigest!!) }
                            .show()
                    }
                }
            } catch (error: Exception) {
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    if (automatic) {
                        android.widget.Toast.makeText(this, "Vérification des mises à jour impossible.", android.widget.Toast.LENGTH_SHORT).show()
                    } else {
                        AlertDialog.Builder(this).setTitle("Mise à jour indisponible")
                            .setMessage(error.message ?: "Impossible de vérifier les mises à jour.")
                            .setPositiveButton("Fermer", null).show()
                    }
                }
            }
        }
    }

    private fun downloadUpdate(url: String, expectedSha256: String) {
        try {
            val request = android.app.DownloadManager.Request(android.net.Uri.parse(url))
                .setTitle("Météo Comparateur")
                .setDescription("Téléchargement de la mise à jour")
                .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalFilesDir(this, android.os.Environment.DIRECTORY_DOWNLOADS, "MeteoComparateur-update.apk")
            val manager = getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
            val id = manager.enqueue(request)
            getSharedPreferences("meteo_preferences", MODE_PRIVATE).edit()
                .putLong("update_download_id", id)
                .putString("update_expected_sha256", expectedSha256).apply()
            android.widget.Toast.makeText(this, "Téléchargement lancé. Une notification indiquera la fin.", android.widget.Toast.LENGTH_LONG).show()
        } catch (error: Exception) {
            AlertDialog.Builder(this).setTitle("Téléchargement impossible")
                .setMessage(error.message ?: "Erreur lors du téléchargement.")
                .setPositiveButton("Fermer", null).show()
        }
    }

    private fun verifyDownloadedUpdate(apkFile: java.io.File, expectedSha256: String?): Boolean {
        if (expectedSha256 == null || !expectedSha256.matches(Regex("[0-9a-fA-F]{64}"))) return false
        val fileDigest = runCatching {
            val digest = java.security.MessageDigest.getInstance("SHA-256")
            apkFile.inputStream().use { input ->
                val buffer = ByteArray(8192)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        }.getOrNull() ?: return false
        if (!fileDigest.equals(expectedSha256, ignoreCase = true)) return false

        val archive = runCatching {
            packageManager.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNATURES)
        }.getOrNull() ?: return false
        if (archive.packageName != packageName) return false
        @Suppress("DEPRECATION")
        val signatures = archive.signatures ?: return false
        val expectedCertificate = "6a115c2303c8b9996babf3025e1075cb24c9d294fe67fd2f34945e8f91072d38"
        return signatures.any { signature ->
            val digest = java.security.MessageDigest.getInstance("SHA-256").digest(signature.toByteArray())
            digest.joinToString("") { "%02x".format(it) } == expectedCertificate
        }
    }

    private fun cleanupInstalledUpdateDownload() {
        val directory = getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS) ?: return
        val installed = runCatching { packageManager.getPackageInfo(packageName, 0) }.getOrNull() ?: return
        val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
        val manager = getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
        var removedAny = false
        var hasNewerPendingApk = false

        // Ne supprimer que les APK de cette application déjà installés ou plus anciens.
        // Un APK plus récent reste disponible si l’installation a été annulée ou reportée.
        directory.listFiles()
            ?.filter { it.isFile && it.name.startsWith("MeteoComparateur") && it.extension.equals("apk", true) }
            ?.forEach { apkFile ->
                val downloaded = runCatching { packageManager.getPackageArchiveInfo(apkFile.absolutePath, 0) }.getOrNull()
                    ?: return@forEach
                if (downloaded.packageName != packageName) return@forEach
                if (downloaded.versionCode > installed.versionCode) {
                    hasNewerPendingApk = true
                } else if (runCatching { apkFile.delete() }.getOrDefault(false)) {
                    removedAny = true
                }
            }

        // Garder le fichier et les préférences si l'installation d'une version plus récente
        // a été annulée ou reportée ; l'utilisateur pourra reprendre ce téléchargement.
        if (hasNewerPendingApk) return

        // Purger les anciennes entrées terminées ; ne jamais toucher un téléchargement en cours.
        if (removedAny || !java.io.File(directory, "MeteoComparateur-update.apk").exists()) {
            val cursor = runCatching { manager.query(android.app.DownloadManager.Query()) }.getOrNull()
            cursor?.use { rows ->
                val idColumn = rows.getColumnIndex(android.app.DownloadManager.COLUMN_ID)
                val titleColumn = rows.getColumnIndex(android.app.DownloadManager.COLUMN_TITLE)
                val statusColumn = rows.getColumnIndex(android.app.DownloadManager.COLUMN_STATUS)
                while (rows.moveToNext()) {
                    if (idColumn < 0 || titleColumn < 0 || statusColumn < 0) continue
                    if (rows.getString(titleColumn).orEmpty() == "Météo Comparateur" &&
                        rows.getInt(statusColumn) == android.app.DownloadManager.STATUS_SUCCESSFUL) {
                        runCatching { manager.remove(rows.getLong(idColumn)) }
                    }
                }
            }
        }

        prefs.edit().remove("update_download_id").remove("pending_update_uri")
            .remove("update_permission_prompted").remove("update_expected_sha256").apply()
    }
    private fun installPendingUpdateIfAllowed() {
        val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
        val pending = prefs.getString("pending_update_uri", null) ?: return
        if (Build.VERSION.SDK_INT >= 26 && !packageManager.canRequestPackageInstalls()) {
            if (!prefs.getBoolean("update_permission_prompted", false)) {
                prefs.edit().putBoolean("update_permission_prompted", true).apply()
                AlertDialog.Builder(this)
                    .setTitle("Autoriser l'installation")
                    .setMessage("Android demande d'autoriser cette application à installer les mises à jour téléchargées depuis GitHub. Activez cette autorisation sur l'écran suivant, puis revenez dans l'application.")
                    .setPositiveButton("Ouvrir les paramètres") { _, _ ->
                        startActivity(android.content.Intent(
                            android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            android.net.Uri.parse("package:$packageName")
                        ))
                    }
                    .setNegativeButton("Plus tard", null).show()
            }
            return
        }
        try {
            val uri = android.net.Uri.parse(pending)
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            prefs.edit().remove("pending_update_uri").apply()
            startActivity(intent)
        } catch (error: Exception) {
            AlertDialog.Builder(this).setTitle("Installation impossible")
                .setMessage(error.message ?: "Android n'a pas pu ouvrir le programme d'installation.")
                .setPositiveButton("Fermer", null).show()
        }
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
        panel.addView(Button(this).apply {
            text = "Vérifier les mises à jour"; isAllCaps = false; textSize = 13f
            setTextColor(blue); background = rounded(Color.WHITE, 12)
            setOnClickListener { checkForUpdates() }
        }, LinearLayout.LayoutParams(-1, dp(44)).apply { topMargin = dp(10) })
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
        val sourceTitle = TextView(this).apply {
            text = "Météo-France"; textSize = 14f; setTextColor(blue)
            setTypeface(null, Typeface.BOLD); setPadding(0, dp(10), 0, dp(4))
        }
        val sourceDescription = TextView(this).apply {
            text = sourceRows.first().first().second
            textSize = 12f; setTextColor(ink); setPadding(0, 0, 0, dp(8))
        }
        sourceRows.forEach { row ->
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            row.forEach { (name, description) ->
                line.addView(Button(this).apply {
                    text = name; isAllCaps = false; textSize = 12f
                    setTextColor(blue); background = rounded(Color.WHITE, 12)
                    setOnClickListener {
                        sourceTitle.text = name
                        sourceDescription.text = description
                    }
                }, LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                    if (name == "Météo-France" || name == "Infoclimat") rightMargin = dp(6)
                    else leftMargin = dp(6)
                })
            }
            panel.addView(line, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        }
        panel.addView(sourceTitle)
        panel.addView(sourceDescription)
        centered("Open-Meteo distribue les données AROME et ICON utilisées dans l'application.", 11f, muted)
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
        refreshWeather(forceRefresh = true)
    }

    private fun refreshWeather(forceRefresh: Boolean = false) {
        if (refreshInProgress) return
        val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
        val latitude = prefs.getString("latitude", null)?.toDoubleOrNull()
        val longitude = prefs.getString("longitude", null)?.toDoubleOrNull()
        val timezone = prefs.getString("timezone", "Europe/Paris") ?: "Europe/Paris"
        if (latitude == null || longitude == null) {
            weatherStatus.text = "Choisissez d’abord une ville avec la loupe."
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
                    .filter { !it.validAt.isBefore(periodStart) && !it.validAt.isAfter(periodEnd.plusSeconds(3 * 3600L)) }
                    .map {
                        ForecastCardData(formatHour(it.validAt, timezone), it.temperatureC, it.humidityPercent, it.windKmh, it.precipitationMm, null, null, "Cumul de pluie sur 3 h", it.validAt.toString(), null, it.validAt.toString(), it.validAt.minusSeconds(10800).toString())
                    }
                if (infoclimatForecasts.isEmpty()) infoclimatStatus = "Aucune échéance exploitable."
            } catch (error: Exception) {
                infoclimatStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            try {
                val weather = OpenMeteoClient.fetchCached(this, latitude, longitude, timezone, "meteofrance_arome_france_hd", forceRefresh)
                aromeForecasts = weather.hourly.map {
                    ForecastCardData(it.time, it.temperature, it.humidityPercent, it.windKmh, it.precipitationMm, it.precipitationProbability, it.feelsLike, it.weatherCode?.let { code -> OpenMeteoClient.description(code) }, it.validAt.toString(), it.gustKmh, it.validAt.toString(), it.validAt.minusSeconds(3600).toString())
                }
                if (aromeForecasts.isEmpty()) aromeStatus = "Aucune échéance horaire disponible."
            } catch (error: Exception) {
                aromeStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            try {
                val weather = OpenMeteoClient.fetchCached(this, latitude, longitude, timezone, "icon_eu", forceRefresh)
                iconForecasts = weather.hourly.map {
                    ForecastCardData(it.time, it.temperature, it.humidityPercent, it.windKmh, it.precipitationMm, it.precipitationProbability, it.feelsLike, it.weatherCode?.let { code -> OpenMeteoClient.description(code) }, it.validAt.toString(), it.gustKmh, it.validAt.toString(), it.validAt.minusSeconds(3600).toString())
                }
                if (iconForecasts.isEmpty()) iconStatus = "Aucune échéance horaire disponible."
            } catch (error: Exception) {
                iconStatus = "Source indisponible : ${error.message ?: "erreur réseau"}"
            }

            try {
                val met = MetNorwayClient.fetchCached(this, latitude, longitude)
                metNorwayForecasts = met.hourly.filter { !it.validAt.isBefore(periodStart) && it.validAt.isBefore(periodEnd.plusSeconds(3 * 3600L)) }.map {
                    ForecastCardData(formatHour(it.validAt, timezone), it.temperatureC, it.humidityPercent?.roundToInt(), it.windKmh, it.precipitationMm, null, null, metNorwayDescription(it.symbolCode), it.validAt.toString(), it.gustKmh, it.validAt.plusSeconds(3600).toString(), it.validAt.toString())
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
            val horizonEnd = start.plusSeconds(24 * 3600L)
            val withinHorizon = values.filter { forecast ->
                val validAt = try { Instant.parse(forecast.slotKey) } catch (_: Exception) { null }
                validAt != null && !validAt.isBefore(start) && !validAt.isAfter(horizonEnd)
            }
            val t = withinHorizon.mapNotNull { it.temperature?.takeIf { temp -> temp.isFinite() } }
            val p = values.filter { forecast ->
                val intervalEnd = try { Instant.parse(forecast.precipitationEndAt ?: forecast.slotKey) } catch (_: Exception) { null }
                val intervalStart = try { forecast.precipitationStartAt?.let(Instant::parse) } catch (_: Exception) { null }
                intervalStart != null && intervalEnd != null &&
                    !intervalStart.isBefore(start) && !intervalEnd.isAfter(horizonEnd) &&
                    intervalStart.isBefore(intervalEnd)
            }.mapNotNull { it.precipitationMm?.takeIf { amount -> amount.isFinite() && amount >= 0.0 } }
            val w = withinHorizon.mapNotNull { it.windKmh?.takeIf { speed -> speed.isFinite() && speed >= 0.0 } }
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
        val chart = card().apply { setPadding(dp(10), dp(10), dp(10), dp(10)) }
        chart.addView(TemperatureChartView(sources))
        val colors = listOf(Color.rgb(38,112,220), Color.rgb(225,126,40), Color.rgb(35,150,100), Color.rgb(145,90,190))
        val legend = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        for (rowIndex in 0..1) {
            val legendRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            for (column in 0..1) {
                val index = rowIndex * 2 + column
                val item = sources.getOrNull(index) ?: continue
                val name = when (item.first) { "DWD / ICON EU" -> "Météo Allemagne"; else -> item.first }
                val entry = label("●  $name", 10f, colors[index]).apply {
                    maxLines = 1
                    setPadding(0, 0, 0, 0)
                }
                legendRow.addView(entry, LinearLayout.LayoutParams(-2, -2).apply {
                    if (column > 0) marginStart = dp(18)
                })
            }
            legend.addView(legendRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(3) })
        }
        chart.addView(legend)
        comparisonContainer.addView(chart, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin = dp(4) })
        comparisonContainer.addView(sectionTitle("Pluie annoncée"))
        comparisonContainer.addView(label("Tranches communes de 3 h", 12f, muted).apply { setPadding(0, 0, 0, dp(8)) })
        val rainCard = card().apply { setPadding(dp(10), dp(10), dp(10), dp(10)) }
        val zone = getSharedPreferences("meteo_preferences", MODE_PRIVATE).getString("timezone", "Europe/Paris") ?: "Europe/Paris"
        val firstCompleteRainWindow = sources.firstOrNull { it.first == "Infoclimat" }?.second
            ?.mapNotNull { forecast ->
                try { forecast.precipitationStartAt?.let(Instant::parse) } catch (_: Exception) { null }
            }?.filter { !it.isBefore(start) }?.minOrNull() ?: start
        for (block in 0 until 8) {
            val from = firstCompleteRainWindow.plusSeconds(block * 10800L); val until = from.plusSeconds(10800)
            val blockResults = sources.map { source ->
                val requiredIntervals = if (source.first == "Infoclimat") listOf(from to until)
                else (0 until 3).map { hour ->
                    val intervalStart = from.plusSeconds(hour * 3600L)
                    intervalStart to intervalStart.plusSeconds(3600L)
                }
                val amountsByInterval = source.second.mapNotNull { forecast ->
                    val intervalEnd = try { Instant.parse(forecast.precipitationEndAt ?: forecast.slotKey) } catch (_: Exception) { null }
                    val intervalStart = try { forecast.precipitationStartAt?.let(Instant::parse) } catch (_: Exception) { null }
                    val amount = forecast.precipitationMm?.takeIf { it.isFinite() && it >= 0.0 }
                    if (intervalStart != null && intervalEnd != null && amount != null)
                        (intervalStart to intervalEnd) to amount else null
                }.toMap()
                val amounts = requiredIntervals.mapNotNull { amountsByInterval[it] }
                if (amounts.size != requiredIntervals.size) null else amounts.sum() >= 0.1
            }
            val available = blockResults.count { it != null }
            val count = blockResults.count { it == true }
            val rainLabel = if (available == 4) "$count/4" else "$count/$available dispo."
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            row.addView(label(formatHour(from, zone), 10f, ink, true).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(dp(48),-2))
            val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (i in 0..3) bar.addView(View(this@MainActivity).apply {
                setBackgroundColor(if (i < count) Color.rgb(41,151,213) else Color.rgb(225,231,239))
            }, LinearLayout.LayoutParams(0,dp(16),1f).apply { rightMargin = dp(3) })
            row.addView(bar, LinearLayout.LayoutParams(0,dp(18),1f).apply { leftMargin = dp(8) })
            row.addView(label(rainLabel,10f,ink,true).apply { gravity = Gravity.CENTER },LinearLayout.LayoutParams(dp(48),-2).apply { marginStart = dp(8) })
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
        override fun onMeasure(w: Int, h: Int) { setMeasuredDimension(MeasureSpec.getSize(w), dp(228)) }
        override fun onDraw(canvas: Canvas) {
            val series = sources.map { source ->
                source.second.mapNotNull { forecast ->
                    val instant = try { Instant.parse(forecast.slotKey).epochSecond.toDouble() } catch (_: Exception) { null }
                    val temperature = forecast.temperature?.takeIf { it.isFinite() }?.toFloat()
                    if (instant != null && temperature != null) instant to temperature else null
                }.sortedBy { it.first }
            }
            val all = series.flatten()
            if (all.size < 2) {
                paint.color = muted; paint.textSize = dp(12).toFloat()
                canvas.drawText("Données insuffisantes pour le graphique.", dp(4).toFloat(), dp(40).toFloat(), paint)
                return
            }
            val minX = all.minOf { it.first }
            val maxX = minX + 24.0 * 3600.0
            val chartValues = all.filter { it.first <= maxX }
            val minY = chartValues.minOf { it.second } - 1f
            val maxY = chartValues.maxOf { it.second } + 1f
            // Aligner la zone tracée sur la largeur utile des barres de précipitations.
            val left = dp(56).toFloat()
            val right = width - dp(56).toFloat()
            val top = dp(10).toFloat()
            val bottom = height - dp(35).toFloat()
            val plotWidth = (right - left).coerceAtLeast(dp(30).toFloat())
            val plotHeight = (bottom - top).coerceAtLeast(dp(20).toFloat())
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(1).toFloat()
            for (tick in 0..4) {
                val y = bottom - plotHeight * tick / 4f
                paint.color = Color.rgb(229,234,241)
                canvas.drawLine(left, y, right, y, paint)
            }
            // Axe vertical et graduations de température sur la gauche.
            paint.color = Color.rgb(155,166,180)
            paint.strokeWidth = dp(1).toFloat()
            canvas.drawLine(left, top, left, bottom, paint)
            for (tick in 0..4) {
                val y = bottom - plotHeight * tick / 4f
                canvas.drawLine(left - dp(4), y, left, y, paint)
                paint.style = Paint.Style.FILL
                paint.color = muted
                paint.textSize = dp(9).toFloat()
                paint.textAlign = Paint.Align.RIGHT
                val value = minY + (maxY - minY) * tick / 4f
                canvas.drawText(String.format(Locale.FRANCE, "%.0f°", value), left - dp(7), y + dp(3), paint)
                paint.style = Paint.Style.STROKE
                paint.color = Color.rgb(155,166,180)
            }
            val zone = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
                .getString("timezone", "Europe/Paris") ?: "Europe/Paris"
            for (tick in 0..4) {
                val instant = minX + tick * 6.0 * 3600.0
                val x = left + ((instant - minX) / (maxX - minX)).toFloat() * plotWidth
                if (tick > 0) {
                    paint.color = Color.rgb(232,237,244); paint.strokeWidth = dp(1).toFloat()
                    canvas.drawLine(x, top, x, bottom, paint)
                }
                paint.style = Paint.Style.FILL; paint.color = muted; paint.textSize = dp(9).toFloat()
                paint.textAlign = when (tick) { 0 -> Paint.Align.LEFT; 4 -> Paint.Align.RIGHT; else -> Paint.Align.CENTER }
                canvas.drawText(formatHour(Instant.ofEpochSecond(instant.toLong()), zone), x, bottom + dp(32), paint)
            }
            series.forEachIndexed { index, allPoints ->
                val points = allPoints.filter { it.first <= maxX }
                if (points.isEmpty()) return@forEachIndexed
                paint.color = colors[index % colors.size]; paint.strokeWidth = dp(2).toFloat(); paint.style = Paint.Style.STROKE
                val path = Path()
                points.forEachIndexed { pointIndex, point ->
                    val x = left + ((point.first - minX) / (maxX - minX)).toFloat() * plotWidth
                    val y = bottom - ((point.second - minY) / (maxY - minY).coerceAtLeast(1f)) * plotHeight
                    if (pointIndex == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                canvas.drawPath(path, paint)
            }

        }
    }

    private fun locateMe() {
        if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION), 4102)
            return
        }
        val manager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val provider = LocationManager.NETWORK_PROVIDER.takeIf {
            try { manager.isProviderEnabled(it) } catch (_: Exception) { false }
        }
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

    override fun onDestroy() {
        if (updateReceiverRegistered) {
            try { unregisterReceiver(updateReceiver) } catch (_: IllegalArgumentException) {}
            updateReceiverRegistered = false
        }
        worker.shutdownNow()
        super.onDestroy()
    }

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
        val precipitationEndAt: String? = null,
        val precipitationStartAt: String? = null
    )
}
