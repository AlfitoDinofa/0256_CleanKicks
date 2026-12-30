package com.example.a0256_cleankicks.ui.screen.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.a0256_cleankicks.ui.screen.common.ErrorBox
import com.example.a0256_cleankicks.ui.screen.common.LoadingBox
import com.example.a0256_cleankicks.ui.screen.common.StatusChip
import com.example.a0256_cleankicks.ui.screen.common.statusLabel
import com.example.a0256_cleankicks.ui.screen.order.PhotoBox
import com.example.a0256_cleankicks.util.formatDate
import com.example.a0256_cleankicks.util.photoUrl
import com.example.a0256_cleankicks.viewmodel.AdminOrderDetailViewModel
import com.example.a0256_cleankicks.viewmodel.nextStatusOf

@Composable
fun AdminOrderDetailScreen(
    orderId: Int,
    onBack: () -> Unit,
    onTrackingForm: (Int) -> Unit,   // parameter: logId (0 = log baru)
    vm: AdminOrderDetailViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    LaunchedEffect(orderId) { vm.load(orderId) }
    val o = state.order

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
                    Text("Pelanggan: ${o.nama_pelanggan ?: "-"}")
                    Text("${o.nama_paket ?: ""} • ${o.merek_sepatu}")
                    Text("Catatan: ${o.catatan ?: "-"}")
                    Text("Dipesan: ${formatDate(o.created_at)}", style = MaterialTheme.typography.bodySmall)
                }
                item {
                    AsyncImage(
                        model = photoUrl(o.foto_awal_path), contentDescription = "Foto kondisi awal",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                    )
                }
                item {
                    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                    val next = nextStatusOf(o.status)
                    if (next != null) {
                        Button(onClick = { vm.advance() }, modifier = Modifier.fillMaxWidth()) {
                            Text("Ubah status ke: ${statusLabel(next)}")
                        }
                    } else {
                        Text("Pesanan sudah selesai.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Riwayat Tracking", style = MaterialTheme.typography.titleLarge)
                        OutlinedButton(onClick = { onTrackingForm(0) }) { Text("+ Tracking") }
                    }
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
                            TextButton(onClick = { onTrackingForm(log.id) }) { Text("Edit") }
                        }
                    }
                }
            }
        }
    }
}