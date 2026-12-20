package com.resepku.app.data.repository

import com.resepku.app.data.local.TokenManager
import com.resepku.app.data.remote.RetrofitClient
import com.resepku.app.data.remote.dto.AdminCreateUserRequest
import com.resepku.app.data.remote.dto.AdminUpdateUserRequest
import com.resepku.app.data.remote.dto.AdminUserDto
import com.resepku.app.util.ApiErrorParser
import com.resepku.app.util.Resource

/**
 * UserRepository — mengelola operasi CRUDS pengguna oleh Admin.
 */
class UserRepository(tokenManager: TokenManager) {

    private val api = RetrofitClient.buildAuthClient(tokenManager)

    suspend fun getUsers(query: String? = null): Resource<List<AdminUserDto>> {
        return try {
            val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }
            val response = api.getUsers(cleanQuery)
            if (response.isSuccessful) {
                Resource.Success(response.body()?.data ?: emptyList())
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memuat daftar pengguna"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun createUser(
        nama: String,
        email: String,
        password: String,
        role: String
    ): Resource<AdminUserDto> {
        return try {
            val body = AdminCreateUserRequest(
                nama = nama.trim(),
                email = email.trim(),
                password = password,
                role = role.trim().lowercase()
            )
            val response = api.createUser(body)
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error("Gagal menambahkan pengguna")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal menambahkan pengguna"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun updateUser(id: Int, nama: String, role: String): Resource<AdminUserDto> {
        return try {
            val body = AdminUpdateUserRequest(
                nama = nama.trim(),
                role = role.trim().lowercase()
            )
            val response = api.updateUser(id, body)
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error("Gagal memperbarui pengguna")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memperbarui pengguna"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    suspend fun deleteUser(id: Int): Resource<Unit> {
        return try {
            val response = api.deleteUser(id)
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal menghapus pengguna"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }
}
