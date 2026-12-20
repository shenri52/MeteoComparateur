package fr.meteocomparateur

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val ink = Color.rgb(28, 43, 66)
    private val muted = Color.rgb(103, 119, 142)
    private val blue = Color.rgb(38, 112, 220)
    private val page = Color.rgb(244, 247, 252)
    private lateinit var cityInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = page
        window.navigationBarColor = page
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val prefs = getSharedPreferences("meteo_preferences", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(page)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(28))
        }
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)

        content.addView(label("MÉTÉO • COMPARATEUR", 12f, blue, true))
        content.addView(title("MeteoComparateur", 30f))
        content.addView(label("Les prévisions météo réunies au même endroit.", 15f, muted))

        content.addView(sectionTitle("Votre ville"))
        cityInput = EditText(this).apply {
            hint = "Ex. : Metz"
            textSize = 16f
            setSingleLine(true)
            setText(prefs.getString("city", ""))
            setPadding(dp(16), 0, dp(16), 0)
            background = rounded(Color.WHITE, 14)
        }
        content.addView(cityInput, LinearLayout.LayoutParams(-1, dp(54)))

        val saveCity = Button(this).apply {
            text = "Enregistrer la ville"
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.WHITE)
            background = rounded(blue, 14)
            setOnClickListener {
                val city = cityInput.text.toString().trim()
                if (city.isBlank()) {
                    Toast.makeText(this@MainActivity, "Saisissez d'abord une ville.", Toast.LENGTH_SHORT).show()
                } else {
                    prefs.edit().putString("city", city).apply()
                    Toast.makeText(this@MainActivity, "Ville enregistrée : $city", Toast.LENGTH_SHORT).show()
                }
            }
        }
        content.addView(saveCity, LinearLayout.LayoutParams(-1, dp(50)).apply {
            topMargin = dp(10)
        })

        content.addView(sectionTitle("Votre météo"))
        val forecastCard = card()
        forecastCard.addView(label("PRÉVISIONS", 11f, blue, true))
        forecastCard.addView(title("Vos prévisions apparaîtront ici", 19f))
        forecastCard.addView(label("Les fournisseurs météo sont en cours d’intégration. Aucune donnée fictive n’est affichée.", 14f, muted))
        val refresh = Button(this).apply {
            text = "Actualiser"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = rounded(blue, 12)
            setOnClickListener {
                Toast.makeText(this@MainActivity, "Les sources météo ne sont pas encore connectées.", Toast.LENGTH_LONG).show()
            }
        }
        forecastCard.addView(refresh, LinearLayout.LayoutParams(-1, dp(46)).apply {
            topMargin = dp(14)
        })
        content.addView(forecastCard)

        content.addView(sectionTitle("Comparer"))
        content.addView(actionCard("Comparaison heure par heure", "Mettre les prévisions des fournisseurs côte à côte.") {
            showComingSoon()
        })
        content.addView(actionCard("Fournisseurs météo", "Météo-France, Infoclimat, MET Norway et Open-Meteo.") {
            showComingSoon()
        })
        content.addView(actionCard("Paramètres", "Configurer vos accès API et les préférences de l’application.") {
            showComingSoon()
        })

        content.addView(label("Version de test 0.1.0 • Les fonctions météo arrivent progressivement.", 12f, muted).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(24), 0, dp(8))
        })
    }

    private fun showComingSoon() {
        Toast.makeText(this, "Cette fonction sera disponible dans une prochaine étape.", Toast.LENGTH_SHORT).show()
    }

    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value
        textSize = 19f
        setTextColor(ink)
        setTypeface(null, Typeface.BOLD)
        setPadding(0, dp(26), 0, dp(12))
    }

    private fun title(value: String, size: Float) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(ink)
        setTypeface(null, Typeface.BOLD)
        setPadding(0, dp(5), 0, dp(5))
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(null, Typeface.BOLD)
        setPadding(0, dp(3), 0, dp(3))
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(17), dp(18), dp(17))
        background = rounded(Color.WHITE, 18)
        elevation = dp(2).toFloat()
    }

    private fun actionCard(heading: String, description: String, action: () -> Unit): View {
        val item = card()
        item.addView(title(heading, 17f))
        item.addView(label(description, 13f, muted))
        item.setOnClickListener { action() }
        item.isClickable = true
        item.background = rounded(Color.WHITE, 18)
        val params = LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(10)
        }
        item.layoutParams = params
        return item
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
