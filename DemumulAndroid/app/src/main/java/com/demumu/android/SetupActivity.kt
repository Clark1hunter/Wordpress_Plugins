package com.demumu.android

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SetupActivity : AppCompatActivity() {

    private lateinit var prefsManager: PreferencesManager
    private lateinit var emailInput: EditText
    private lateinit var continueButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setup)

        prefsManager = PreferencesManager(this)

        emailInput = findViewById(R.id.emailInput)
        continueButton = findViewById(R.id.continueButton)

        val titleText = findViewById<TextView>(R.id.setupTitle)
        val descriptionText = findViewById<TextView>(R.id.setupDescription)

        titleText.text = "Welcome to Demumu"
        descriptionText.text = """
            Demumu is a safety companion for people who live alone.

            Check in daily to let your emergency contact know you're okay.
            If you don't check in for 2 consecutive days, we'll send them an alert on day 3.

            Your data is encrypted and stored locally on your device.
        """.trimIndent()

        continueButton.setOnClickListener {
            validateAndContinue()
        }

        // Pre-fill if already set
        prefsManager.getEmergencyEmail()?.let {
            emailInput.setText(it)
        }
    }

    private fun validateAndContinue() {
        val email = emailInput.text.toString().trim()

        if (email.isEmpty()) {
            emailInput.error = "Please enter an email address"
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.error = "Please enter a valid email address"
            return
        }

        // Save the email
        prefsManager.setEmergencyEmail(email)
        prefsManager.setSetupComplete(true)

        Toast.makeText(this, "Setup complete!", Toast.LENGTH_SHORT).show()

        // Go to main activity
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onBackPressed() {
        // Prevent going back during setup
        if (!prefsManager.isSetupComplete()) {
            Toast.makeText(this, "Please complete setup to continue", Toast.LENGTH_SHORT).show()
        } else {
            super.onBackPressed()
        }
    }
}
