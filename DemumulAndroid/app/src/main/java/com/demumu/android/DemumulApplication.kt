package com.demumu.android

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.work.*
import java.util.concurrent.TimeUnit

class DemumulApplication : Application() {

    companion object {
        const val CHANNEL_ID = "demumu_channel"
        const val PREFS_NAME = "demumu_prefs"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        scheduleCheckInMonitor()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Demumu Notifications"
            val descriptionText = "Daily check-in reminders and alerts"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun scheduleCheckInMonitor() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val checkInWork = PeriodicWorkRequestBuilder<CheckInWorker>(
            24, TimeUnit.HOURS,
            1, TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "check_in_monitor",
            ExistingPeriodicWorkPolicy.KEEP,
            checkInWork
        )
    }
}
