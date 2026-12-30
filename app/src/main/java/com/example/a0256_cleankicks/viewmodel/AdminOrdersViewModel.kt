package com.example.a0256_cleankicks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0256_cleankicks.data.model.Order
import com.example.a0256_cleankicks.data.remote.RetrofitClient
import com.example.a0256_cleankicks.data.repository.AdminRepository
import com.example.a0256_cleankicks.util.toMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminOrdersState(
    val loading: Boolean = true,
    val items: List<Order> = emptyList(),
    val error: String? = null
)

class AdminOrdersViewModel : ViewModel() {
    private val repo = AdminRepository(RetrofitClient.api)
    private val _state = MutableStateFlow(AdminOrdersState())
    val state: StateFlow<AdminOrdersState> = _state.asStateFlow()

    fun load(status: String?, search: String) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.allOrders(status, search)
                .onSuccess { list -> _state.update { it.copy(loading = false, items = list) } }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.toMessage()) } }
        }
    }
}