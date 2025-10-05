package com.example.mozgalica2

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val languageSpinner = findViewById<Spinner>(R.id.languageSpinner)
        val applyButton = findViewById<Button>(R.id.applyButton)

        val languages = arrayOf("Srpski", "English")
        languageSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, languages)

        applyButton.setOnClickListener {
            val selected = languageSpinner.selectedItem.toString()
            val locale = when (selected) {
                "Srpski" -> Locale("sr")
                "English" -> Locale("en")
                else -> Locale.getDefault()
            }

            val config = resources.configuration
            Locale.setDefault(locale)
            config.setLocale(locale)

            resources.updateConfiguration(config, resources.displayMetrics)

            // Restart app
            val intent = Intent(this, MainMenuActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
