package com.example.a0256_cleankicks.ui.screen.common

fun statusLabel(s: String): String = when (s) {
    "PENDING" -> "Menunggu"
    "IN_PROGRESS" -> "Dikerjakan"
    "READY_PICKUP" -> "Siap Diambil"
    else -> "Selesai"
}