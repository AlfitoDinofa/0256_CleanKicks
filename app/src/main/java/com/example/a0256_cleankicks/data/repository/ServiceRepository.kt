package com.example.a0256_cleankicks.data.repository

import com.example.a0256_cleankicks.data.model.ServiceType
import com.example.a0256_cleankicks.data.remote.ApiService

class ServiceRepository(private val api: ApiService) {
    suspend fun getServices(search: String?): Result<List<ServiceType>> =
        runCatching { api.getServices(search?.trim()?.ifBlank { null }) }
}