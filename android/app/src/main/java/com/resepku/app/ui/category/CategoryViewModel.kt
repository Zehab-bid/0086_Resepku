package com.resepku.app.ui.category

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.resepku.app.data.local.TokenManager
import com.resepku.app.data.remote.dto.CategoryDto
import com.resepku.app.data.repository.CategoryRepository
import com.resepku.app.util.Resource
import com.resepku.app.util.Validator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State UI untuk fitur daftar & form kategori.
 */
data class CategoryUiState(
    val categories: List<CategoryDto> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDetailLoading: Boolean = false,
    val error: String? = null,
    val formError: String? = null,
    val actionMessage: String? = null,
    val selectedCategory: CategoryDto? = null,
    val isFormSuccess: Boolean = false
)

/**
 * CategoryViewModel — mengelola state daftar, pencarian (debounce),
 * serta form tambah/ubah dan aksi hapus kategori.
 */
class CategoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CategoryRepository(TokenManager(application))

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadCategories()
    }

    /** Muat daftar kategori dari API */
    fun loadCategories(searchQuery: String = _uiState.value.query) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getCategories(searchQuery)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(categories = result.data, isLoading = false) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    /** Ubah query pencarian dengan debounce ~400 ms */
    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadCategories(newQuery)
        }
    }

    /** Muat detail 1 kategori untuk mode ubah */
    fun loadCategory(id: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isDetailLoading = true, formError = null, selectedCategory = null)
            }
            when (val result = repository.getCategory(id)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(isDetailLoading = false, selectedCategory = result.data)
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isDetailLoading = false, formError = result.message)
                    }
                }
                is Resource.Loading -> {}
            }
        }
    }

    /** Simpan kategori (tambah jika id == null, ubah jika id != null) */
    fun saveCategory(id: Int?, nama: String, deskripsi: String) {
        val namaError = Validator.validateCategoryNama(nama)
        val descError = Validator.validateCategoryDeskripsi(deskripsi)
        if (namaError != null || descError != null) {
            _uiState.update { it.copy(formError = namaError ?: descError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formError = null, isFormSuccess = false) }
            val result = if (id == null) {
                repository.createCategory(nama, deskripsi)
            } else {
                repository.updateCategory(id, nama, deskripsi)
            }

            when (result) {
                is Resource.Success -> {
                    val successText = if (id == null) {
                        "Kategori berhasil ditambahkan"
                    } else {
                        "Kategori berhasil diperbarui"
                    }
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isFormSuccess = true,
                            actionMessage = successText
                        )
                    }
                    loadCategories()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSaving = false, formError = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    /** Hapus kategori (khusus admin) */
    fun deleteCategory(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = repository.deleteCategory(id)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, actionMessage = "Kategori berhasil dihapus")
                    }
                    loadCategories()
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, actionMessage = result.message)
                    }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }

    fun resetFormState() {
        _uiState.update {
            it.copy(
                isSaving = false,
                isDetailLoading = false,
                formError = null,
                selectedCategory = null,
                isFormSuccess = false
            )
        }
    }
}
