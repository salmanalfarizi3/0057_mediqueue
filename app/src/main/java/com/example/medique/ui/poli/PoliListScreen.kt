package com.example.medique.ui.poli

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.medique.data.model.PoliDto
import com.example.medique.utils.UiState
import com.example.medique.viewmodel.PatientViewModel
import java.time.LocalDate

@Composable
fun PoliListScreen(
    patientViewModel: PatientViewModel,
    onRegistrationCreated: () -> Unit
) {
    val poliState by patientViewModel.poliState.collectAsState()
    val actionState by patientViewModel.actionState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var searchQuery by remember { mutableStateOf("") }
    var selectedPoli by remember { mutableStateOf<PoliDto?>(null) }

    LaunchedEffect(Unit) {
        patientViewModel.loadPoli()
    }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                snackbarHostState.showSnackbar(state.data)
                patientViewModel.resetActionState()
                selectedPoli = null
                onRegistrationCreated()
            }
            is UiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                patientViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    if (selectedPoli != null) {
        RegisterPoliDialog(
            poli = selectedPoli!!,
            isLoading = actionState is UiState.Loading,
            onDismiss = { selectedPoli = null },
            onConfirm = { tanggal, keluhan ->
                patientViewModel.daftarPemeriksaan(selectedPoli!!.id, tanggal, keluhan)
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    patientViewModel.loadPoli(it)
                },
                label = { Text("Cari nama poli atau kode poli...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (val state = poliState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { patientViewModel.loadPoli(searchQuery) }) {
                            Text("Coba Lagi")
                        }
                    }
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Data layanan poli tidak ditemukan.")
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(state.data, key = { it.id }) { poli ->
                                PoliCard(
                                    poli = poli,
                                    onRegisterClick = { selectedPoli = poli }
                                )
                            }
                        }
                    }
                }
                UiState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun PoliCard(
    poli: PoliDto,
    onRegisterClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = poli.namaPoli,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = poli.kodePoli,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text("Dokter Jaga: ${poli.namaDokterJaga}", style = MaterialTheme.typography.bodyMedium)
            Text("Jam Layanan: ${poli.jamOperasional}", style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sisa Kuota: ${poli.sisaKuota} / ${poli.kuotaHarian}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (poli.sisaKuota > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
                Button(
                    onClick = onRegisterClick,
                    enabled = poli.sisaKuota > 0,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (poli.sisaKuota > 0) "Daftar" else "Penuh")
                }
            }
        }
    }
}

@Composable
private fun RegisterPoliDialog(
    poli: PoliDto,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (tanggal: String, keluhan: String) -> Unit
) {
    var tanggal by remember { mutableStateOf(LocalDate.now().toString()) }
    var keluhan by remember { mutableStateOf("") }
    var tanggalError by remember { mutableStateOf<String?>(null) }
    var keluhanError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daftar ${poli.namaPoli}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Dokter: ${poli.namaDokterJaga}", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it; tanggalError = null },
                    label = { Text("Tanggal Kunjungan (YYYY-MM-DD)") },
                    isError = tanggalError != null,
                    supportingText = tanggalError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = keluhan,
                    onValueChange = { keluhan = it; keluhanError = null },
                    label = { Text("Keluhan / Gejala") },
                    isError = keluhanError != null,
                    supportingText = keluhanError?.let { msg -> { Text(msg) } },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isLoading,
                onClick = {
                    var valid = true
                    val parsedDate = runCatching { LocalDate.parse(tanggal.trim()) }.getOrNull()
                    if (parsedDate == null || parsedDate.isBefore(LocalDate.now())) {
                        tanggalError = "Gunakan format YYYY-MM-DD (minimal hari ini)"
                        valid = false
                    }
                    if (keluhan.isBlank()) {
                        keluhanError = "Keluhan wajib diisi"
                        valid = false
                    }
                    if (valid) {
                        onConfirm(tanggal, keluhan)
                    }
                }
            ) {
                Text(if (isLoading) "Memproses..." else "Daftar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}