package com.resepku.app.data.repository

import com.resepku.app.data.local.TokenManager
import com.resepku.app.data.remote.RetrofitClient
import com.resepku.app.data.remote.dto.AddRecipeToCollectionRequest
import com.resepku.app.data.remote.dto.CollectionDetailDto
import com.resepku.app.data.remote.dto.CollectionDto
import com.resepku.app.data.remote.dto.CollectionRequest
import com.resepku.app.util.ApiErrorParser
import com.resepku.app.util.Resource

/**
 * CollectionRepository — mengelola operasi CRUDS koleksi dan resep di dalamnya.
 */
class CollectionRepository(tokenManager: TokenManager) {

    private val api = RetrofitClient.buildAuthClient(tokenManager)

    suspend fun getCollections(query: String? = null): Resource<List<CollectionDto>> {
        return try {
            val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }
            val response = api.getCollections(cleanQuery)
            if (response.isSuccessful) {
                Resource.Success(response.body()?.data ?: emptyList())
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memuat daftar koleksi"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun getCollectionDetail(id: Int): Resource<CollectionDetailDto> {
        return try {
            val response = api.getCollection(id)
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error("Koleksi tidak ditemukan")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memuat detail koleksi"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun createCollection(nama: String, deskripsi: String?): Resource<CollectionDto> {
        return try {
            val cleanDesc = deskripsi?.trim()?.takeIf { it.isNotEmpty() }
            val response = api.createCollection(CollectionRequest(nama.trim(), cleanDesc))
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error("Gagal menambahkan koleksi")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal menambahkan koleksi"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun updateCollection(id: Int, nama: String, deskripsi: String?): Resource<CollectionDto> {
        return try {
            val cleanDesc = deskripsi?.trim()?.takeIf { it.isNotEmpty() }
            val response = api.updateCollection(id, CollectionRequest(nama.trim(), cleanDesc))
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error("Gagal memperbarui koleksi")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memperbarui koleksi"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun deleteCollection(id: Int): Resource<Unit> {
        return try {
            val response = api.deleteCollection(id)
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal menghapus koleksi"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun addRecipeToCollection(collectionId: Int, recipeId: Int): Resource<String> {
        return try {
            val response = api.addRecipeToCollection(collectionId, AddRecipeToCollectionRequest(recipeId))
            if (response.isSuccessful) {
                Resource.Success(response.body()?.message ?: "Resep berhasil ditambahkan ke koleksi")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal menambahkan resep ke koleksi"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun removeRecipeFromCollection(collectionId: Int, recipeId: Int): Resource<Unit> {
        return try {
            val response = api.removeRecipeFromCollection(collectionId, recipeId)
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal mengeluarkan resep dari koleksi"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }
}
