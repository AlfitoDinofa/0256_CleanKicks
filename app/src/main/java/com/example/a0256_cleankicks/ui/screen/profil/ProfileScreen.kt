package com.example.a0256_cleankicks.ui.screen.profil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0256_cleankicks.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    vm: ProfileViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    var nama by remember(state.user) { mutableStateOf(state.user?.nama ?: "") }
    var noHp by remember(state.user) { mutableStateOf(state.user?.no_hp ?: "") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Kembali") }
        Text("Profil Saya", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        if (state.loading) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            OutlinedTextField(
                value = state.user?.email ?: "", onValueChange = {}, label = { Text("Email") },
                enabled = false, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = nama, onValueChange = { nama = it }, label = { Text("Nama") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = noHp, onValueChange = { noHp = it }, label = { Text("Nomor HP") },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            state.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            state.message?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = { vm.save(nama, noHp) }, modifier = Modifier.fillMaxWidth()) { Text("Simpan") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { vm.logout(); onLogout() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Keluar") }
        }
    }
}