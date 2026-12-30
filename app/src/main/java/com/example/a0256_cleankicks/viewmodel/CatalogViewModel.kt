package com.example.a0256_cleankicks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0256_cleankicks.data.model.ServiceType
import com.example.a0256_cleankicks.data.remote.RetrofitClient
import com.example.a0256_cleankicks.data.repository.ServiceRepository
import com.example.a0256_cleankicks.util.toMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogState(
    val loading: Boolean = true,
    val items: List<ServiceType> = emptyList(),
    val error: String? = null
)

class CatalogViewModel : ViewModel() {
    private val repo = ServiceRepository(RetrofitClient.api)
    private val _state = MutableStateFlow(CatalogState())
    val state: StateFlow<CatalogState> = _state.asStateFlow()

    fun load(search: String = "") {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.getServices(search)
                .onSuccess { list -> _state.update { it.copy(loading = false, items = list) } }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.toMessage()) } }
        }
    }
}