package com.resepku.app.ui.collection

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.resepku.app.data.local.TokenManager
import com.resepku.app.data.remote.dto.CollectionDetailDto
import com.resepku.app.data.remote.dto.CollectionDto
import com.resepku.app.data.repository.CollectionRepository
import com.resepku.app.util.Resource
import com.resepku.app.util.Validator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollectionUiState(
    val collections: List<CollectionDto> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = false,
    val isDetailLoading: Boolean = false,
    val isSaving: Boolean = false,
    val selectedDetail: CollectionDetailDto? = null,
    val error: String? = null,
    val detailError: String? = null,
    val formError: String? = null,
    val actionMessage: String? = null,
    val isFormSuccess: Boolean = false
)

/**
 * CollectionViewModel — mengelola daftar koleksi (debounce 400 ms),
 * detail koleksi, form tambah/ubah, serta aksi tambah/keluarkan resep.
 */
class CollectionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CollectionRepository(TokenManager(application))

    private val _uiState = MutableStateFlow(CollectionUiState())
    val uiState: StateFlow<CollectionUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun loadCollections(searchQuery: String = _uiState.value.query) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val res = repository.getCollections(searchQuery)) {
                is Resource.Success -> _uiState.update { it.copy(collections = res.data, isLoading = false) }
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
            loadCollections(newQuery)
        }
    }

    fun loadCollectionDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDetailLoading = true, detailError = null, selectedDetail = null) }
            when (val res = repository.getCollectionDetail(id)) {
                is Resource.Success -> _uiState.update { it.copy(isDetailLoading = false, selectedDetail = res.data) }
                is Resource.Error   -> _uiState.update { it.copy(isDetailLoading = false, detailError = res.message) }
                is Resource.Loading -> {}
            }
        }
    }

    fun saveCollection(id: Int?, nama: String, deskripsi: String) {
        val firstError = listOfNotNull(
            Validator.validateCollectionNama(nama),
            Validator.validateCollectionDeskripsi(deskripsi)
        ).firstOrNull()

        if (firstError != null) {
            _uiState.update { it.copy(formError = firstError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formError = null, isFormSuccess = false) }
            val res = if (id == null) {
                repository.createCollection(nama, deskripsi)
            } else {
                repository.updateCollection(id, nama, deskripsi)
            }

            when (res) {
                is Resource.Success -> {
                    val msg = if (id == null) "Koleksi berhasil ditambahkan" else "Koleksi berhasil diperbarui"
                    _uiState.update { it.copy(isSaving = false, isFormSuccess = true, actionMessage = msg) }
                    loadCollections()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSaving = false, formError = res.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun deleteCollection(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val res = repository.deleteCollection(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, actionMessage = "Koleksi berhasil dihapus") }
                    loadCollections()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, actionMessage = res.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun addRecipeToCollection(collectionId: Int, recipeId: Int, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val res = repository.addRecipeToCollection(collectionId, recipeId)) {
                is Resource.Success -> {
                    loadCollections()
                    onDone(res.data)
                }
                is Resource.Error -> onDone(res.message)
                is Resource.Loading -> {}
            }
        }
    }

    fun removeRecipeFromCollection(collectionId: Int, recipeId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDetailLoading = true) }
            when (val res = repository.removeRecipeFromCollection(collectionId, recipeId)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(actionMessage = "Resep dikeluarkan dari koleksi") }
                    loadCollectionDetail(collectionId)
                    loadCollections()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isDetailLoading = false, actionMessage = res.message) }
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
