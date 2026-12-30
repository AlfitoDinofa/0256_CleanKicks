package com.example.a0256_cleankicks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0256_cleankicks.data.model.Order
import com.example.a0256_cleankicks.data.model.TrackingLog
import com.example.a0256_cleankicks.data.remote.RetrofitClient
import com.example.a0256_cleankicks.data.repository.AdminRepository
import com.example.a0256_cleankicks.data.repository.OrderRepository
import com.example.a0256_cleankicks.util.toMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val NEXT_STATUS = mapOf(
    "PENDING" to "IN_PROGRESS",
    "IN_PROGRESS" to "READY_PICKUP",
    "READY_PICKUP" to "COMPLETED"
)

fun nextStatusOf(status: String): String? = NEXT_STATUS[status]

data class AdminOrderDetailState(
    val loading: Boolean = true,
    val order: Order? = null,
    val logs: List<TrackingLog> = emptyList(),
    val error: String? = null,
    val message: String? = null
)

class AdminOrderDetailViewModel : ViewModel() {
    private val orders = OrderRepository(RetrofitClient.api)
    private val admin = AdminRepository(RetrofitClient.api)
    private val _state = MutableStateFlow(AdminOrderDetailState())
    val state: StateFlow<AdminOrderDetailState> = _state.asStateFlow()

    fun load(id: Int) {
        viewModelScope.launch {
            _state.value = AdminOrderDetailState(loading = true)
            val o = orders.order(id)
            val t = orders.tracking(id)
            _state.value = if (o.isSuccess && t.isSuccess) {
                AdminOrderDetailState(loading = false, order = o.getOrNull(), logs = t.getOrNull()!!)
            } else {
                AdminOrderDetailState(loading = false, error = (o.exceptionOrNull() ?: t.exceptionOrNull())!!.toMessage())
            }
        }
    }

    fun advance() {
        val o = _state.value.order ?: return
        val next = nextStatusOf(o.status) ?: return
        viewModelScope.launch {
            admin.updateStatus(o.id, next)
                .onSuccess {
                    orders.order(o.id).onSuccess { upd ->
                        _state.update { it.copy(order = upd, message = "Status diperbarui", error = null) }
                    }
                }
                .onFailure { e -> _state.update { it.copy(error = e.toMessage(), message = null) } }
        }
    }
}