package com.example.a0256_cleankicks.ui.screen.order

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.a0256_cleankicks.viewmodel.CreateOrderViewModel

@Composable
fun CreateOrderScreen(
    serviceId: Int,
    onBack: () -> Unit,
    onDone: () -> Unit,
    vm: CreateOrderViewModel = viewModel()
) {
    val ctx = LocalContext.current
    val state by vm.state.collectAsState()
    var merek by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }

    LaunchedEffect(serviceId) { vm.loadService(serviceId) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.setPhoto(ctx, uri)
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
        TextButton(onClick = onBack) { Text("← Kembali") }
        Text("Buat Pesanan", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text("Layanan: ${state.serviceName ?: "..."}", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = merek, onValueChange = { merek = it }, label = { Text("Merek / jenis sepatu") },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = catatan, onValueChange = { catatan = it }, label = { Text("Catatan khusus (opsional)") },
            minLines = 2, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        state.photo?.let {
            AsyncImage(
                model = it, contentDescription = "Foto sepatu",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(200.dp)
            )
            Spacer(Modifier.height(8.dp))
        }
        OutlinedButton(
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (state.photo == null) "Pilih Foto Sepatu" else "Ganti Foto") }

        state.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                vm.submit(serviceId, merek, catatan) {
                    Toast.makeText(ctx, "Pesanan berhasil dibuat", Toast.LENGTH_SHORT).show()
                    onDone()
                }
            },
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text("Pesan Sekarang")
        }
    }
}