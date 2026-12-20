package fr.meteocomparateur

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val padding = (24 * resources.displayMetrics.density).toInt()
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(padding, padding, padding, padding)
        }

        content.addView(TextView(this).apply {
            text = "MeteoComparateur"
            textSize = 28f
            gravity = Gravity.CENTER
        })

        content.addView(TextView(this).apply {
            text = "Première version de test\n\nLa base Android est installée.\nLes fournisseurs météo et la comparaison arriveront dans les prochaines étapes."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, padding, 0, 0)
        })

        setContentView(content)
    }
}
