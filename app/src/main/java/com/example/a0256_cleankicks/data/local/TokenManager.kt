package com.example.a0256_cleankicks.data.local

import android.content.Context
import com.example.a0256_cleankicks.data.model.AuthResponse

class TokenManager(context: Context) {
    private val prefs = context.getSharedPreferences("cleankicks_session", Context.MODE_PRIVATE)

    val accessToken: String? get() = prefs.getString("access", null)
    val refreshToken: String? get() = prefs.getString("refresh", null)
    val role: String? get() = prefs.getString("role", null)
    val isLoggedIn: Boolean get() = refreshToken != null

    fun saveSession(r: AuthResponse) {
        prefs.edit()
            .putString("access", r.accessToken)
            .putString("refresh", r.refreshToken)
            .putString("role", r.user.role)
            .apply()
    }

    fun clear() = prefs.edit().clear().apply()
}