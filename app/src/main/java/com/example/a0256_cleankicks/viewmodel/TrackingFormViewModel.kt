package com.example.a0256_cleankicks.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0256_cleankicks.data.remote.RetrofitClient
import com.example.a0256_cleankicks.data.repository.AdminRepository
import com.example.a0256_cleankicks.data.repository.OrderRepository
import com.example.a0256_cleankicks.util.FileHelper
import com.example.a0256_cleankicks.util.toMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TrackingFormState(
    val ready: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val initialNote: String = "",
    val oldBefore: String? = null,
    val oldAfter: String? = null,
    val isFirst: Boolean = false,
    val before: FileHelper.Picked? = null,
    val after: FileHelper.Picked? = null
)

class TrackingFormViewModel : ViewModel() {
    private val orders = OrderRepository(RetrofitClient.api)
    private val admin = AdminRepository(RetrofitClient.api)
    private val _state = MutableStateFlow(TrackingFormState())
    val state: StateFlow<TrackingFormState> = _state.asStateFlow()

    fun load(orderId: Int, logId: Int) {
        if (logId == 0) { _state.update { it.copy(ready = true) }; return }
        viewModelScope.launch {
            orders.tracking(orderId)
                .onSuccess { logs ->
                    val log = logs.firstOrNull { it.id == logId }
                    val firstId = logs.minOfOrNull { it.id }
                    _state.update {
                        it.copy(
                            ready = true,
                            initialNote = log?.catatan_progres ?: "",
                            oldBefore = log?.before_photo_path,
                            oldAfter = log?.after_photo_path,
                            isFirst = firstId == logId
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(ready = true, error = e.toMessage()) } }
        }
    }

    fun pick(context: Context, uri: Uri, isBefore: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val p = FileHelper.copyToInternal(context.applicationContext, uri)
            when {
                p == null -> _state.update { it.copy(error = "Foto harus berformat JPG atau PNG") }
                p.file.length() > 5 * 1024 * 1024 -> {
                    p.file.delete()
                    _state.update { it.copy(error = "Ukuran foto maksimal 5 MB") }
                }
                else -> _state.update {
                    if (isBefore) it.copy(before = p, error = null) else it.copy(after = p, error = null)
                }
            }
        }
    }

    fun save(orderId: Int, logId: Int, catatan: String, onSuccess: () -> Unit) {
        if (catatan.isBlank()) { _state.update { it.copy(error = "Catatan progres wajib diisi") }; return }
        val s = _state.value
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null) }
            val r = if (logId == 0) admin.addTracking(orderId, catatan.trim(), s.before, s.after)
            else admin.updateTracking(logId, catatan.trim(), s.before, s.after)
            r.onSuccess { _state.update { st -> st.copy(saving = false) }; onSuccess() }
                .onFailure { e -> _state.update { st -> st.copy(saving = false, error = e.toMessage()) } }
        }
    }
}