package com.example.a0256_cleankicks.util

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

fun Throwable.toMessage(): String = when (this) {
    is HttpException -> try {
        JSONObject(response()?.errorBody()?.string() ?: "").getString("message")
    } catch (e: Exception) {
        "Terjadi kesalahan (${code()})"
    }
    is IOException -> "Tidak dapat terhubung ke server. Cek koneksi."
    else -> message ?: "Terjadi kesalahan"
}