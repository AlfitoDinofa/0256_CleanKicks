package com.example.a0256_cleankicks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0256_cleankicks.data.model.Order
import com.example.a0256_cleankicks.data.model.TrackingLog
import com.example.a0256_cleankicks.data.remote.RetrofitClient
import com.example.a0256_cleankicks.data.repository.OrderRepository
import com.example.a0256_cleankicks.util.toMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderDetailState(
    val loading: Boolean = true,
    val order: Order? = null,
    val logs: List<TrackingLog> = emptyList(),
    val error: String? = null,
    val message: String? = null
)

class OrderDetailViewModel : ViewModel() {
    private val repo = OrderRepository(RetrofitClient.api)
    private val _state = MutableStateFlow(OrderDetailState())
    val state: StateFlow<OrderDetailState> = _state.asStateFlow()

    fun load(id: Int) {
        viewModelScope.launch {
            _state.value = OrderDetailState(loading = true)
            val o = repo.order(id)
            val t = repo.tracking(id)
            _state.value = if (o.isSuccess && t.isSuccess) {
                OrderDetailState(loading = false, order = o.getOrNull(), logs = t.getOrNull()!!)
            } else {
                OrderDetailState(loading = false, error = (o.exceptionOrNull() ?: t.exceptionOrNull())!!.toMessage())
            }
        }
    }

    fun saveNote(id: Int, catatan: String) {
        viewModelScope.launch {
            repo.updateNote(id, catatan.ifBlank { null })
                .onSuccess {
                    repo.order(id).onSuccess { o ->
                        _state.update { it.copy(order = o, message = "Catatan berhasil diperbarui", error = null) }
                    }
                }
                .onFailure { e -> _state.update { it.copy(error = e.toMessage(), message = null) } }
        }
    }

    fun cancel(id: Int, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.cancel(id)
                .onSuccess { onDone() }
                .onFailure { e -> _state.update { it.copy(error = e.toMessage(), message = null) } }
        }
    }
}