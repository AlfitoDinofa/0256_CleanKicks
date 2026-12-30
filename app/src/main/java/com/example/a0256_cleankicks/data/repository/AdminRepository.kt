package com.example.a0256_cleankicks.data.repository

import com.example.a0256_cleankicks.data.model.StatusRequest
import com.example.a0256_cleankicks.data.remote.ApiService
import com.example.a0256_cleankicks.util.FileHelper
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class AdminRepository(private val api: ApiService) {

    suspend fun allOrders(status: String?, search: String?) =
        runCatching { api.getAllOrders(status, search?.trim()?.ifBlank { null }) }

    suspend fun updateStatus(id: Int, status: String) =
        runCatching { api.updateStatus(id, StatusRequest(status)).message }

    private fun part(name: String, p: FileHelper.Picked?): MultipartBody.Part? =
        p?.let {
            MultipartBody.Part.createFormData(name, it.file.name, it.file.asRequestBody(it.mime.toMediaType()))
        }

    private fun text(s: String) = s.toRequestBody("text/plain".toMediaType())

    suspend fun addTracking(orderId: Int, catatan: String, before: FileHelper.Picked?, after: FileHelper.Picked?) =
        runCatching {
            api.addTracking(orderId, text(catatan), part("before", before), part("after", after)).message
        }

    suspend fun updateTracking(logId: Int, catatan: String, before: FileHelper.Picked?, after: FileHelper.Picked?) =
        runCatching {
            api.updateTracking(logId, text(catatan), part("before", before), part("after", after)).message
        }
}