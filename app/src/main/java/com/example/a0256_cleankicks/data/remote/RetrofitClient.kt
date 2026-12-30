package com.example.a0256_cleankicks.data.remote

import android.content.Context
import com.example.a0256_cleankicks.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// 10.0.2.2 = localhost laptop jika pakai emulator.
// HP asli: ganti ke IP laptop, mis. http://192.168.1.5:3000
const val SERVER_URL = "http://10.0.2.2:3000"
const val BASE_URL = "$SERVER_URL/api/"
const val FILE_URL = "$SERVER_URL/uploads/"

object RetrofitClient {
    lateinit var tokenManager: TokenManager
        private set

    fun init(context: Context) {
        tokenManager = TokenManager(context.applicationContext)
    }

    // client polos (tanpa authenticator) khusus untuk refresh token
    private val plainApi: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(OkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    val api: ApiService by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val b = chain.request().newBuilder()
                tokenManager.accessToken?.let { b.header("Authorization", "Bearer $it") }
                chain.proceed(b.build())
            }
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .authenticator(TokenAuthenticator(tokenManager, plainApi))
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}