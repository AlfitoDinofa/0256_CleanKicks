package com.example.a0256_cleankicks.data.repository

import com.example.a0256_cleankicks.data.model.ServiceRequest
import com.example.a0256_cleankicks.data.remote.ApiService

class ServiceRepository(private val api: ApiService) {
    suspend fun getServices(search: String?) =
        runCatching { api.getServices(search?.trim()?.ifBlank { null }) }

    suspend fun create(r: ServiceRequest) = runCatching { api.createService(r).message }
    suspend fun update(id: Int, r: ServiceRequest) = runCatching { api.updateService(id, r).message }
    suspend fun delete(id: Int) = runCatching { api.deleteService(id).message }
}