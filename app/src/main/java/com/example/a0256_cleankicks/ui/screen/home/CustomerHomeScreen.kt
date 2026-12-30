package com.example.a0256_cleankicks.ui.screen.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.example.a0256_cleankicks.ui.screen.katalog.CatalogTab
import com.example.a0256_cleankicks.ui.screen.order.MyOrdersTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerHomeScreen(
    onOrderService: (Int) -> Unit,
    onOpenOrder: (Int) -> Unit,
    onProfile: () -> Unit
) {
    var tab by rememberSaveable { mutableStateOf(0) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CleanKicks") },
                actions = { TextButton(onClick = onProfile) { Text("Profil") } }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0, onClick = { tab = 0 },
                    icon = { Text("🧼") }, label = { Text("Katalog") }
                )
                NavigationBarItem(
                    selected = tab == 1, onClick = { tab = 1 },
                    icon = { Text("📦") }, label = { Text("Pesanan Saya") }
                )
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad)) {
            if (tab == 0) CatalogTab(onOrderService) else MyOrdersTab(onOpenOrder)
        }
    }
}