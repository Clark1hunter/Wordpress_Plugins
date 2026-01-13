package com.demumu.android

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class PreferencesManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        DemumulApplication.PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    companion object {
        private const val KEY_EMERGENCY_EMAIL = "emergency_email"
        private const val KEY_LAST_CHECK_IN = "last_check_in"
        private const val KEY_SETUP_COMPLETE = "setup_complete"
        private const val KEY_CONSECUTIVE_MISSES = "consecutive_misses"
        private const val KEY_ALERT_SENT = "alert_sent"
    }

    fun setEmergencyEmail(email: String) {
        sharedPreferences.edit().putString(KEY_EMERGENCY_EMAIL, email).apply()
    }

    fun getEmergencyEmail(): String? {
        return sharedPreferences.getString(KEY_EMERGENCY_EMAIL, null)
    }

    fun setLastCheckIn(timestamp: Long) {
        sharedPreferences.edit().putLong(KEY_LAST_CHECK_IN, timestamp).apply()
    }

    fun getLastCheckIn(): Long {
        return sharedPreferences.getLong(KEY_LAST_CHECK_IN, 0)
    }

    fun setSetupComplete(complete: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_SETUP_COMPLETE, complete).apply()
    }

    fun isSetupComplete(): Boolean {
        return sharedPreferences.getBoolean(KEY_SETUP_COMPLETE, false)
    }

    fun setConsecutiveMisses(count: Int) {
        sharedPreferences.edit().putInt(KEY_CONSECUTIVE_MISSES, count).apply()
    }

    fun getConsecutiveMisses(): Int {
        return sharedPreferences.getInt(KEY_CONSECUTIVE_MISSES, 0)
    }

    fun setAlertSent(sent: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_ALERT_SENT, sent).apply()
    }

    fun isAlertSent(): Boolean {
        return sharedPreferences.getBoolean(KEY_ALERT_SENT, false)
    }

    fun resetCheckInData() {
        sharedPreferences.edit()
            .putInt(KEY_CONSECUTIVE_MISSES, 0)
            .putBoolean(KEY_ALERT_SENT, false)
            .apply()
    }
}
