package com.example.a0256_cleankicks.ui.screen.order

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.a0256_cleankicks.ui.screen.common.ErrorBox
import com.example.a0256_cleankicks.ui.screen.common.LoadingBox
import com.example.a0256_cleankicks.ui.screen.common.StatusChip
import com.example.a0256_cleankicks.util.formatDate
import com.example.a0256_cleankicks.util.photoUrl
import com.example.a0256_cleankicks.viewmodel.OrderDetailViewModel

@Composable
fun OrderDetailScreen(orderId: Int, onBack: () -> Unit, vm: OrderDetailViewModel = viewModel()) {
    val ctx = LocalContext.current
    val state by vm.state.collectAsState()
    LaunchedEffect(orderId) { vm.load(orderId) }

    var showCancel by remember { mutableStateOf(false) }
    val o = state.order
    var note by remember(o) { mutableStateOf(o?.catatan ?: "") }

    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = onBack) { Text("← Kembali") }
        when {
            state.loading -> LoadingBox()
            o == null -> ErrorBox(state.error ?: "Pesanan tidak ditemukan") { vm.load(orderId) }
            else -> LazyColumn(
                Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Pesanan #${o.id}", style = MaterialTheme.typography.headlineSmall)
                        StatusChip(o.status)
                    }
                    Text("${o.nama_paket ?: ""} • ${o.merek_sepatu}")
                    Text("Dipesan: ${formatDate(o.created_at)}", style = MaterialTheme.typography.bodySmall)
                }
                item {
                    AsyncImage(
                        model = photoUrl(o.foto_awal_path), contentDescription = "Foto kondisi awal",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                    )
                }
                if (o.status == "PENDING") {
                    item {
                        OutlinedTextField(
                            value = note, onValueChange = { note = it }, label = { Text("Catatan") },
                            minLines = 2, modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { vm.saveNote(o.id, note) }) { Text("Simpan Catatan") }
                            OutlinedButton(onClick = { showCancel = true }) { Text("Batalkan Pesanan") }
                        }
                    }
                } else {
                    item { Text("Catatan: ${o.catatan ?: "-"}") }
                }
                item {
                    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                    Text("Riwayat Tracking", style = MaterialTheme.typography.titleLarge)
                }
                items(state.logs, key = { it.id }) { log ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(formatDate(log.created_at), style = MaterialTheme.typography.labelSmall)
                            Text(log.catatan_progres)
                            if (log.before_photo_path != null || log.after_photo_path != null) {
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PhotoBox("Before", log.before_photo_path, Modifier.weight(1f))
                                    PhotoBox("After", log.after_photo_path, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCancel) {
        AlertDialog(
            onDismissRequest = { showCancel = false },
            title = { Text("Batalkan pesanan?") },
            text = { Text("Pesanan akan dihapus dan tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    showCancel = false
                    vm.cancel(orderId) {
                        Toast.makeText(ctx, "Pesanan dibatalkan", Toast.LENGTH_SHORT).show()
                        onBack()
                    }
                }) { Text("Ya, batalkan") }
            },
            dismissButton = { TextButton(onClick = { showCancel = false }) { Text("Tidak") } }
        )
    }
}

@Composable
fun PhotoBox(label: String, path: String?, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        if (path != null) {
            AsyncImage(
                model = photoUrl(path), contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(120.dp)
            )
        } else {
            Text("-", style = MaterialTheme.typography.bodySmall)
        }
    }
}