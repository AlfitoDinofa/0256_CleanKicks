package com.example.a0256_cleankicks.ui.screen.order

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0256_cleankicks.ui.screen.common.ErrorBox
import com.example.a0256_cleankicks.ui.screen.common.LoadingBox
import com.example.a0256_cleankicks.ui.screen.common.StatusChip
import com.example.a0256_cleankicks.util.formatDate
import com.example.a0256_cleankicks.viewmodel.MyOrdersViewModel

@Composable
fun MyOrdersTab(onOpenOrder: (Int) -> Unit, vm: MyOrdersViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.load() }

    Box(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        when {
            state.loading && state.items.isEmpty() -> LoadingBox()
            state.error != null -> ErrorBox(state.error!!) { vm.load() }
            state.items.isEmpty() -> Text(
                "Belum ada pesanan. Pilih layanan di tab Katalog.",
                Modifier.align(Alignment.Center)
            )
            else -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(state.items, key = { it.id }) { o ->
                    Card(Modifier.fillMaxWidth().clickable { onOpenOrder(o.id) }) {
                        Column(Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("#${o.id} ${o.nama_paket ?: ""}", style = MaterialTheme.typography.titleMedium)
                                StatusChip(o.status)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("Sepatu: ${o.merek_sepatu}")
                            Text("Dipesan: ${formatDate(o.created_at)}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}