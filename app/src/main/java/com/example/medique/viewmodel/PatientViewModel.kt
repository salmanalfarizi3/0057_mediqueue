package com.example.medique.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.medique.data.model.PendaftaranDto
import com.example.medique.data.model.PendaftaranRequest
import com.example.medique.data.model.PoliDto
import com.example.medique.data.remote.RetrofitClient
import com.example.medique.data.repository.MediQueueRepository
import com.example.medique.utils.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PatientViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MediQueueRepository(
        apiService = RetrofitClient.getApiService(application)
    )

    private val _poliState = MutableStateFlow<UiState<List<PoliDto>>>(UiState.Idle)
    val poliState: StateFlow<UiState<List<PoliDto>>> = _poliState.asStateFlow()

    private val _pendaftaranState = MutableStateFlow<UiState<List<PendaftaranDto>>>(UiState.Idle)
    val pendaftaranState: StateFlow<UiState<List<PendaftaranDto>>> = _pendaftaranState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    fun loadPoli(search: String = "") {
        viewModelScope.launch {
            _poliState.value = UiState.Loading
            val result = repository.getAllPoli(search)
            _poliState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat layanan poli") }
            )
        }
    }

    fun loadMyPendaftaran(search: String = "") {
        viewModelScope.launch {
            _pendaftaranState.value = UiState.Loading
            val result = repository.getAllPendaftaran(search)
            _pendaftaranState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat riwayat pendaftaran") }
            )
        }
    }

    fun daftarPemeriksaan(poliId: Int, tanggalKunjungan: String, keluhan: String) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.createPendaftaran(
                PendaftaranRequest(
                    poliId = poliId,
                    tanggalKunjungan = tanggalKunjungan.trim(),
                    keluhan = keluhan.trim()
                )
            )
            result.onSuccess { created ->
                _actionState.value = UiState.Success(
                    "Berhasil daftar! Nomor antrean Anda: ${created.nomorAntrean}"
                )
                loadPoli()
                loadMyPendaftaran()
            }.onFailure { err ->
                _actionState.value = UiState.Error(err.message ?: "Gagal mendaftar pemeriksaan")
            }
        }
    }

    fun updateKeluhan(pendaftaranId: Int, keluhanBaru: String) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.updateKeluhan(pendaftaranId, keluhanBaru)
            result.onSuccess {
                _actionState.value = UiState.Success("Catatan keluhan berhasil diperbarui")
                loadMyPendaftaran()
            }.onFailure { err ->
                _actionState.value = UiState.Error(err.message ?: "Gagal memperbarui keluhan")
            }
        }
    }

    fun batalkanPendaftaran(pendaftaranId: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.deletePendaftaran(pendaftaranId)
            result.onSuccess { msg ->
                _actionState.value = UiState.Success(msg)
                loadPoli()
                loadMyPendaftaran()
            }.onFailure { err ->
                _actionState.value = UiState.Error(err.message ?: "Gagal membatalkan antrean")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = UiState.Idle
    }
}