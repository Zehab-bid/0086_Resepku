package com.resepku.app.util

import org.json.JSONObject
import retrofit2.Response

/**
 * ApiErrorParser — helper terpusat untuk menerjemahkan response error HTTP
 * dari backend { success, message, data } menjadi pesan yang ramah bagi pengguna.
 */
object ApiErrorParser {

    fun <T> parse(response: Response<T>, defaultMessage: String): String {
        val rawBody = response.errorBody()?.string()
        val serverMessage = extractJsonMessage(rawBody)

        if (!serverMessage.isNullOrBlank()) {
            return serverMessage
        }

        return when (response.code()) {
            401 -> "Sesi berakhir, silakan login ulang"
            403 -> "Anda tidak memiliki izin untuk aksi ini"
            404 -> "Data tidak ditemukan"
            409 -> "Data bentrok atau masih digunakan"
            else -> defaultMessage
        }
    }

    private fun extractJsonMessage(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            val json = JSONObject(errorBody)
            json.optString("message").takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }
    }
}
