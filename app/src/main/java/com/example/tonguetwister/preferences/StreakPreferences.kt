package com.example.tonguetwister.preferences

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class StreakPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("streak_prefs", Context.MODE_PRIVATE)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun getStreak(): Int = prefs.getInt("streak_count", 0)

    fun updateStreak() {
        val today = dateFormat.format(Calendar.getInstance().time)
        val lastOpenDate = prefs.getString("last_open_date", null)

        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayString = dateFormat.format(yesterday.time)

        val newStreak = when (lastOpenDate) {
            today -> getStreak()
            yesterdayString -> getStreak() + 1
            else -> 1
        }

        prefs.edit()
            .putInt("streak_count", newStreak)
            .putString("last_open_date", today)
            .apply()
    }
}
