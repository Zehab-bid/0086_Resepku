package com.resepku.app.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * IngredientDto — model data bahan resep dari REST API.
 */
data class IngredientDto(
    val id: Int,
    @SerializedName("recipe_id")
    val recipeId: Int,
    @SerializedName("nama_bahan")
    val namaBahan: String,
    val jumlah: String?,
    val satuan: String?,
    val catatan: String?
)

/**
 * IngredientRequest — payload untuk tambah dan ubah bahan.
 */
data class IngredientRequest(
    @SerializedName("nama_bahan")
    val namaBahan: String,
    val jumlah: String?,
    val satuan: String?,
    val catatan: String?
)

/**
 * UploadResponseData — response dari POST /upload.
 */
data class UploadResponseData(
    @SerializedName("foto_url")
    val fotoUrl: String
)
