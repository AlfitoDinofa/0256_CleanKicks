package com.example.a0256_cleankicks.util

import android.util.Patterns

object Validators {
    fun isEmail(s: String) = Patterns.EMAIL_ADDRESS.matcher(s).matches()
}