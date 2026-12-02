package com.resepku.app.data.repository

import com.resepku.app.data.local.TokenManager
import com.resepku.app.data.remote.RetrofitClient
import com.resepku.app.data.remote.dto.CategoryDto
import com.resepku.app.data.remote.dto.CategoryRequest
import com.resepku.app.util.ApiErrorParser
import com.resepku.app.util.Resource

/**
 * CategoryRepository — mengelola operasi CRUDS kategori ke REST API.
 */
class CategoryRepository(tokenManager: TokenManager) {

    private val api = RetrofitClient.buildAuthClient(tokenManager)

    /** Ambil daftar kategori dengan query pencarian opsional */
    suspend fun getCategories(query: String? = null): Resource<List<CategoryDto>> {
        return try {
            val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }
            val response = api.getCategories(cleanQuery)
            if (response.isSuccessful) {
                Resource.Success(response.body()?.data ?: emptyList())
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memuat kategori"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    /** Ambil detail 1 kategori berdasarkan ID */
    suspend fun getCategory(id: Int): Resource<CategoryDto> {
        return try {
            val response = api.getCategory(id)
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error("Kategori tidak ditemukan")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memuat detail kategori"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    /** Tambah kategori baru (khusus admin) */
    suspend fun createCategory(nama: String, deskripsi: String?): Resource<CategoryDto> {
        return try {
            val cleanDesc = deskripsi?.trim()?.takeIf { it.isNotEmpty() }
            val response = api.createCategory(CategoryRequest(nama.trim(), cleanDesc))
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error("Gagal menambahkan kategori")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal menambahkan kategori"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    /** Perbarui kategori (khusus admin) */
    suspend fun updateCategory(id: Int, nama: String, deskripsi: String?): Resource<CategoryDto> {
        return try {
            val cleanDesc = deskripsi?.trim()?.takeIf { it.isNotEmpty() }
            val response = api.updateCategory(id, CategoryRequest(nama.trim(), cleanDesc))
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error("Gagal memperbarui kategori")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memperbarui kategori"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    /** Hapus kategori (khusus admin) */
    suspend fun deleteCategory(id: Int): Resource<Unit> {
        return try {
            val response = api.deleteCategory(id)
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal menghapus kategori"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }
}
