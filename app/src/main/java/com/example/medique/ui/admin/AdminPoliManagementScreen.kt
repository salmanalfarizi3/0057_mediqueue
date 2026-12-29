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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.medique.data.model.PoliDto
import com.example.medique.utils.UiState
import com.example.medique.viewmodel.AdminViewModel

@Composable
fun AdminPoliManagementScreen(
    adminViewModel: AdminViewModel
) {
    val poliState by adminViewModel.poliState.collectAsState()
    val actionState by adminViewModel.actionState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var searchQuery by remember { mutableStateOf("") }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingPoli by remember { mutableStateOf<PoliDto?>(null) }
    var deletingPoli by remember { mutableStateOf<PoliDto?>(null) }

    LaunchedEffect(Unit) {
        adminViewModel.loadPoli()
    }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                snackbarHostState.showSnackbar(state.data)
                adminViewModel.resetActionState()
                showFormDialog = false
                editingPoli = null
                deletingPoli = null
            }
            is UiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                adminViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    if (showFormDialog) {
        PoliFormDialog(
            initial = editingPoli,
            isLoading = actionState is UiState.Loading,
            onDismiss = {
                showFormDialog = false
                editingPoli = null
            },
            onConfirm = { kode, nama, dokter, jam, kuota ->
                if (editingPoli == null) {
                    adminViewModel.createPoli(kode, nama, dokter, jam, kuota)
                } else {
                    adminViewModel.updatePoli(editingPoli!!.id, kode, nama, dokter, jam, kuota)
                }
            }
        )
    }

    if (deletingPoli != null) {
        AlertDialog(
            onDismissRequest = { deletingPoli = null },
            title = { Text("Hapus Layanan Poli?") },
            text = { Text("Yakin ingin menghapus ${deletingPoli!!.namaPoli} (${deletingPoli!!.kodePoli})?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = { adminViewModel.deletePoli(deletingPoli!!.id) }
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { deletingPoli = null }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingPoli = null
                    showFormDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Poli")
            }
        }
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
                    adminViewModel.loadPoli(it)
                },
                label = { Text("Cari nama atau kode poli...") },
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
                        Button(onClick = { adminViewModel.loadPoli(searchQuery) }) {
                            Text("Coba Lagi")
                        }
                    }
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Data poli tidak ditemukan.")
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(state.data, key = { it.id }) { poli ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${poli.namaPoli} (${poli.kodePoli})",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text("Dokter: ${poli.namaDokterJaga}")
                                            Text("Jam: ${poli.jamOperasional}")
                                            Text("Kuota: ${poli.sisaKuota} / ${poli.kuotaHarian}")
                                        }
                                        Row {
                                            IconButton(onClick = {
                                                editingPoli = poli
                                                showFormDialog = true
                                            }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Ubah Poli")
                                            }
                                            IconButton(onClick = { deletingPoli = poli }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Hapus Poli",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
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

@Composable
private fun PoliFormDialog(
    initial: PoliDto?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (kode: String, nama: String, dokter: String, jam: String, kuota: Int) -> Unit
) {
    var kode by remember(initial) { mutableStateOf(initial?.kodePoli ?: "") }
    var nama by remember(initial) { mutableStateOf(initial?.namaPoli ?: "") }
    var dokter by remember(initial) { mutableStateOf(initial?.namaDokterJaga ?: "") }
    var jam by remember(initial) { mutableStateOf(initial?.jamOperasional ?: "") }
    var kuota by remember(initial) { mutableStateOf(initial?.kuotaHarian?.toString() ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Layanan Poli" else "Ubah Layanan Poli") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = kode,
                    onValueChange = { kode = it; errorMsg = null },
                    label = { Text("Kode Poli (mis. POL-04)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it; errorMsg = null },
                    label = { Text("Nama Poli") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dokter,
                    onValueChange = { dokter = it; errorMsg = null },
                    label = { Text("Dokter Jaga") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = jam,
                    onValueChange = { jam = it; errorMsg = null },
                    label = { Text("Jam Operasional (mis. 08:00 - 14:00)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = kuota,
                    onValueChange = { kuota = it; errorMsg = null },
                    label = { Text("Kuota Harian") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isLoading,
                onClick = {
                    val parsedKuota = kuota.trim().toIntOrNull()
                    if (kode.isBlank() || nama.isBlank() || dokter.isBlank() || jam.isBlank() || parsedKuota == null || parsedKuota < 0) {
                        errorMsg = "Semua kolom wajib diisi dan kuota tidak boleh negatif"
                    } else {
                        onConfirm(kode, nama, dokter, jam, parsedKuota)
                    }
                }
            ) {
                Text(if (isLoading) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}