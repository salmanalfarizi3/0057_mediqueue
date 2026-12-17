package com.example.medique.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.medique.data.local.TokenStorage
import com.example.medique.data.model.AuthResponse
import com.example.medique.data.model.RegisterRequest
import com.example.medique.data.model.UserDto
import com.example.medique.data.remote.RetrofitClient
import com.example.medique.data.repository.AuthRepository
import com.example.medique.utils.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository(
        apiService = RetrofitClient.getApiService(application),
        tokenStorage = TokenStorage(application)
    )

    val sessionState: StateFlow<Pair<String?, String?>> = repository.sessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null to null)

    private val _registerState = MutableStateFlow<UiState<UserDto>>(UiState.Idle)
    val registerState: StateFlow<UiState<UserDto>> = _registerState.asStateFlow()

    private val _loginState = MutableStateFlow<UiState<AuthResponse>>(UiState.Idle)
    val loginState: StateFlow<UiState<AuthResponse>> = _loginState.asStateFlow()

    private val _profileState = MutableStateFlow<UiState<UserDto>>(UiState.Idle)
    val profileState: StateFlow<UiState<UserDto>> = _profileState.asStateFlow()

    private val _logoutSuccess = MutableStateFlow(false)
    val logoutSuccess: StateFlow<Boolean> = _logoutSuccess.asStateFlow()

    fun register(
        nik: String,
        namaLengkap: String,
        email: String,
        password: String,
        noTelepon: String,
        alamat: String
    ) {
        viewModelScope.launch {
            _registerState.value = UiState.Loading
            val request = RegisterRequest(
                nik = nik.trim(),
                namaLengkap = namaLengkap.trim(),
                email = email.trim(),
                password = password,
                noTelepon = noTelepon.trim(),
                alamat = alamat.trim()
            )
            val result = repository.register(request)
            _registerState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Registrasi gagal") }
            )
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = UiState.Loading
            val result = repository.login(email, password)
            _loginState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Login gagal") }
            )
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            _profileState.value = UiState.Loading
            val result = repository.getMyProfile()
            _profileState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Gagal memuat profil") }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _loginState.value = UiState.Idle
            _profileState.value = UiState.Idle
            _logoutSuccess.value = true
        }
    }

    fun resetRegisterState() {
        _registerState.value = UiState.Idle
    }

    fun resetLoginState() {
        _loginState.value = UiState.Idle
    }

    fun resetLogoutFlag() {
        _logoutSuccess.value = false
    }
}