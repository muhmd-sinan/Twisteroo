package com.example.tonguetwister.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tonguetwister.data.AppDatabase
import com.example.tonguetwister.preferences.DailyTwisterPreferences
import com.example.tonguetwister.preferences.StreakPreferences
import com.example.tonguetwister.repository.TongueTwisterRepository

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            val db = AppDatabase.getDatabase(context)
            val dailyTwisterPrefs = DailyTwisterPreferences(context)
            val streakPrefs = StreakPreferences(context)
            val repository = TongueTwisterRepository(
                context,
                db.tongueTwisterHistoryDao(),
                db.tongueTwisterFavoriteDao(),
                dailyTwisterPrefs
            )
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository, streakPrefs) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
