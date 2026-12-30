package com.example.a0256_cleankicks.data.repository

import com.example.a0256_cleankicks.data.model.*
import com.example.a0256_cleankicks.data.remote.ApiService
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class OrderRepository(private val api: ApiService) {

    suspend fun createOrder(serviceId: Int, merek: String, catatan: String?, photo: File, mime: String) =
        runCatching {
            val text = "text/plain".toMediaType()
            api.createOrder(
                serviceId.toString().toRequestBody(text),
                merek.toRequestBody(text),
                catatan?.toRequestBody(text),
                MultipartBody.Part.createFormData("foto", photo.name, photo.asRequestBody(mime.toMediaType()))
            ).message
        }

    suspend fun myOrders() = runCatching { api.getMyOrders() }
    suspend fun order(id: Int) = runCatching { api.getOrder(id) }
    suspend fun tracking(id: Int) = runCatching { api.getTracking(id) }
    suspend fun updateNote(id: Int, catatan: String?) =
        runCatching { api.updateOrder(id, UpdateNoteRequest(catatan)).message }
    suspend fun cancel(id: Int) = runCatching { api.deleteOrder(id).message }
}