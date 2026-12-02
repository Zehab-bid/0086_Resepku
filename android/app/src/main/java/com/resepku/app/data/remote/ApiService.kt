package com.resepku.app.data.remote

import com.resepku.app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * ApiService — definisi endpoint REST API menggunakan Retrofit.
 * Setiap fungsi = satu endpoint HTTP.
 */
interface ApiService {

    // ===== Autentikasi =====
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginResponseData>>

    // Endpoint refresh dipanggil oleh TokenAuthenticator, TANPA header Authorization
    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshTokenRequest): Response<ApiResponse<RefreshResponseData>>

    @POST("auth/logout")
    suspend fun logout(@Body body: LogoutRequest): Response<ApiResponse<Any>>

    // Endpoint ini terproteksi — AuthInterceptor akan menambahkan header Bearer
    @GET("auth/me")
    suspend fun getMe(): Response<ApiResponse<MeResponseData>>

    // ===== Kategori =====
    @GET("categories")
    suspend fun getCategories(
        @Query("q") query: String? = null
    ): Response<ApiResponse<List<CategoryDto>>>

    @GET("categories/{id}")
    suspend fun getCategory(@Path("id") id: Int): Response<ApiResponse<CategoryDto>>

    @POST("categories")
    suspend fun createCategory(@Body body: CategoryRequest): Response<ApiResponse<CategoryDto>>

    @PUT("categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: Int,
        @Body body: CategoryRequest
    ): Response<ApiResponse<CategoryDto>>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Int): Response<ApiResponse<Any>>
}
