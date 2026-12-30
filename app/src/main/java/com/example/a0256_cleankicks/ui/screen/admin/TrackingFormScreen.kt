package com.example.a0256_cleankicks.ui.screen.admin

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
import com.example.a0256_cleankicks.ui.screen.common.LoadingBox
import com.example.a0256_cleankicks.util.photoUrl
import com.example.a0256_cleankicks.viewmodel.TrackingFormViewModel
import java.io.File

@Composable
fun TrackingFormScreen(
    orderId: Int,
    logId: Int,
    onBack: () -> Unit,
    onDone: () -> Unit,
    vm: TrackingFormViewModel = viewModel()
) {
    val ctx = LocalContext.current
    val state by vm.state.collectAsState()
    LaunchedEffect(orderId, logId) { vm.load(orderId, logId) }

    val pickBefore = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.pick(ctx, uri, true)
    }
    val pickAfter = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.pick(ctx, uri, false)
    }
    val imageOnly = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)

    if (!state.ready) {
        LoadingBox()
    } else {
        var catatan by remember(state.initialNote) { mutableStateOf(state.initialNote) }

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
            TextButton(onClick = onBack) { Text("← Kembali") }
            Text(
                if (logId == 0) "Tambah Tracking" else "Edit Tracking",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = catatan, onValueChange = { catatan = it }, label = { Text("Catatan progres") },
                minLines = 3, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            if (state.isFirst) {
                Text(
                    "Foto Before pada log awal tidak bisa diganti (itu foto kondisi awal pesanan).",
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                PhotoSection("Before", state.before?.file, state.oldBefore) { pickBefore.launch(imageOnly) }
            }
            Spacer(Modifier.height(16.dp))
            PhotoSection("After", state.after?.file, state.oldAfter) { pickAfter.launch(imageOnly) }

            state.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    vm.save(orderId, logId, catatan) {
                        Toast.makeText(ctx, "Tracking disimpan", Toast.LENGTH_SHORT).show()
                        onDone()
                    }
                },
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Simpan Tracking")
            }
        }
    }
}

@Composable
private fun PhotoSection(label: String, picked: File?, oldPath: String?, onPick: () -> Unit) {
    Text("Foto $label", style = MaterialTheme.typography.titleSmall)
    val model: Any? = picked ?: oldPath?.let { photoUrl(it) }
    if (model != null) {
        AsyncImage(
            model = model, contentDescription = label, contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(160.dp)
        )
        Spacer(Modifier.height(4.dp))
    }
    OutlinedButton(onClick = onPick, modifier = Modifier.fillMaxWidth()) {
        Text(if (model == null) "Pilih Foto $label" else "Ganti Foto $label")
    }
}