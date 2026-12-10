package com.resepku.app.data.remote

import com.resepku.app.data.remote.dto.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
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

    // ===== Resep =====
    @GET("recipes")
    suspend fun getRecipes(
        @Query("q") query: String? = null,
        @Query("category") categoryId: Int? = null,
        @Query("mine") mine: Boolean? = null
    ): Response<ApiResponse<List<RecipeDto>>>

    @GET("recipes/{id}")
    suspend fun getRecipe(@Path("id") id: Int): Response<ApiResponse<RecipeDto>>

    @POST("recipes")
    suspend fun createRecipe(@Body body: RecipeRequest): Response<ApiResponse<RecipeDto>>

    @PUT("recipes/{id}")
    suspend fun updateRecipe(
        @Path("id") id: Int,
        @Body body: RecipeRequest
    ): Response<ApiResponse<RecipeDto>>

    @DELETE("recipes/{id}")
    suspend fun deleteRecipe(@Path("id") id: Int): Response<ApiResponse<Any>>

    // ===== Bahan Resep (Ingredients) =====
    @GET("recipes/{id}/ingredients")
    suspend fun getIngredients(
        @Path("id") recipeId: Int,
        @Query("q") query: String? = null
    ): Response<ApiResponse<List<IngredientDto>>>

    @POST("recipes/{id}/ingredients")
    suspend fun createIngredient(
        @Path("id") recipeId: Int,
        @Body body: IngredientRequest
    ): Response<ApiResponse<IngredientDto>>

    @PUT("ingredients/{id}")
    suspend fun updateIngredient(
        @Path("id") id: Int,
        @Body body: IngredientRequest
    ): Response<ApiResponse<IngredientDto>>

    @DELETE("ingredients/{id}")
    suspend fun deleteIngredient(@Path("id") id: Int): Response<ApiResponse<Any>>

    // ===== Upload Foto =====
    @Multipart
    @POST("upload")
    suspend fun uploadPhoto(
        @Part foto: MultipartBody.Part
    ): Response<ApiResponse<UploadResponseData>>
}
