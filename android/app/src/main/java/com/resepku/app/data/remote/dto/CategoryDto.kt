package com.resepku.app.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * CategoryDto — model data kategori yang diterima dari REST API.
 */
data class CategoryDto(
    val id: Int,
    val nama: String,
    val deskripsi: String?,
    @SerializedName("recipe_count")
    val recipeCount: Int = 0
)

/**
 * CategoryRequest — payload untuk tambah dan ubah kategori.
 */
data class CategoryRequest(
    val nama: String,
    val deskripsi: String?
)
