package com.example.a0256_cleankicks

import android.app.Application
import com.example.a0256_cleankicks.data.remote.RetrofitClient

class CleanKicksApp : Application() {
    override fun onCreate() {
        super.onCreate()
        RetrofitClient.init(this)
    }
}