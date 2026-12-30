package com.example.a0256_cleankicks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0256_cleankicks.data.model.User
import com.example.a0256_cleankicks.data.remote.RetrofitClient
import com.example.a0256_cleankicks.data.repository.AuthRepository
import com.example.a0256_cleankicks.util.toMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val loading: Boolean = true,
    val user: User? = null,
    val error: String? = null,
    val message: String? = null
)

class ProfileViewModel : ViewModel() {
    private val repo = AuthRepository(RetrofitClient.api, RetrofitClient.tokenManager)
    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = ProfileUiState(loading = true)
            repo.getProfile()
                .onSuccess { _state.value = ProfileUiState(loading = false, user = it) }
                .onFailure { _state.value = ProfileUiState(loading = false, error = it.toMessage()) }
        }
    }

    fun save(nama: String, noHp: String) {
        if (nama.isBlank()) {
            _state.value = _state.value.copy(error = "Nama wajib diisi", message = null)
            return
        }
        viewModelScope.launch {
            repo.updateProfile(nama.trim(), noHp.ifBlank { null })
                .onSuccess { _state.value = ProfileUiState(loading = false, user = it, message = "Profil berhasil diperbarui") }
                .onFailure { _state.value = _state.value.copy(error = it.toMessage(), message = null) }
        }
    }

    fun logout() = repo.logout()
}