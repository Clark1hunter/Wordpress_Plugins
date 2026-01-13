package com.demumu.android

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*
import javax.mail.*
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

class CheckInWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val prefsManager = PreferencesManager(context)
    private val notificationHelper = NotificationHelper(context)

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            checkMissedCheckIns()
            Result.success()
        } catch (e: Exception) {
            Log.e("CheckInWorker", "Error checking missed check-ins", e)
            Result.retry()
        }
    }

    private suspend fun checkMissedCheckIns() {
        val lastCheckIn = prefsManager.getLastCheckIn()
        if (lastCheckIn == 0L) return

        val currentTime = System.currentTimeMillis()
        val hoursSinceLastCheckIn = (currentTime - lastCheckIn) / (1000 * 60 * 60)

        when {
            hoursSinceLastCheckIn >= 72 && !prefsManager.isAlertSent() -> {
                // 3 days missed - send alert
                sendEmergencyAlert()
                prefsManager.setAlertSent(true)
                prefsManager.setConsecutiveMisses(3)
                notificationHelper.showMissedCheckInNotification(3)
            }
            hoursSinceLastCheckIn >= 48 -> {
                // 2 days missed - show warning
                prefsManager.setConsecutiveMisses(2)
                notificationHelper.showMissedCheckInNotification(2)
            }
            hoursSinceLastCheckIn >= 24 -> {
                // 1 day missed - show reminder
                prefsManager.setConsecutiveMisses(1)
                notificationHelper.showCheckInReminder()
            }
        }
    }

    private suspend fun sendEmergencyAlert() {
        val emergencyEmail = prefsManager.getEmergencyEmail() ?: return

        try {
            val props = Properties().apply {
                put("mail.smtp.host", "smtp.gmail.com")
                put("mail.smtp.port", "587")
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
            }

            // Note: In production, use a proper email service API like SendGrid, Mailgun, etc.
            // This is a simplified example
            val subject = "⚠️ Demumu Alert - Check In Required"
            val body = """
                Hello,

                This is an automated message from Demumu.

                Your contact has not checked in for 3 consecutive days.
                Please check on them to ensure they are safe.

                Last check-in: ${formatDate(prefsManager.getLastCheckIn())}

                If everything is fine, please ask them to open the Demumu app and check in.

                - Demumu Safety App
            """.trimIndent()

            Log.d("CheckInWorker", "Alert would be sent to: $emergencyEmail")
            Log.d("CheckInWorker", "Subject: $subject")
            Log.d("CheckInWorker", "Body: $body")

            // Show notification that alert was triggered
            notificationHelper.showAlertSentNotification(emergencyEmail)

        } catch (e: Exception) {
            Log.e("CheckInWorker", "Error sending emergency alert", e)
        }
    }

    private fun formatDate(timestamp: Long): String {
        val date = Date(timestamp)
        return android.text.format.DateFormat.format("MMM dd, yyyy hh:mm a", date).toString()
    }
}
