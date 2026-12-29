package com.example.medique.ui.admin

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import com.example.medique.viewmodel.AdminViewModel

@Composable
fun AdminQueueDashboardScreen(
    adminViewModel: AdminViewModel
) {
    val queueState by adminViewModel.queueState.collectAsState()
    val actionState by adminViewModel.actionState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var searchQuery by remember { mutableStateOf("") }
    var statusTarget by remember { mutableStateOf<PendaftaranDto?>(null) }
    var deleteTarget by remember { mutableStateOf<PendaftaranDto?>(null) }

    LaunchedEffect(Unit) {
        adminViewModel.loadAllQueues()
    }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                snackbarHostState.showSnackbar(state.data)
                adminViewModel.resetActionState()
                statusTarget = null
                deleteTarget = null
            }
            is UiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                adminViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    // Dialog Update Status Antrean (REQ-20)
    if (statusTarget != null) {
        var selectedStatus by remember(statusTarget) { mutableStateOf(statusTarget!!.statusAntrean) }
        AlertDialog(
            onDismissRequest = { statusTarget = null },
            title = { Text("Ubah Status (${statusTarget!!.nomorAntrean})") },
            text = {
                Column {
                    QueueStatus.entries.forEach { status ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(
                                selected = selectedStatus == status,
                                onClick = { selectedStatus = status }
                            )
                            Text(status.name)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    adminViewModel.updateQueueStatus(statusTarget!!.id, selectedStatus)
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { statusTarget = null }) { Text("Batal") }
            }
        )
    }

    // Dialog Konfirmasi Hapus Antrean (REQ-21)
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus Antrean Tidak Valid?") },
            text = {
                Text("Yakin menghapus antrean ${deleteTarget!!.nomorAntrean} milik ${deleteTarget!!.namaPasien ?: "pasien"}? Jika masih MENUNGGU, kuota poli akan dikembalikan.")
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = { adminViewModel.deleteQueue(deleteTarget!!.id) }
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Batal") }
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
                    adminViewModel.loadAllQueues(it)
                },
                label = { Text("Cari nomor antrean, nama poli, atau status...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (val state = queueState) {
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
                        Button(onClick = { adminViewModel.loadAllQueues(searchQuery) }) {
                            Text("Coba Lagi")
                        }
                    }
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Belum ada data antrean pasien.")
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(state.data, key = { it.id }) { item ->
                                AdminQueueCard(
                                    item = item,
                                    onUpdateStatus = { statusTarget = item },
                                    onDelete = { deleteTarget = item }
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
private fun AdminQueueCard(
    item: PendaftaranDto,
    onUpdateStatus: () -> Unit,
    onDelete: () -> Unit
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
                    text = "${item.nomorAntrean} • ${item.namaPasien ?: "-"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.statusAntrean.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text("Poli: ${item.namaPoli ?: "-"}")
            Text("Tanggal: ${item.tanggalKunjungan}")
            Text("Keluhan: ${item.keluhan?.ifBlank { "-" } ?: "-"}")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = onUpdateStatus, shape = RoundedCornerShape(10.dp)) {
                    Text("Ubah Status")
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Hapus Antrean",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}