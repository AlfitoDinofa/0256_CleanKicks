package com.example.a0256_cleankicks.ui.screen.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0256_cleankicks.ui.screen.common.ErrorBox
import com.example.a0256_cleankicks.ui.screen.common.LoadingBox
import com.example.a0256_cleankicks.ui.screen.common.StatusChip
import com.example.a0256_cleankicks.ui.screen.common.statusLabel
import com.example.a0256_cleankicks.util.formatDate
import com.example.a0256_cleankicks.viewmodel.AdminOrdersViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOrdersTab(onOpenOrder: (Int) -> Unit, vm: AdminOrdersViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(query, status) {
        delay(300)
        vm.load(status, query)
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text("Cari merek sepatu / nama pelanggan") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
        )
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf<String?>(null, "PENDING", "IN_PROGRESS", "READY_PICKUP", "COMPLETED").forEach { s ->
                FilterChip(
                    selected = status == s,
                    onClick = { status = s },
                    label = { Text(if (s == null) "Semua" else statusLabel(s)) }
                )
            }
        }
        when {
            state.loading && state.items.isEmpty() -> LoadingBox()
            state.error != null -> ErrorBox(state.error!!) { vm.load(status, query) }
            state.items.isEmpty() -> Text("Tidak ada pesanan", Modifier.padding(16.dp))
            else -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(state.items, key = { it.id }) { o ->
                    Card(Modifier.fillMaxWidth().clickable { onOpenOrder(o.id) }) {
                        Column(Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("#${o.id} ${o.nama_pelanggan ?: ""}", style = MaterialTheme.typography.titleMedium)
                                StatusChip(o.status)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("${o.nama_paket ?: ""} • ${o.merek_sepatu}")
                            Text("Dipesan: ${formatDate(o.created_at)}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}