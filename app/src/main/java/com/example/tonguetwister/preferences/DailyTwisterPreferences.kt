package com.example.tonguetwister.preferences

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DailyTwisterPreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("daily_twister_prefs", Context.MODE_PRIVATE)

    private fun todayDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    fun getTodaysTwisterId(language: String): String? {
        val lastDate = prefs.getString("last_date_$language", null)
        if (lastDate != todayDate()) {
            return null // It's a new day
        }
        return prefs.getString("daily_${language}_id", null)
    }

    fun saveTodaysTwisterId(language: String, id: String) {
        prefs.edit().apply {
            putString("last_date_$language", todayDate())
            putString("daily_${language}_id", id)
            apply()
        }
    }
}
