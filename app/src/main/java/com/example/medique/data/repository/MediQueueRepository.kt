package com.example.medique.data.repository

import com.example.medique.data.model.ApiResponse
import com.example.medique.data.model.PendaftaranDto
import com.example.medique.data.model.PendaftaranRequest
import com.example.medique.data.model.PoliDto
import com.example.medique.data.model.PoliRequest
import com.example.medique.data.model.QueueStatus
import com.example.medique.data.model.UpdatePendaftaranRequest
import com.example.medique.data.remote.MediQueueApiService
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class MediQueueRepository(
    private val apiService: MediQueueApiService,
    private val gson: Gson = Gson()
) {
    // ================= POLI =================

    suspend fun getAllPoli(search: String? = null): Result<List<PoliDto>> {
        val query = search?.trim()?.ifBlank { null }
        return safeApiCall { apiService.getAllPoli(query) }
    }

    suspend fun createPoli(request: PoliRequest): Result<PoliDto> {
        return safeApiCall { apiService.createPoli(request) }
    }

    suspend fun updatePoli(id: Int, request: PoliRequest): Result<PoliDto> {
        return safeApiCall { apiService.updatePoli(id, request) }
    }

    suspend fun deletePoli(id: Int): Result<String> {
        return safeUnitApiCall { apiService.deletePoli(id) }
    }

    // ================= PENDAFTARAN =================

    suspend fun createPendaftaran(request: PendaftaranRequest): Result<PendaftaranDto> {
        return safeApiCall { apiService.createPendaftaran(request) }
    }

    suspend fun getAllPendaftaran(search: String? = null): Result<List<PendaftaranDto>> {
        val query = search?.trim()?.ifBlank { null }
        return safeApiCall { apiService.getAllPendaftaran(query) }
    }

    suspend fun updateKeluhan(id: Int, keluhanBaru: String): Result<PendaftaranDto> {
        return safeApiCall {
            apiService.updatePendaftaran(id, UpdatePendaftaranRequest(keluhan = keluhanBaru.trim()))
        }
    }

    suspend fun updateStatusAntrean(id: Int, statusBaru: QueueStatus): Result<PendaftaranDto> {
        return safeApiCall {
            apiService.updatePendaftaran(id, UpdatePendaftaranRequest(statusAntrean = statusBaru))
        }
    }

    suspend fun deletePendaftaran(id: Int): Result<String> {
        return safeUnitApiCall { apiService.deletePendaftaran(id) }
    }

    // ================= HELPER ERROR HANDLING =================

    private suspend fun <T> safeApiCall(
        call: suspend () -> Response<ApiResponse<T>>
    ): Result<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success && body.data != null) {
                    Result.success(body.data)
                } else {
                    Result.failure(Exception(body?.message ?: "Data tidak tersedia"))
                }
            } else {
                Result.failure(Exception(extractErrorMessage(response)))
            }
        } catch (_: SocketTimeoutException) {
            Result.failure(Exception("Koneksi timeout (maksimal 15 detik)"))
        } catch (_: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan tidak terduga"))
        }
    }

    private suspend fun safeUnitApiCall(
        call: suspend () -> Response<ApiResponse<Unit>>
    ): Result<String> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    Result.success(body.message)
                } else {
                    Result.failure(Exception(body?.message ?: "Operasi gagal"))
                }
            } else {
                Result.failure(Exception(extractErrorMessage(response)))
            }
        } catch (_: SocketTimeoutException) {
            Result.failure(Exception("Koneksi timeout (maksimal 15 detik)"))
        } catch (_: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan tidak terduga"))
        }
    }

    private fun <T> extractErrorMessage(response: Response<ApiResponse<T>>): String {
        val errorJson = response.errorBody()?.string()
        val parsed = runCatching {
            gson.fromJson(errorJson, ApiResponse::class.java)?.message
        }.getOrNull()
        return parsed ?: "Permintaan gagal (${response.code()})"
    }
}