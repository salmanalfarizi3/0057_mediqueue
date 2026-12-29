package com.example.medique.ui.ticket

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
import androidx.compose.material.icons.filled.Edit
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
import com.example.medique.data.model.LocalTicketFile
import com.example.medique.utils.UiState
import com.example.medique.viewmodel.OfflineTicketViewModel

@Composable
fun OfflineTicketsScreen(
    offlineTicketViewModel: OfflineTicketViewModel
) {
    val ticketsState by offlineTicketViewModel.ticketsState.collectAsState()
    val actionState by offlineTicketViewModel.actionState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var searchQuery by remember { mutableStateOf("") }
    var editingTicket by remember { mutableStateOf<LocalTicketFile?>(null) }
    var deletingTicket by remember { mutableStateOf<LocalTicketFile?>(null) }

    LaunchedEffect(Unit) {
        offlineTicketViewModel.loadTickets()
    }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                snackbarHostState.showSnackbar(state.data)
                offlineTicketViewModel.resetActionState()
                editingTicket = null
                deletingTicket = null
            }
            is UiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                offlineTicketViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    // Dialog Edit Catatan Pribadi (REQ-25)
    if (editingTicket != null) {
        var note by remember(editingTicket) { mutableStateOf(editingTicket!!.catatanPribadi) }
        AlertDialog(
            onDismissRequest = { editingTicket = null },
            title = { Text("Ubah Catatan (${editingTicket!!.nomorAntrean})") },
            text = {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Catatan Pengingat Pribadi") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    offlineTicketViewModel.updateNote(editingTicket!!.namaFile, note)
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { editingTicket = null }) { Text("Batal") }
            }
        )
    }

    // Dialog Konfirmasi Hapus File JSON (REQ-26)
    if (deletingTicket != null) {
        AlertDialog(
            onDismissRequest = { deletingTicket = null },
            title = { Text("Hapus Tiket Offline?") },
            text = { Text("Berkas ${deletingTicket!!.namaFile} akan dihapus dari penyimpanan perangkat.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = { offlineTicketViewModel.deleteTicket(deletingTicket!!.namaFile) }
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { deletingTicket = null }) { Text("Batal") }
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
                    offlineTicketViewModel.loadTickets(it)
                },
                label = { Text("Cari nomor antrean atau nama poli (Offline)...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (val state = ticketsState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                    }
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Belum ada tiket offline tersimpan.")
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(state.data, key = { it.namaFile }) { ticket ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = ticket.nomorAntrean,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Row {
                                                IconButton(onClick = { editingTicket = ticket }) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Ubah Catatan")
                                                }
                                                IconButton(onClick = { deletingTicket = ticket }) {
                                                    Icon(
                                                        Icons.Default.Delete,
                                                        contentDescription = "Hapus Tiket",
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            }
                                        }
                                        Text("Pasien: ${ticket.namaPasien}", fontWeight = FontWeight.Medium)
                                        Text("Poli: ${ticket.namaPoli}")
                                        Text("Dokter: ${ticket.dokterJaga}")
                                        Text("Jadwal: ${ticket.tanggalKunjungan} (${ticket.jamOperasional})")
                                        Text(
                                            text = "Catatan: ${ticket.catatanPribadi.ifBlank { "-" }}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "File: ${ticket.namaFile}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                UiState.Idle -> Unit
            }
        }
    }
}