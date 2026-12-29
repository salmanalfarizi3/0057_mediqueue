package com.example.medique.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.medique.data.model.PendaftaranDto
import com.example.medique.data.model.PoliDto
import com.example.medique.data.model.PoliRequest
import com.example.medique.data.model.QueueStatus
import com.example.medique.data.remote.RetrofitClient
import com.example.medique.data.repository.MediQueueRepository
import com.example.medique.utils.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MediQueueRepository(
        apiService = RetrofitClient.getApiService(application)
    )

    private val _poliState = MutableStateFlow<UiState<List<PoliDto>>>(UiState.Idle)
    val poliState: StateFlow<UiState<List<PoliDto>>> = _poliState.asStateFlow()

    private val _queueState = MutableStateFlow<UiState<List<PendaftaranDto>>>(UiState.Idle)
    val queueState: StateFlow<UiState<List<PendaftaranDto>>> = _queueState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    // ================= MANAJEMEN POLI (REQ-9 s.d. REQ-13) =================

    fun loadPoli(search: String = "") {
        viewModelScope.launch {
            _poliState.value = UiState.Loading
            val result = repository.getAllPoli(search)
            _poliState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat data poli") }
            )
        }
    }

    fun createPoli(
        kodePoli: String,
        namaPoli: String,
        dokterJaga: String,
        jamOperasional: String,
        kuotaHarian: Int
    ) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.createPoli(
                PoliRequest(
                    kodePoli = kodePoli.trim(),
                    namaPoli = namaPoli.trim(),
                    namaDokterJaga = dokterJaga.trim(),
                    jamOperasional = jamOperasional.trim(),
                    kuotaHarian = kuotaHarian
                )
            )
            result.onSuccess {
                _actionState.value = UiState.Success("Poli ${it.namaPoli} berhasil ditambahkan")
                loadPoli()
            }.onFailure { err ->
                _actionState.value = UiState.Error(err.message ?: "Gagal menambahkan poli")
            }
        }
    }

    fun updatePoli(
        id: Int,
        kodePoli: String,
        namaPoli: String,
        dokterJaga: String,
        jamOperasional: String,
        kuotaHarian: Int
    ) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.updatePoli(
                id,
                PoliRequest(
                    kodePoli = kodePoli.trim(),
                    namaPoli = namaPoli.trim(),
                    namaDokterJaga = dokterJaga.trim(),
                    jamOperasional = jamOperasional.trim(),
                    kuotaHarian = kuotaHarian
                )
            )
            result.onSuccess {
                _actionState.value = UiState.Success("Data ${it.namaPoli} berhasil diperbarui")
                loadPoli()
            }.onFailure { err ->
                _actionState.value = UiState.Error(err.message ?: "Gagal memperbarui poli")
            }
        }
    }

    fun deletePoli(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.deletePoli(id)
            result.onSuccess { msg ->
                _actionState.value = UiState.Success(msg)
                loadPoli()
            }.onFailure { err ->
                _actionState.value = UiState.Error(err.message ?: "Gagal menghapus poli")
            }
        }
    }

    // ================= MANAJEMEN ANTREAN ADMIN (REQ-19 s.d. REQ-22) =================

    fun loadAllQueues(search: String = "") {
        viewModelScope.launch {
            _queueState.value = UiState.Loading
            val result = repository.getAllPendaftaran(search)
            _queueState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat antrean") }
            )
        }
    }

    fun updateQueueStatus(id: Int, statusBaru: QueueStatus) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.updateStatusAntrean(id, statusBaru)
            result.onSuccess {
                _actionState.value = UiState.Success("Status ${it.nomorAntrean} diubah ke ${it.statusAntrean.name}")
                loadAllQueues()
                loadPoli()
            }.onFailure { err ->
                _actionState.value = UiState.Error(err.message ?: "Gagal memperbarui status")
            }
        }
    }

    fun deleteQueue(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.deletePendaftaran(id)
            result.onSuccess { msg ->
                _actionState.value = UiState.Success(msg)
                loadAllQueues()
                loadPoli()
            }.onFailure { err ->
                _actionState.value = UiState.Error(err.message ?: "Gagal menghapus antrean")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = UiState.Idle
    }
}