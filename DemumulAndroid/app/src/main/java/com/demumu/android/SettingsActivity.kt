package com.demumu.android

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefsManager: PreferencesManager
    private lateinit var emailInput: EditText
    private lateinit var saveButton: Button
    private lateinit var resetButton: Button
    private lateinit var aboutText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Settings"

        prefsManager = PreferencesManager(this)

        emailInput = findViewById(R.id.settingsEmailInput)
        saveButton = findViewById(R.id.saveButton)
        resetButton = findViewById(R.id.resetButton)
        aboutText = findViewById(R.id.aboutText)

        // Load current email
        prefsManager.getEmergencyEmail()?.let {
            emailInput.setText(it)
        }

        aboutText.text = """
            Demumu - Safety Companion

            Version 1.0.0

            Privacy:
            • All data is encrypted and stored locally
            • No location tracking
            • No account required
            • Open source

            How it works:
            • Check in daily by tapping the button
            • If you miss 2 consecutive days, your emergency contact receives an alert on day 3
            • Your emergency contact will be asked to check on you
        """.trimIndent()

        saveButton.setOnClickListener {
            saveEmail()
        }

        resetButton.setOnClickListener {
            showResetDialog()
        }
    }

    private fun saveEmail() {
        val email = emailInput.text.toString().trim()

        if (email.isEmpty()) {
            emailInput.error = "Please enter an email address"
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.error = "Please enter a valid email address"
            return
        }

        prefsManager.setEmergencyEmail(email)
        Toast.makeText(this, "Emergency contact updated", Toast.LENGTH_SHORT).show()
    }

    private fun showResetDialog() {
        AlertDialog.Builder(this)
            .setTitle("Reset All Data")
            .setMessage("This will delete all your check-in history and settings. Are you sure?")
            .setPositiveButton("Reset") { _, _ ->
                resetAllData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun resetAllData() {
        // Clear all preferences
        val sharedPrefs = getSharedPreferences(DemumulApplication.PREFS_NAME, MODE_PRIVATE)
        sharedPrefs.edit().clear().apply()

        Toast.makeText(this, "All data cleared", Toast.LENGTH_SHORT).show()
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
