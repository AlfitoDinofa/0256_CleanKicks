package com.example.a0256_cleankicks.util

import com.example.a0256_cleankicks.data.remote.FILE_URL
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(v: Double): String =
    "Rp " + NumberFormat.getNumberInstance(Locale("id", "ID")).format(v)

fun formatDate(s: String): String = s.take(10)

fun photoUrl(path: String): String = FILE_URL + path