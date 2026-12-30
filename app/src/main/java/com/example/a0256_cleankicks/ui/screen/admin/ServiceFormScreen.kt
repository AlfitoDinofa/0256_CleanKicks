package com.example.a0256_cleankicks.ui.screen.admin

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0256_cleankicks.ui.screen.common.LoadingBox
import com.example.a0256_cleankicks.viewmodel.ServiceFormViewModel

@Composable
fun ServiceFormScreen(
    serviceId: Int,
    onBack: () -> Unit,
    onDone: () -> Unit,
    vm: ServiceFormViewModel = viewModel()
) {
    val ctx = LocalContext.current
    val state by vm.state.collectAsState()
    LaunchedEffect(serviceId) { vm.load(serviceId) }

    if (!state.ready) {
        LoadingBox()
    } else {
        val init = state.initial
        var nama by remember(init) { mutableStateOf(init?.nama_paket ?: "") }
        var deskripsi by remember(init) { mutableStateOf(init?.deskripsi ?: "") }
        var harga by remember(init) {
            mutableStateOf(init?.harga?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "")
        }
        var hari by remember(init) { mutableStateOf(init?.estimasi_hari?.toString() ?: "") }

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
            TextButton(onClick = onBack) { Text("← Kembali") }
            Text(
                if (serviceId == 0) "Tambah Layanan" else "Edit Layanan",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = nama, onValueChange = { nama = it }, label = { Text("Nama paket") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = deskripsi, onValueChange = { deskripsi = it }, label = { Text("Deskripsi") },
                minLines = 2, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = harga, onValueChange = { harga = it }, label = { Text("Harga (Rp)") },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = hari, onValueChange = { hari = it }, label = { Text("Estimasi (hari)") },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            state.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    vm.save(serviceId, nama, deskripsi, harga, hari) {
                        Toast.makeText(ctx, "Layanan disimpan", Toast.LENGTH_SHORT).show()
                        onDone()
                    }
                },
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Simpan")
            }
        }
    }
}