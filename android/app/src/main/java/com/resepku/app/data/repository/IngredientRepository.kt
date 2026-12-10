package com.resepku.app.data.repository

import com.resepku.app.data.local.TokenManager
import com.resepku.app.data.remote.RetrofitClient
import com.resepku.app.data.remote.dto.IngredientDto
import com.resepku.app.data.remote.dto.IngredientRequest
import com.resepku.app.util.ApiErrorParser
import com.resepku.app.util.Resource

/**
 * IngredientRepository — mengelola operasi CRUDS bahan resep ke REST API.
 */
class IngredientRepository(tokenManager: TokenManager) {

    private val api = RetrofitClient.buildAuthClient(tokenManager)

    suspend fun getIngredients(recipeId: Int, query: String? = null): Resource<List<IngredientDto>> {
        return try {
            val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }
            val response = api.getIngredients(recipeId, cleanQuery)
            if (response.isSuccessful) {
                Resource.Success(response.body()?.data ?: emptyList())
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memuat daftar bahan"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun createIngredient(
        recipeId: Int,
        namaBahan: String,
        jumlah: String?,
        satuan: String?,
        catatan: String?
    ): Resource<IngredientDto> {
        return try {
            val body = IngredientRequest(
                namaBahan = namaBahan.trim(),
                jumlah = jumlah?.trim()?.takeIf { it.isNotEmpty() },
                satuan = satuan?.trim()?.takeIf { it.isNotEmpty() },
                catatan = catatan?.trim()?.takeIf { it.isNotEmpty() }
            )
            val response = api.createIngredient(recipeId, body)
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error("Gagal menambahkan bahan")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal menambahkan bahan"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun updateIngredient(
        id: Int,
        namaBahan: String,
        jumlah: String?,
        satuan: String?,
        catatan: String?
    ): Resource<IngredientDto> {
        return try {
            val body = IngredientRequest(
                namaBahan = namaBahan.trim(),
                jumlah = jumlah?.trim()?.takeIf { it.isNotEmpty() },
                satuan = satuan?.trim()?.takeIf { it.isNotEmpty() },
                catatan = catatan?.trim()?.takeIf { it.isNotEmpty() }
            )
            val response = api.updateIngredient(id, body)
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error("Gagal memperbarui bahan")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memperbarui bahan"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun deleteIngredient(id: Int): Resource<Unit> {
        return try {
            val response = api.deleteIngredient(id)
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal menghapus bahan"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }
}
