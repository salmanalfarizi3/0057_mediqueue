package com.example.medique.ui.patient

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.medique.data.model.QueueStatus
import com.example.medique.utils.UiState
import com.example.medique.viewmodel.PatientViewModel

@Composable
fun PatientHomeScreen(
    patientViewModel: PatientViewModel,
    onGoToPoli: () -> Unit,
    onGoToRegistrations: () -> Unit,
    onGoToOfflineTickets: () -> Unit
) {
    val poliState by patientViewModel.poliState.collectAsState()
    val pendaftaranState by patientViewModel.pendaftaranState.collectAsState()

    LaunchedEffect(Unit) {
        patientViewModel.loadPoli()
        patientViewModel.loadMyPendaftaran()
    }

    val poliCount = (poliState as? UiState.Success)?.data?.size ?: 0
    val activeQueue = (pendaftaranState as? UiState.Success)?.data
        ?.firstOrNull { it.statusAntrean == QueueStatus.MENUNGGU || it.statusAntrean == QueueStatus.DIPANGGIL }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Layanan Antrean Klinik MediQueue",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Daftar pemeriksaan lebih cepat tanpa perlu antre lama di loket.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(onClick = onGoToPoli, shape = RoundedCornerShape(12.dp)) {
                    Text("Daftar Pemeriksaan Sekarang")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Status Antrean Aktif Anda",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (activeQueue != null) {
                    Text(
                        text = activeQueue.nomorAntrean,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Poli: ${activeQueue.namaPoli ?: "-"}")
                    Text("Tanggal: ${activeQueue.tanggalKunjungan}")
                    Text("Status: ${activeQueue.statusAntrean.name}", fontWeight = FontWeight.Medium)
                } else {
                    Text(
                        text = "Belum ada antrean aktif saat ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Poli Tersedia", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$poliCount Poli", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
            Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Riwayat Saya", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    val total = (pendaftaranState as? UiState.Success)?.data?.size ?: 0
                    Text("$total Antrean", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onGoToRegistrations,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Lihat Antrean")
            }
            OutlinedButton(
                onClick = onGoToOfflineTickets,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Tiket Offline")
            }
        }
    }
}