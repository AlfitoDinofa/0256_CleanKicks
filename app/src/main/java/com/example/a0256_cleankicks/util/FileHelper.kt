package com.example.a0256_cleankicks.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

object FileHelper {
    data class Picked(val file: File, val mime: String)

    fun copyToInternal(context: Context, uri: Uri): Picked? {
        val mime = context.contentResolver.getType(uri) ?: return null
        if (mime != "image/jpeg" && mime != "image/png") return null
        val ext = if (mime == "image/png") "png" else "jpg"
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        val out = File(dir, "${UUID.randomUUID()}.$ext")
        val input = context.contentResolver.openInputStream(uri) ?: return null
        input.use { i -> out.outputStream().use { o -> i.copyTo(o) } }
        return Picked(out, mime)
    }
}