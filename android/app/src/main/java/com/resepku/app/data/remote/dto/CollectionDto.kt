package com.resepku.app.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * CollectionDto — model data koleksi resep dari REST API.
 */
data class CollectionDto(
    val id: Int,
    @SerializedName("user_id")
    val userId: Int,
    val nama: String,
    val deskripsi: String?,
    @SerializedName("recipe_count")
    val recipeCount: Int = 0
)

/**
 * RecipeSummaryDto — ringkasan resep di dalam detail koleksi.
 */
data class RecipeSummaryDto(
    val id: Int,
    val judul: String,
    @SerializedName("foto_url")
    val fotoUrl: String?,
    @SerializedName("category_name")
    val categoryName: String?
)

/**
 * CollectionDetailDto — detail koleksi beserta daftar resep di dalamnya.
 */
data class CollectionDetailDto(
    val id: Int,
    @SerializedName("user_id")
    val userId: Int,
    val nama: String,
    val deskripsi: String?,
    @SerializedName("recipe_count")
    val recipeCount: Int = 0,
    val recipes: List<RecipeSummaryDto> = emptyList()
)

data class CollectionRequest(
    val nama: String,
    val deskripsi: String?
)

data class AddRecipeToCollectionRequest(
    @SerializedName("recipe_id")
    val recipeId: Int
)
