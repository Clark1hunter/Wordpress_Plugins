package com.demumu.android

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var prefsManager: PreferencesManager
    private lateinit var notificationHelper: NotificationHelper
    private lateinit var checkInButton: Button
    private lateinit var statusText: TextView
    private lateinit var lastCheckInText: TextView
    private lateinit var streakText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefsManager = PreferencesManager(this)
        notificationHelper = NotificationHelper(this)

        // Check if setup is complete
        if (!prefsManager.isSetupComplete()) {
            startActivity(Intent(this, SetupActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        checkInButton = findViewById(R.id.checkInButton)
        statusText = findViewById(R.id.statusText)
        lastCheckInText = findViewById(R.id.lastCheckInText)
        streakText = findViewById(R.id.streakText)

        updateUI()
        setupCheckInButton()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun setupCheckInButton() {
        checkInButton.setOnClickListener {
            performCheckIn()
        }
    }

    private fun performCheckIn() {
        val currentTime = System.currentTimeMillis()
        val lastCheckIn = prefsManager.getLastCheckIn()

        // Check if already checked in today
        if (isCheckedInToday(lastCheckIn)) {
            statusText.text = "✓ Already checked in today!"
            animateButton()
            return
        }

        // Perform check-in
        prefsManager.setLastCheckIn(currentTime)
        prefsManager.resetCheckInData()

        // Show success
        statusText.text = "✓ Checked in successfully!"
        notificationHelper.showCheckInSuccess()

        // Animate button
        animateButton()

        // Update UI
        updateUI()
    }

    private fun animateButton() {
        val scaleUp = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        checkInButton.startAnimation(scaleUp)
    }

    private fun updateUI() {
        val lastCheckIn = prefsManager.getLastCheckIn()
        val consecutiveMisses = prefsManager.getConsecutiveMisses()

        if (lastCheckIn == 0L) {
            statusText.text = "Tap the button to check in"
            lastCheckInText.text = "No check-ins yet"
            streakText.text = ""
        } else {
            if (isCheckedInToday(lastCheckIn)) {
                statusText.text = "✓ You're all set for today!"
                checkInButton.alpha = 0.6f
                checkInButton.isEnabled = false
            } else {
                statusText.text = "Time to check in"
                checkInButton.alpha = 1.0f
                checkInButton.isEnabled = true
            }

            val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
            lastCheckInText.text = "Last check-in: ${dateFormat.format(Date(lastCheckIn))}"

            if (consecutiveMisses > 0) {
                streakText.text = "⚠️ Missed $consecutiveMisses day(s)"
                streakText.setTextColor(getColor(android.R.color.holo_red_dark))
            } else {
                val streak = calculateStreak()
                if (streak > 0) {
                    streakText.text = "🔥 $streak day streak!"
                    streakText.setTextColor(getColor(android.R.color.holo_green_dark))
                } else {
                    streakText.text = ""
                }
            }
        }

        // Show emergency contact
        val emergencyEmail = prefsManager.getEmergencyEmail()
        findViewById<TextView>(R.id.emergencyContactText).text =
            "Emergency contact: $emergencyEmail"
    }

    private fun isCheckedInToday(lastCheckIn: Long): Boolean {
        if (lastCheckIn == 0L) return false

        val calendar = Calendar.getInstance()
        calendar.timeInMillis = lastCheckIn
        val lastCheckInDay = calendar.get(Calendar.DAY_OF_YEAR)
        val lastCheckInYear = calendar.get(Calendar.YEAR)

        calendar.timeInMillis = System.currentTimeMillis()
        val todayDay = calendar.get(Calendar.DAY_OF_YEAR)
        val todayYear = calendar.get(Calendar.YEAR)

        return lastCheckInDay == todayDay && lastCheckInYear == todayYear
    }

    private fun calculateStreak(): Int {
        val lastCheckIn = prefsManager.getLastCheckIn()
        if (lastCheckIn == 0L) return 0

        val daysDifference = ((System.currentTimeMillis() - lastCheckIn) / (1000 * 60 * 60 * 24)).toInt()

        return if (daysDifference <= 1) {
            // Simple streak calculation - in production, you'd store this data
            1
        } else {
            0
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
