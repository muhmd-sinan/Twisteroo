package com.example.tonguetwister.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.tonguetwister.preferences.NotificationPreferences

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = NotificationPreferences(context)
            if (prefs.isEnabled()) {
                NotificationScheduler.schedule(context, prefs.getHour(), prefs.getMinute())
            }
        }
    }
}
