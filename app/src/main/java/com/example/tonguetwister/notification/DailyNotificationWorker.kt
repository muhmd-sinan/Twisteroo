package com.example.tonguetwister.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.tonguetwister.R
import com.example.tonguetwister.data.AppDatabase
import com.example.tonguetwister.preferences.DailyTwisterPreferences
import com.example.tonguetwister.repository.TongueTwisterRepository

class DailyNotificationWorker(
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
            val twister = repo.getDailyTongueTwister("English")
            sendNotification(twister.text)
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private fun sendNotification(text: String) {
        val channelId = "daily_twister_channel"
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Daily Tongue Twister",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Today's Tongue Twister")
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .build()

        manager.notify(1, notification)
    }
}
