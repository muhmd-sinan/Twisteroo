package com.example.tonguetwister.preferences

import android.content.Context

class NotificationPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("notification_prefs", Context.MODE_PRIVATE)

    fun isEnabled(): Boolean = prefs.getBoolean("notifications_enabled", false)

    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("notifications_enabled", enabled).apply()
    }

    fun getHour(): Int = prefs.getInt("notification_hour", 9)

    fun getMinute(): Int = prefs.getInt("notification_minute", 0)

    fun setTime(hour: Int, minute: Int) {
        prefs.edit()
            .putInt("notification_hour", hour)
            .putInt("notification_minute", minute)
            .apply()
    }
}
