package com.example.a0256_cleankicks.ui.screen.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LoadingBox() {
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorBox(message: String, onRetry: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onRetry) { Text("Coba lagi") }
    }
}

@Composable
fun StatusChip(status: String) {
    val (label, color) = when (status) {
        "PENDING" -> "Menunggu" to MaterialTheme.colorScheme.secondaryContainer
        "IN_PROGRESS" -> "Dikerjakan" to MaterialTheme.colorScheme.tertiaryContainer
        "READY_PICKUP" -> "Siap Diambil" to MaterialTheme.colorScheme.primaryContainer
        else -> "Selesai" to MaterialTheme.colorScheme.surfaceVariant
    }
    Surface(color = color, shape = RoundedCornerShape(50)) {
        Text(
            label,
            Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}