package com.example.a0256_cleankicks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0256_cleankicks.data.remote.RetrofitClient
import com.example.a0256_cleankicks.data.repository.AuthRepository
import com.example.a0256_cleankicks.util.Validators
import com.example.a0256_cleankicks.util.toMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(val loading: Boolean = false, val error: String? = null)

class AuthViewModel : ViewModel() {
    private val repo = AuthRepository(RetrofitClient.api, RetrofitClient.tokenManager)
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, password: String, onSuccess: (String) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = AuthUiState(error = "Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            _state.value = AuthUiState(loading = true)
            repo.login(email.trim(), password)
                .onSuccess { _state.value = AuthUiState(); onSuccess(it.role) }
                .onFailure { _state.value = AuthUiState(error = it.toMessage()) }
        }
    }

    fun register(nama: String, email: String, noHp: String, password: String, onSuccess: () -> Unit) {
        val err = when {
            nama.isBlank() -> "Nama wajib diisi"
            !Validators.isEmail(email.trim()) -> "Format email tidak valid"
            password.length < 6 -> "Password minimal 6 karakter"
            else -> null
        }
        if (err != null) { _state.value = AuthUiState(error = err); return }
        viewModelScope.launch {
            _state.value = AuthUiState(loading = true)
            repo.register(nama.trim(), email.trim(), password, noHp.ifBlank { null })
                .onSuccess { _state.value = AuthUiState(); onSuccess() }
                .onFailure { _state.value = AuthUiState(error = it.toMessage()) }
        }
    }
}