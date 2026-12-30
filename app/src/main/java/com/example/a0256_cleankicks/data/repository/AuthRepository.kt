package com.example.a0256_cleankicks.data.repository

import com.example.a0256_cleankicks.data.local.TokenManager
import com.example.a0256_cleankicks.data.model.*
import com.example.a0256_cleankicks.data.remote.ApiService

class AuthRepository(private val api: ApiService, private val tm: TokenManager) {

    suspend fun login(email: String, password: String): Result<User> = runCatching {
        val r = api.login(LoginRequest(email, password))
        tm.saveSession(r)
        r.user
    }

    suspend fun register(nama: String, email: String, password: String, noHp: String?): Result<String> =
        runCatching { api.register(RegisterRequest(nama, email, password, noHp)).message }

    suspend fun getProfile(): Result<User> = runCatching { api.me() }

    suspend fun updateProfile(nama: String, noHp: String?): Result<User> =
        runCatching { api.updateMe(UpdateProfileRequest(nama, noHp)) }

    fun logout() = tm.clear()
}