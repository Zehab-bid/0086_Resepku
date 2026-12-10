package com.resepku.app.ui.recipe

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.resepku.app.data.local.TokenManager
import com.resepku.app.data.remote.dto.IngredientDto
import com.resepku.app.data.repository.IngredientRepository
import com.resepku.app.util.Resource
import com.resepku.app.util.Validator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IngredientUiState(
    val ingredients: List<IngredientDto> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val formError: String? = null,
    val actionMessage: String? = null,
    val isFormSuccess: Boolean = false
)

/**
 * IngredientViewModel — mengelola daftar, pencarian (debounce 400 ms),
 * tambah, ubah, dan hapus bahan untuk satu resep.
 */
class IngredientViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = IngredientRepository(TokenManager(application))

    private val _uiState = MutableStateFlow(IngredientUiState())
    val uiState: StateFlow<IngredientUiState> = _uiState.asStateFlow()

    private var currentRecipeId: Int = 0
    private var searchJob: Job? = null

    fun loadIngredients(recipeId: Int, searchQuery: String = _uiState.value.query) {
        currentRecipeId = recipeId
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val res = repository.getIngredients(recipeId, searchQuery)) {
                is Resource.Success -> _uiState.update { it.copy(ingredients = res.data, isLoading = false) }
                is Resource.Error   -> _uiState.update { it.copy(isLoading = false, error = res.message) }
                is Resource.Loading -> {}
            }
        }
    }

    /** Pencarian bahan dengan debounce ~400 ms */
    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            if (currentRecipeId > 0) {
                loadIngredients(currentRecipeId, newQuery)
            }
        }
    }

    fun saveIngredient(
        recipeId: Int,
        ingredientId: Int?,
        namaBahan: String,
        jumlah: String,
        satuan: String,
        catatan: String
    ) {
        val firstError = listOfNotNull(
            Validator.validateIngredientNama(namaBahan),
            Validator.validateIngredientShortField(jumlah, "Jumlah"),
            Validator.validateIngredientShortField(satuan, "Satuan"),
            Validator.validateIngredientCatatan(catatan)
        ).firstOrNull()

        if (firstError != null) {
            _uiState.update { it.copy(formError = firstError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formError = null, isFormSuccess = false) }
            val res = if (ingredientId == null) {
                repository.createIngredient(recipeId, namaBahan, jumlah, satuan, catatan)
            } else {
                repository.updateIngredient(ingredientId, namaBahan, jumlah, satuan, catatan)
            }

            when (res) {
                is Resource.Success -> {
                    val msg = if (ingredientId == null) "Bahan berhasil ditambahkan" else "Bahan berhasil diperbarui"
                    _uiState.update {
                        it.copy(isSaving = false, isFormSuccess = true, actionMessage = msg)
                    }
                    loadIngredients(recipeId)
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSaving = false, formError = res.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun deleteIngredient(recipeId: Int, ingredientId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val res = repository.deleteIngredient(ingredientId)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, actionMessage = "Bahan berhasil dihapus") }
                    loadIngredients(recipeId)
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
