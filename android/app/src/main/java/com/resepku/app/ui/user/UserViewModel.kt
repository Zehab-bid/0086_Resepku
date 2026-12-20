package com.resepku.app.ui.user

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.resepku.app.data.local.TokenManager
import com.resepku.app.data.remote.dto.AdminUserDto
import com.resepku.app.data.repository.UserRepository
import com.resepku.app.util.Resource
import com.resepku.app.util.Validator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserUiState(
    val users: List<AdminUserDto> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val formError: String? = null,
    val actionMessage: String? = null,
    val isFormSuccess: Boolean = false
)

/**
 * UserViewModel — mengelola daftar pengguna (debounce 400 ms),
 * tambah, ubah (nama & role), dan hapus pengguna oleh Admin.
 */
class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserRepository(TokenManager(application))

    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun loadUsers(searchQuery: String = _uiState.value.query) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val res = repository.getUsers(searchQuery)) {
                is Resource.Success -> _uiState.update { it.copy(users = res.data, isLoading = false) }
                is Resource.Error   -> _uiState.update { it.copy(isLoading = false, error = res.message) }
                is Resource.Loading -> {}
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadUsers(newQuery)
        }
    }

    fun createUser(nama: String, email: String, password: String, role: String) {
        val firstError = when {
            !Validator.isValidNama(nama)         -> "Nama minimal 2 karakter"
            !Validator.isValidEmail(email)       -> "Format email tidak valid"
            !Validator.isValidPassword(password) -> "Password minimal 8 karakter"
            else                                 -> Validator.validateUserRole(role)
        }
        if (firstError != null) {
            _uiState.update { it.copy(formError = firstError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formError = null, isFormSuccess = false) }
            when (val res = repository.createUser(nama, email, password, role)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isFormSuccess = true,
                            actionMessage = "Pengguna berhasil ditambahkan"
                        )
                    }
                    loadUsers()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSaving = false, formError = res.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun updateUser(id: Int, nama: String, role: String) {
        val firstError = when {
            !Validator.isValidNama(nama) -> "Nama minimal 2 karakter"
            else                         -> Validator.validateUserRole(role)
        }
        if (firstError != null) {
            _uiState.update { it.copy(formError = firstError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formError = null, isFormSuccess = false) }
            when (val res = repository.updateUser(id, nama, role)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isFormSuccess = true,
                            actionMessage = "Pengguna berhasil diperbarui"
                        )
                    }
                    loadUsers()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSaving = false, formError = res.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun deleteUser(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val res = repository.deleteUser(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, actionMessage = "Pengguna berhasil dihapus") }
                    loadUsers()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, actionMessage = res.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }

    fun resetFormState() {
        _uiState.update { it.copy(isSaving = false, formError = null, isFormSuccess = false) }
    }
}
