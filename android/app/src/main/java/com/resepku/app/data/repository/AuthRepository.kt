package com.resepku.app.data.repository

import com.resepku.app.data.local.TokenManager
import com.resepku.app.data.remote.RetrofitClient
import com.resepku.app.data.remote.dto.*
import com.resepku.app.util.ApiErrorParser
import com.resepku.app.util.Resource

/**
 * AuthRepository — lapisan antara ViewModel dan sumber data (network).
 *
 * Bertanggung jawab untuk:
 * - Memanggil API autentikasi
 * - Menyimpan/menghapus token via TokenManager
 * - Membungkus hasil dalam Resource<T>
 */
class AuthRepository(private val tokenManager: TokenManager) {

    // Client tanpa auth (untuk login & register)
    private val baseApi = RetrofitClient.create(RetrofitClient.buildBaseClient())

    // Client dengan auth (untuk endpoint terproteksi)
    private val authApi = RetrofitClient.buildAuthClient(tokenManager)

    /** Login: panggil API, simpan token dan info user jika berhasil */
    suspend fun login(email: String, password: String): Resource<LoginResponseData> {
        return try {
            val response = baseApi.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) {
                    tokenManager.saveLoginData(
                        accessToken  = data.accessToken,
                        refreshToken = data.refreshToken,
                        role         = data.user.role,
                        nama         = data.user.nama,
                        userId       = data.user.id,
                        email        = data.user.email
                    )
                    Resource.Success(data)
                } else {
                    Resource.Error(response.body()?.message ?: "Login gagal")
                }
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Login gagal"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    /** Register: kirim data user baru */
    suspend fun register(nama: String, email: String, password: String): Resource<UserDto> {
        return try {
            val response = baseApi.register(RegisterRequest(nama, email, password))
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Resource.Success(data)
                else Resource.Error(response.body()?.message ?: "Registrasi gagal")
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Registrasi gagal"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    /** Ambil profil terkini dari server dan sinkronkan ke DataStore */
    suspend fun fetchMe(): Resource<MeResponseData> {
        return try {
            val response = authApi.getMe()
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) {
                    tokenManager.saveUserProfile(
                        userId = data.id,
                        nama   = data.nama,
                        email  = data.email,
                        role   = data.role
                    )
                    Resource.Success(data)
                } else {
                    Resource.Error(response.body()?.message ?: "Gagal memuat profil")
                }
            } else {
                Resource.Error(ApiErrorParser.parse(response, "Gagal memuat profil"))
            }
        } catch (e: Exception) {
            Resource.Error("Tidak bisa terhubung ke server: ${e.localizedMessage}")
        }
    }

    /** Logout: hapus refresh token dari server + hapus lokal */
    suspend fun logout(refreshToken: String): Resource<Unit> {
        return try {
            if (refreshToken.isNotBlank()) {
                authApi.logout(LogoutRequest(refreshToken))
            }
            tokenManager.clearAll()
            Resource.Success(Unit)
        } catch (e: Exception) {
            // Tetap hapus token lokal meskipun request gagal
            tokenManager.clearAll()
            Resource.Success(Unit)
        }
    }
}
