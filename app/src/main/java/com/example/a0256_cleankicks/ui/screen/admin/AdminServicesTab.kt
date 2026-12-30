package com.example.a0256_cleankicks.ui.screen.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0256_cleankicks.data.model.ServiceType
import com.example.a0256_cleankicks.ui.screen.common.ErrorBox
import com.example.a0256_cleankicks.ui.screen.common.LoadingBox
import com.example.a0256_cleankicks.util.formatRupiah
import com.example.a0256_cleankicks.viewmodel.AdminServicesViewModel
import kotlinx.coroutines.delay

@Composable
fun AdminServicesTab(onForm: (Int) -> Unit, vm: AdminServicesViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var toDelete by remember { mutableStateOf<ServiceType?>(null) }

    LaunchedEffect(query) {
        delay(300)
        vm.load(query)
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text("Cari layanan") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
        )
        state.message?.let {
            Spacer(Modifier.height(4.dp))
            Text(it, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(8.dp))
        when {
            state.loading && state.items.isEmpty() -> LoadingBox()
            state.error != null -> ErrorBox(state.error!!) { vm.load(query) }
            state.items.isEmpty() -> Text("Layanan tidak ditemukan", Modifier.padding(16.dp))
            else -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                items(state.items, key = { it.id }) { s ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(s.nama_paket, style = MaterialTheme.typography.titleMedium)
                            s.deskripsi?.let { Text(it) }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${formatRupiah(s.harga)}  •  ${s.estimasi_hari} hari",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { onForm(s.id) }) { Text("Edit") }
                                TextButton(onClick = { toDelete = s }) { Text("Hapus") }
                            }
                        }
                    }
                }
            }
        }
    }

    toDelete?.let { s ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus layanan?") },
            text = { Text("Paket \"${s.nama_paket}\" akan dihapus dari katalog.") },
            confirmButton = {
                TextButton(onClick = { vm.delete(s.id, query); toDelete = null }) { Text("Ya, hapus") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Batal") } }
        )
    }
}