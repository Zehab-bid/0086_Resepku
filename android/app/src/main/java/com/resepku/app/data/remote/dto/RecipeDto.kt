package com.resepku.app.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * RecipeDto — model data resep lengkap yang diterima dari REST API.
 */
data class RecipeDto(
    val id: Int,
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("category_id")
    val categoryId: Int?,
    val judul: String,
    val deskripsi: String?,
    val langkah: String?,
    @SerializedName("durasi_menit")
    val durasiMenit: Int,
    val porsi: Int,
    val kesulitan: String,
    @SerializedName("foto_url")
    val fotoUrl: String?,
    @SerializedName("is_public")
    val isPublic: Boolean,
    @SerializedName("created_at")
    val createdAt: String?,
    @SerializedName("author_name")
    val authorName: String?,
    @SerializedName("category_name")
    val categoryName: String?
)

/**
 * RecipeRequest — payload untuk tambah dan ubah resep.
 */
data class RecipeRequest(
    val judul: String,
    @SerializedName("category_id")
    val categoryId: Int,
    val deskripsi: String?,
    val langkah: String?,
    @SerializedName("durasi_menit")
    val durasiMenit: Int,
    val porsi: Int,
    val kesulitan: String,
    @SerializedName("foto_url")
    val fotoUrl: String? = null,
    @SerializedName("is_public")
    val isPublic: Boolean
)
