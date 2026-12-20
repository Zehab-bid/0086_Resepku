package com.resepku.app.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * AdminUserDto — model data pengguna untuk panel manajemen admin.
 */
data class AdminUserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    @SerializedName("created_at")
    val createdAt: String?
)

data class AdminCreateUserRequest(
    val nama: String,
    val email: String,
    val password: String,
    val role: String
)

data class AdminUpdateUserRequest(
    val nama: String,
    val role: String
)
