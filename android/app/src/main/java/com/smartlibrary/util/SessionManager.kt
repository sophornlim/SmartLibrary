package com.smartlibrary.util

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("smart_library_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val USER_TOKEN = "user_token"
        private const val USER_ID = "user_id"
        private const val USER_NAME = "user_name"
        private const val USER_ROLE = "user_role"
        private const val DARK_MODE = "dark_mode"
    }

    fun saveAuthToken(token: String) {
        prefs.edit { putString(USER_TOKEN, token) }
    }

    @Suppress("unused")
    fun fetchAuthToken(): String? {
        return prefs.getString(USER_TOKEN, null)
    }

    fun saveUser(id: String, name: String, role: String) {
        prefs.edit {
            putString(USER_ID, id)
            putString(USER_NAME, name)
            putString(USER_ROLE, role)
        }
    }

    fun getUserId(): String? = prefs.getString(USER_ID, null)
    fun getUserName(): String? = prefs.getString(USER_NAME, null)
    fun getUserRole(): String? = prefs.getString(USER_ROLE, null)

    fun isDarkMode(): Boolean = prefs.getBoolean(DARK_MODE, false)

    fun setDarkMode(enabled: Boolean) {
        prefs.edit { putBoolean(DARK_MODE, enabled) }
    }

    @Suppress("unused")
    fun clear() {
        prefs.edit { clear() }
    }
}
