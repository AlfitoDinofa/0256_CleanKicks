package com.example.a0256_cleankicks.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0256_cleankicks.data.remote.RetrofitClient
import com.example.a0256_cleankicks.data.repository.OrderRepository
import com.example.a0256_cleankicks.data.repository.ServiceRepository
import com.example.a0256_cleankicks.util.FileHelper
import com.example.a0256_cleankicks.util.toMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class CreateOrderState(
    val loading: Boolean = false,
    val error: String? = null,
    val serviceName: String? = null,
    val photo: File? = null,
    val photoMime: String? = null
)

class CreateOrderViewModel : ViewModel() {
    private val orderRepo = OrderRepository(RetrofitClient.api)
    private val svcRepo = ServiceRepository(RetrofitClient.api)
    private val _state = MutableStateFlow(CreateOrderState())
    val state: StateFlow<CreateOrderState> = _state.asStateFlow()

    fun loadService(serviceId: Int) {
        viewModelScope.launch {
            svcRepo.getServices(null).onSuccess { list ->
                _state.update { it.copy(serviceName = list.firstOrNull { s -> s.id == serviceId }?.nama_paket) }
            }
        }
    }

    fun setPhoto(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val picked = FileHelper.copyToInternal(context, uri)
            when {
                picked == null ->
                    _state.update { it.copy(error = "Foto harus berformat JPG atau PNG") }
                picked.file.length() > 5 * 1024 * 1024 -> {
                    picked.file.delete()
                    _state.update { it.copy(error = "Ukuran foto maksimal 5 MB") }
                }
                else -> _state.update { it.copy(photo = picked.file, photoMime = picked.mime, error = null) }
            }
        }
    }

    fun submit(serviceId: Int, merek: String, catatan: String, onSuccess: () -> Unit) {
        val s = _state.value
        val err = when {
            merek.isBlank() -> "Merek sepatu wajib diisi"
            s.photo == null -> "Foto sepatu wajib dilampirkan"
            else -> null
        }
        if (err != null) { _state.update { it.copy(error = err) }; return }

        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            orderRepo.createOrder(serviceId, merek.trim(), catatan.ifBlank { null }, s.photo!!, s.photoMime!!)
                .onSuccess { _state.update { st -> st.copy(loading = false) }; onSuccess() }
                .onFailure { e -> _state.update { st -> st.copy(loading = false, error = e.toMessage()) } }
        }
    }
}