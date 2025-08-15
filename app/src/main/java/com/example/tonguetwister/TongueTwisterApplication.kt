package com.example.tonguetwister

import android.app.Application
import com.example.tonguetwister.data.AppDatabase
import com.example.tonguetwister.preferences.DailyTwisterPreferences
import com.example.tonguetwister.repository.TongueTwisterRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class TongueTwisterApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        saveTodaysTwisters()
    }

    override fun onTerminate() {
        super.onTerminate()
        appScope.cancel()
    }

    private fun saveTodaysTwisters() {
        val db = AppDatabase.getDatabase(this)
        val dailyTwisterPrefs = DailyTwisterPreferences(this)
        val repository = TongueTwisterRepository(this, db.tongueTwisterHistoryDao(), dailyTwisterPrefs)
        appScope.launch {
            repository.getDailyTongueTwister("Malayalam")
            repository.getDailyTongueTwister("English")
        }
    }
}
