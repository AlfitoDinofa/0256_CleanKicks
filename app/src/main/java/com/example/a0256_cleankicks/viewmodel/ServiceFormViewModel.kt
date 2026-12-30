package com.example.a0256_cleankicks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0256_cleankicks.data.model.ServiceRequest
import com.example.a0256_cleankicks.data.model.ServiceType
import com.example.a0256_cleankicks.data.remote.RetrofitClient
import com.example.a0256_cleankicks.data.repository.ServiceRepository
import com.example.a0256_cleankicks.util.toMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ServiceFormState(
    val ready: Boolean = false,
    val initial: ServiceType? = null,
    val saving: Boolean = false,
    val error: String? = null
)

class ServiceFormViewModel : ViewModel() {
    private val repo = ServiceRepository(RetrofitClient.api)
    private val _state = MutableStateFlow(ServiceFormState())
    val state: StateFlow<ServiceFormState> = _state.asStateFlow()

    fun load(id: Int) {
        if (id == 0) { _state.update { it.copy(ready = true) }; return }
        viewModelScope.launch {
            repo.getServices(null)
                .onSuccess { list ->
                    _state.update { it.copy(ready = true, initial = list.firstOrNull { s -> s.id == id }) }
                }
                .onFailure { e -> _state.update { it.copy(ready = true, error = e.toMessage()) } }
        }
    }

    fun save(id: Int, nama: String, deskripsi: String, hargaText: String, hariText: String, onSuccess: () -> Unit) {
        val harga = hargaText.trim().toDoubleOrNull()
        val hari = hariText.trim().toIntOrNull()
        val err = when {
            nama.isBlank() -> "Nama paket wajib diisi"
            harga == null || harga <= 0 -> "Harga harus lebih dari 0"
            hari == null || hari <= 0 -> "Estimasi hari harus bilangan bulat lebih dari 0"
            else -> null
        }
        if (err != null) { _state.update { it.copy(error = err) }; return }

        val req = ServiceRequest(nama.trim(), deskripsi.ifBlank { null }, harga!!, hari!!)
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null) }
            val r = if (id == 0) repo.create(req) else repo.update(id, req)
            r.onSuccess { _state.update { s -> s.copy(saving = false) }; onSuccess() }
                .onFailure { e -> _state.update { s -> s.copy(saving = false, error = e.toMessage()) } }
        }
    }
}