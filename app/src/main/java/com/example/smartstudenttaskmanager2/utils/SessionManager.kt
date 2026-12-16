package com.example.smartstudenttaskmanager2.utils

import android.content.Context
import com.example.smartstudenttaskmanager2.database.User

class SessionManager(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun saveLogin(user: User, remember: Boolean) {
        prefs.edit()
            .putInt(KEY_USER_ID, user.id)
            .putString(KEY_NAME, user.fullName)
            .putString(KEY_EMAIL, user.email)
            .putBoolean(KEY_REMEMBER, remember)
            .apply()
    }

    // Tự vào app khi đã đăng nhập VÀ có tick "Ghi nhớ đăng nhập"
    fun shouldAutoLogin(): Boolean =
        prefs.getInt(KEY_USER_ID, -1) > 0 && prefs.getBoolean(KEY_REMEMBER, false)

    fun userId(): Int = prefs.getInt(KEY_USER_ID, -1)
    fun fullName(): String = prefs.getString(KEY_NAME, "") ?: ""
    fun email(): String = prefs.getString(KEY_EMAIL, "") ?: ""

    fun updateName(name: String) {
        prefs.edit().putString(KEY_NAME, name).apply()
    }

    fun logout() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_USER_ID = "user_id"
        const val KEY_NAME = "full_name"
        const val KEY_EMAIL = "email"
        const val KEY_REMEMBER = "remember"
    }
}