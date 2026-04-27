package com.example.inventory.data

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isDevAuthenticated(): Boolean = prefs.getBoolean(KEY_DEV_AUTHENTICATED, false)

    fun setDevAuthenticated(isAuthenticated: Boolean) {
        prefs.edit().putBoolean(KEY_DEV_AUTHENTICATED, isAuthenticated).apply()
    }

    companion object {
        private const val PREFS_NAME = "stari_session"
        private const val KEY_DEV_AUTHENTICATED = "dev_authenticated"
    }
}
