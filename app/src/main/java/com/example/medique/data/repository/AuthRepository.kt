package com.example.medique.data.repository

import com.example.medique.data.local.TokenStorage
import com.example.medique.data.model.ApiResponse
import com.example.medique.data.model.AuthResponse
import com.example.medique.data.model.LoginRequest
import com.example.medique.data.model.RegisterRequest
import com.example.medique.data.model.UserDto
import com.example.medique.data.remote.MediQueueApiService
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class AuthRepository(
    private val apiService: MediQueueApiService,
    private val tokenStorage: TokenStorage,
    private val gson: Gson = Gson()
) {
    val sessionFlow: Flow<Pair<String?, String?>> =
        combine(tokenStorage.accessTokenFlow, tokenStorage.userRoleFlow) { token, role ->
            token to role
        }

    suspend fun register(request: RegisterRequest): Result<UserDto> {
        return safeApiCall { apiService.register(request) }
    }

    suspend fun login(email: String, password: String): Result<AuthResponse> {
        val result = safeApiCall { apiService.login(LoginRequest(email.trim(), password)) }
        result.onSuccess { auth ->
            tokenStorage.saveSession(
                accessToken = auth.accessToken,
                refreshToken = auth.refreshToken,
                role = auth.user.role.name
            )
        }
        return result
    }

    suspend fun getMyProfile(): Result<UserDto> {
        return safeApiCall { apiService.getMyProfile() }
    }

    suspend fun logout(): Result<Unit> {
        return try {
            apiService.logout()
            Result.success(Unit)
        } catch (_: Exception) {
            // Tetap anggap berhasil di sisi klien agar pengguna bisa keluar
            Result.success(Unit)
        } finally {
            tokenStorage.clearSession()
        }
    }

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
                    Result.failure(Exception(body?.message ?: "Respons server kosong"))
                }
            } else {
                val errorJson = response.errorBody()?.string()
                val parsedError = runCatching {
                    gson.fromJson(errorJson, ApiResponse::class.java)?.message
                }.getOrNull()
                Result.failure(Exception(parsedError ?: "Permintaan gagal (${response.code()})"))
            }
        } catch (_: SocketTimeoutException) {
            Result.failure(Exception("Koneksi ke server timeout (maksimal 15 detik)"))
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan tidak terduga"))
        }
    }
}