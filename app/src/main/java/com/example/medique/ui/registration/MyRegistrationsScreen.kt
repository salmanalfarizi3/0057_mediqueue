package com.example.medique.ui.registration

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.medique.data.model.PendaftaranDto
import com.example.medique.data.model.QueueStatus
import com.example.medique.utils.UiState
import com.example.medique.viewmodel.PatientViewModel

@Composable
fun MyRegistrationsScreen(
    patientViewModel: PatientViewModel,
    onSaveOfflineTicket: (PendaftaranDto) -> Unit = {}
) {
    val pendaftaranState by patientViewModel.pendaftaranState.collectAsState()
    val actionState by patientViewModel.actionState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var searchQuery by remember { mutableStateOf("") }
    var editingItem by remember { mutableStateOf<PendaftaranDto?>(null) }
    var cancellingItem by remember { mutableStateOf<PendaftaranDto?>(null) }

    LaunchedEffect(Unit) {
        patientViewModel.loadMyPendaftaran()
    }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                snackbarHostState.showSnackbar(state.data)
                patientViewModel.resetActionState()
                editingItem = null
                cancellingItem = null
            }
            is UiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                patientViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    // Dialog Edit Keluhan (REQ-16)
    if (editingItem != null) {
        var newKeluhan by remember(editingItem) { mutableStateOf(editingItem?.keluhan ?: "") }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("Ubah Keluhan (${editingItem!!.nomorAntrean})") },
            text = {
                OutlinedTextField(
                    value = newKeluhan,
                    onValueChange = { newKeluhan = it; errorMsg = null },
                    label = { Text("Catatan Keluhan") },
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg -> { Text(msg) } },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newKeluhan.isBlank()) {
                        errorMsg = "Keluhan tidak boleh kosong"
                    } else {
                        patientViewModel.updateKeluhan(editingItem!!.id, newKeluhan)
                    }
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text("Batal") }
            }
        )
    }

    // Dialog Konfirmasi Batalkan Antrean (REQ-17)
    if (cancellingItem != null) {
        AlertDialog(
            onDismissRequest = { cancellingItem = null },
            title = { Text("Batalkan Antrean?") },
            text = {
                Text("Anda yakin ingin membatalkan antrean ${cancellingItem!!.nomorAntrean} pada ${cancellingItem!!.namaPoli ?: "poli ini"}?")
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = { patientViewModel.batalkanPendaftaran(cancellingItem!!.id) }
                ) { Text("Ya, Batalkan") }
            },
            dismissButton = {
                TextButton(onClick = { cancellingItem = null }) { Text("Tidak") }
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
                    patientViewModel.loadMyPendaftaran(it)
                },
                label = { Text("Cari nomor antrean, nama poli, atau status...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (val state = pendaftaranState) {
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
                        Button(onClick = { patientViewModel.loadMyPendaftaran(searchQuery) }) {
                            Text("Coba Lagi")
                        }
                    }
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Belum ada riwayat pendaftaran yang sesuai.")
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(state.data, key = { it.id }) { item ->
                                RegistrationCard(
                                    item = item,
                                    onEditClick = { editingItem = item },
                                    onCancelClick = { cancellingItem = item },
                                    onSaveOfflineClick = { onSaveOfflineTicket(item) }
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
private fun RegistrationCard(
    item: PendaftaranDto,
    onEditClick: () -> Unit,
    onCancelClick: () -> Unit,
    onSaveOfflineClick: () -> Unit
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
                    text = item.nomorAntrean,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item.statusAntrean.name,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text("Poli: ${item.namaPoli ?: "-"}", fontWeight = FontWeight.Medium)
            Text("Dokter: ${item.namaDokterJaga ?: "-"}")
            Text("Tanggal: ${item.tanggalKunjungan}")
            Text("Keluhan: ${item.keluhan?.ifBlank { "-" } ?: "-"}")

            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onSaveOfflineClick,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Simpan Tiket")
                }
                if (item.statusAntrean == QueueStatus.MENUNGGU) {
                    OutlinedButton(
                        onClick = onEditClick,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Ubah Keluhan")
                    }
                    TextButton(
                        onClick = onCancelClick,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Batalkan")
                    }
                }
            }
        }
    }
}