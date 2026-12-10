package com.resepku.app.data.repository

import com.resepku.app.data.local.TokenManager
import com.resepku.app.data.remote.RetrofitClient
import com.resepku.app.data.remote.dto.RecipeDto
import com.resepku.app.data.remote.dto.RecipeRequest
import com.resepku.app.util.ApiErrorParser
import com.resepku.app.util.Resource
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

/**
 * RecipeRepository — mengelola operasi CRUDS resep ke REST API.
 */
class RecipeRepository(tokenManager: TokenManager) {

    private val api = RetrofitClient.buildAuthClient(tokenManager)

    /** Ambil daftar resep dengan filter pencarian, kategori, dan milik sendiri */
    suspend fun getRecipes(
        query: String? = null,
        categoryId: Int? = null,
        mine: Boolean = false
    ): Resource<List<RecipeDto>> {
        return try {
            val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }
            val mineParam = if (mine) true else null
            val response = api.getRecipes(cleanQuery, categoryId, mineParam)
            if (response.isSuccessful) {
                Resource.Success(response.body()?.data ?: emptyList())
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memuat daftar resep"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    /** Ambil detail 1 resep berdasarkan ID */
    suspend fun getRecipe(id: Int): Resource<RecipeDto> {
        return try {
            val response = api.getRecipe(id)
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error("Resep tidak ditemukan")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memuat detail resep"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    /** Tambah resep baru */
    suspend fun createRecipe(request: RecipeRequest): Resource<RecipeDto> {
        return try {
            val response = api.createRecipe(request)
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error("Gagal menambahkan resep")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal menambahkan resep"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    /** Ubah resep milik sendiri */
    suspend fun updateRecipe(id: Int, request: RecipeRequest): Resource<RecipeDto> {
        return try {
            val response = api.updateRecipe(id, request)
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error("Gagal memperbarui resep")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memperbarui resep"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    /** Hapus resep (pemilik atau admin) */
    suspend fun deleteRecipe(id: Int): Resource<Unit> {
        return try {
            val response = api.deleteRecipe(id)
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal menghapus resep"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    /** Unggah foto resep ke POST /upload */
    suspend fun uploadPhoto(file: File): Resource<String> {
        return try {
            val mimeType = if (file.name.endsWith(".png", ignoreCase = true)) {
                "image/png"
            } else {
                "image/jpeg"
            }
            val requestBody = file.asRequestBody(mimeType.toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("foto", file.name, requestBody)
            val response = api.uploadPhoto(part)
            if (response.isSuccessful) {
                val fotoUrl = response.body()?.data?.fotoUrl
                if (!fotoUrl.isNullOrBlank()) Resource.Success(fotoUrl)
                else Resource.Error("URL foto tidak valid dari server")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal mengunggah foto"))
            }
        } catch (e: Exception) {
            Resource.Error("Gagal mengunggah foto: ${e.localizedMessage}")
        }
    }
}
