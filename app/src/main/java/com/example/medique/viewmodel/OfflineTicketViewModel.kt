package com.example.medique.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.medique.data.local.LocalTicketStorage
import com.example.medique.data.model.LocalTicketFile
import com.example.medique.data.model.PendaftaranDto
import com.example.medique.data.repository.LocalTicketRepository
import com.example.medique.utils.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OfflineTicketViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LocalTicketRepository(
        localTicketStorage = LocalTicketStorage(application)
    )

    private val _ticketsState = MutableStateFlow<UiState<List<LocalTicketFile>>>(UiState.Idle)
    val ticketsState: StateFlow<UiState<List<LocalTicketFile>>> = _ticketsState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    fun loadTickets(query: String = "") {
        viewModelScope.launch {
            _ticketsState.value = UiState.Loading
            try {
                val list = if (query.isBlank()) {
                    repository.getAllTickets()
                } else {
                    repository.searchTickets(query)
                }
                _ticketsState.value = UiState.Success(list)
            } catch (e: Exception) {
                _ticketsState.value = UiState.Error(e.message ?: "Gagal membaca tiket lokal")
            }
        }
    }

    fun saveFromPendaftaran(pendaftaran: PendaftaranDto) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val cleanNumber = pendaftaran.nomorAntrean.replace("-", "")
            val fileName = "tiket_${cleanNumber}.json"
            val ticket = LocalTicketFile(
                namaFile = fileName,
                pendaftaranId = pendaftaran.id,
                nomorAntrean = pendaftaran.nomorAntrean,
                namaPasien = pendaftaran.namaPasien ?: "Pasien",
                namaPoli = pendaftaran.namaPoli ?: "-",
                dokterJaga = pendaftaran.namaDokterJaga ?: "-",
                tanggalKunjungan = pendaftaran.tanggalKunjungan,
                jamOperasional = pendaftaran.jamOperasional ?: "-",
                catatanPribadi = pendaftaran.keluhan ?: ""
            )

            val result = repository.saveTicket(ticket)
            result.onSuccess { saved ->
                _actionState.value = UiState.Success("Tiket ${saved.namaFile} tersimpan offline")
                loadTickets()
            }.onFailure { err ->
                _actionState.value = UiState.Error(err.message ?: "Gagal menyimpan tiket offline")
            }
        }
    }

    fun updateNote(fileName: String, newNote: String) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.updatePersonalNote(fileName, newNote.trim())
            result.onSuccess {
                _actionState.value = UiState.Success("Catatan pribadi berhasil diperbarui")
                loadTickets()
            }.onFailure { err ->
                _actionState.value = UiState.Error(err.message ?: "Gagal memperbarui catatan")
            }
        }
    }

    fun deleteTicket(fileName: String) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.deleteTicket(fileName)
            result.onSuccess {
                _actionState.value = UiState.Success("Tiket $fileName berhasil dihapus")
                loadTickets()
            }.onFailure { err ->
                _actionState.value = UiState.Error(err.message ?: "Gagal menghapus tiket")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = UiState.Idle
    }
}