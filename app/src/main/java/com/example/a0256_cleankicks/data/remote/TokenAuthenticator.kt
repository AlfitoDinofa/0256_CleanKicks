package com.example.a0256_cleankicks.data.remote

import com.example.a0256_cleankicks.data.local.TokenManager
import com.example.a0256_cleankicks.data.model.RefreshRequest
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

// Dipanggil otomatis saat server membalas 401 (access token kedaluwarsa)
class TokenAuthenticator(
    private val tm: TokenManager,
    private val plainApi: ApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") || path.endsWith("/auth/register") || path.endsWith("/auth/refresh")) {
            return null
        }
        synchronized(this) {
            val refresh = tm.refreshToken ?: return null
            val sent = response.request.header("Authorization")?.removePrefix("Bearer ")
            val current = tm.accessToken
            // token sudah diperbarui oleh request lain
            if (current != null && current != sent) return withToken(response.request, current)

            val res = try {
                plainApi.refresh(RefreshRequest(refresh)).execute()
            } catch (e: Exception) {
                return null
            }
            val body = res.body()
            return if (res.isSuccessful && body != null) {
                tm.saveSession(body)
                withToken(response.request, body.accessToken)
            } else {
                tm.clear()
                null
            }
        }
    }

    private fun withToken(req: Request, token: String) =
        req.newBuilder().header("Authorization", "Bearer $token").build()
}