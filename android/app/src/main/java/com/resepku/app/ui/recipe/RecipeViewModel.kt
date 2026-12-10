package com.resepku.app.ui.recipe

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.resepku.app.data.local.TokenManager
import com.resepku.app.data.remote.dto.CategoryDto
import com.resepku.app.data.remote.dto.RecipeDto
import com.resepku.app.data.remote.dto.RecipeRequest
import com.resepku.app.data.repository.CategoryRepository
import com.resepku.app.data.repository.RecipeRepository
import com.resepku.app.util.Resource
import com.resepku.app.util.Validator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

/**
 * State UI untuk eksplorasi, detail, dan form resep.
 */
data class RecipeUiState(
    val recipes: List<RecipeDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val query: String = "",
    val selectedCategoryId: Int? = null,
    val onlyMine: Boolean = false,
    val isLoading: Boolean = false,
    val isDetailLoading: Boolean = false,
    val isSaving: Boolean = false,
    val selectedRecipe: RecipeDto? = null,
    val error: String? = null,
    val detailError: String? = null,
    val formError: String? = null,
    val actionMessage: String? = null,
    val isFormSuccess: Boolean = false,
    val isDeleteSuccess: Boolean = false
)

/**
 * RecipeViewModel — mengelola daftar resep (pencarian debounce 400 ms & filter),
 * detail resep, serta form tambah/ubah dan aksi hapus resep.
 */
class RecipeViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val recipeRepository = RecipeRepository(tokenManager)
    private val categoryRepository = CategoryRepository(tokenManager)

    private val _uiState = MutableStateFlow(RecipeUiState())
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    /** Muat kategori (untuk filter & dropdown) dan daftar resep */
    fun loadInitial() {
        loadCategories()
        loadRecipes()
    }

    fun loadCategories() {
        viewModelScope.launch {
            val res = categoryRepository.getCategories()
            if (res is Resource.Success) {
                _uiState.update { it.copy(categories = res.data) }
            }
        }
    }

    fun loadRecipes() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val res = recipeRepository.getRecipes(state.query, state.selectedCategoryId, state.onlyMine)) {
                is Resource.Success -> _uiState.update { it.copy(recipes = res.data, isLoading = false) }
                is Resource.Error   -> _uiState.update { it.copy(isLoading = false, error = res.message) }
                is Resource.Loading -> {}
            }
        }
    }

    /** Pencarian dengan debounce ~400 ms */
    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadRecipes()
        }
    }

    fun selectAllFilter() {
        _uiState.update { it.copy(selectedCategoryId = null, onlyMine = false) }
        loadRecipes()
    }

    fun toggleMineFilter() {
        _uiState.update { it.copy(onlyMine = !it.onlyMine) }
        loadRecipes()
    }

    fun selectCategoryFilter(categoryId: Int) {
        _uiState.update { state ->
            val next = if (state.selectedCategoryId == categoryId) null else categoryId
            state.copy(selectedCategoryId = next)
        }
        loadRecipes()
    }

    /** Muat detail 1 resep berdasarkan ID */
    fun loadRecipeDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isDetailLoading = true, detailError = null, selectedRecipe = null)
            }
            when (val res = recipeRepository.getRecipe(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isDetailLoading = false, selectedRecipe = res.data) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isDetailLoading = false, detailError = res.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    /** Simpan resep (tambah jika id == null, ubah jika id != null) */
    fun saveRecipe(
        id: Int?,
        judul: String,
        categoryId: Int?,
        deskripsi: String,
        langkah: String,
        durasiText: String,
        porsiText: String,
        kesulitan: String,
        isPublic: Boolean,
        localPhotoFile: File? = null,
        existingFotoUrl: String? = null
    ) {
        val firstError = listOfNotNull(
            Validator.validateRecipeJudul(judul),
            Validator.validateRecipeCategory(categoryId),
            Validator.validatePositiveInt(durasiText, "Durasi"),
            Validator.validatePositiveInt(porsiText, "Porsi"),
            Validator.validateRecipeDifficulty(kesulitan)
        ).firstOrNull()

        if (firstError != null) {
            _uiState.update { it.copy(formError = firstError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formError = null, isFormSuccess = false) }

            var finalFotoUrl = existingFotoUrl
            var uploadWarning: String? = null

            if (localPhotoFile != null) {
                when (val uploadRes = recipeRepository.uploadPhoto(localPhotoFile)) {
                    is Resource.Success -> finalFotoUrl = uploadRes.data
                    is Resource.Error   -> uploadWarning = uploadRes.message
                    is Resource.Loading -> {}
                }
            }

            val request = RecipeRequest(
                judul = judul.trim(),
                categoryId = categoryId!!,
                deskripsi = deskripsi.trim().takeIf { it.isNotEmpty() },
                langkah = langkah.trim().takeIf { it.isNotEmpty() },
                durasiMenit = durasiText.trim().toInt(),
                porsi = porsiText.trim().toInt(),
                kesulitan = kesulitan.trim(),
                fotoUrl = finalFotoUrl,
                isPublic = isPublic
            )

            val result = if (id == null) {
                recipeRepository.createRecipe(request)
            } else {
                recipeRepository.updateRecipe(id, request)
            }

            when (result) {
                is Resource.Success -> {
                    val baseMsg = if (id == null) "Resep berhasil ditambahkan" else "Resep berhasil diperbarui"
                    val msg = if (uploadWarning != null) "$baseMsg ($uploadWarning)" else baseMsg
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isFormSuccess = true,
                            selectedRecipe = result.data,
                            actionMessage = msg
                        )
                    }
                    loadRecipes()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSaving = false, formError = result.message) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    /** Hapus resep (pemilik atau admin) */
    fun deleteRecipe(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDetailLoading = true, detailError = null, isDeleteSuccess = false) }
            when (val res = recipeRepository.deleteRecipe(id)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isDetailLoading = false,
                            isDeleteSuccess = true,
                            actionMessage = "Resep berhasil dihapus"
                        )
                    }
                    loadRecipes()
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

    fun resetDeleteState() {
        _uiState.update { it.copy(isDeleteSuccess = false) }
    }
}
