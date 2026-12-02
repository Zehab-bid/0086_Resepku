package com.resepku.app.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.resepku.app.data.local.TokenManager
import com.resepku.app.data.repository.AuthRepository
import com.resepku.app.util.RegisterError
import com.resepku.app.util.Resource
import com.resepku.app.util.Validator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ===== State untuk seluruh layar auth =====
sealed class AuthUiState {
    data object Idle    : AuthUiState()
    data object Loading : AuthUiState()
    data class  Success(val message: String) : AuthUiState()
    data class  Error(val message: String)   : AuthUiState()
}

/**
 * AuthViewModel — mengelola state autentikasi, profil sesi, dan status peran.
 * Menjadi satu sumber terpusat untuk status login, isAdmin, dan userId di UI.
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val repository   = AuthRepository(tokenManager)

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Status sesi reaktif: null = masih membaca DataStore, true/false = status login
    val isLoggedInState: StateFlow<Boolean?> = tokenManager.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    suspend fun isLoggedIn(): Boolean {
        return tokenManager.accessToken.first() != null
    }

    // Satu jalur terpusat untuk mengecek peran admin di seluruh UI
    val isAdmin: StateFlow<Boolean> = tokenManager.isAdmin
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val currentUserId: StateFlow<Int?> = tokenManager.userId
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val namaUser  = tokenManager.namaUser
    val emailUser = tokenManager.emailUser
    val role      = tokenManager.role

    /** Sinkronkan data profil dari /auth/me bila belum lengkap di DataStore */
    fun syncProfileIfNeeded() {
        viewModelScope.launch {
            val uid = tokenManager.userId.first()
            val email = tokenManager.emailUser.first()
            if (uid == null || email.isNullOrBlank()) {
                repository.fetchMe()
            }
        }
    }

    // ===== Login =====
    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Email dan password tidak boleh kosong")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = repository.login(email.trim(), password)) {
                is Resource.Success -> _uiState.value = AuthUiState.Success("Login berhasil")
                is Resource.Error   -> _uiState.value = AuthUiState.Error(result.message)
                is Resource.Loading -> {}
            }
        }
    }

    // ===== Register =====
    fun register(nama: String, email: String, password: String, confirm: String) {
        val error: RegisterError? = Validator.validateRegisterForm(nama, email, password, confirm)
        if (error != null) {
            _uiState.value = AuthUiState.Error(error.message)
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = repository.register(nama.trim(), email.trim(), password)) {
                is Resource.Success -> _uiState.value = AuthUiState.Success("Registrasi berhasil! Silakan login.")
                is Resource.Error   -> _uiState.value = AuthUiState.Error(result.message)
                is Resource.Loading -> {}
            }
        }
    }

    // ===== Logout =====
    fun logout() {
        viewModelScope.launch {
            val refreshToken = tokenManager.refreshToken.first() ?: ""
            repository.logout(refreshToken)
            _uiState.value = AuthUiState.Idle
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
