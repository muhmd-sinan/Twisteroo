package com.example.tonguetwister.preferences

import android.content.Context

class OnboardingPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("onboarding_prefs", Context.MODE_PRIVATE)

    fun hasSeenOnboarding(): Boolean = prefs.getBoolean("has_seen_onboarding", false)

    fun markOnboardingSeen() {
        prefs.edit().putBoolean("has_seen_onboarding", true).apply()
    }
}
