package com.example.tonguetwister.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.tonguetwister.data.AppDatabase
import com.example.tonguetwister.preferences.DailyTwisterPreferences
import com.example.tonguetwister.repository.TongueTwisterRepository

class DailyTongueTwisterWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val db = AppDatabase.getDatabase(applicationContext)
            val dailyPrefs = DailyTwisterPreferences(applicationContext)
            val repo = TongueTwisterRepository(
                applicationContext,
                db.tongueTwisterHistoryDao(),
                dailyPrefs
            )
            repo.getDailyTongueTwister("English")
            repo.getDailyTongueTwister("Malayalam")
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
