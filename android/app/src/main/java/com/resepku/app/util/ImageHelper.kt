package com.resepku.app.util

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import com.resepku.app.data.remote.RetrofitClient
import java.io.File
import java.io.FileOutputStream

/**
 * ImageHelper — utilitas untuk menyalin foto dari galeri ke penyimpanan internal
 * aplikasi (filesDir) dan membentuk URL gambar lengkap untuk Coil.
 */
object ImageHelper {

    /**
     * Salin konten URI galeri ke folder internal `filesDir/recipe_photos`.
     * Mengembalikan File lokal jika berhasil, atau null jika gagal.
     */
    fun copyUriToInternalFile(context: Context, uri: Uri): File? {
        return try {
            val mimeType = context.contentResolver.getType(uri)
            val extFromMime = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
            val safeExt = if (extFromMime == "png") "png" else "jpg"

            val dir = File(context.filesDir, "recipe_photos")
            if (!dir.exists()) dir.mkdirs()

            val targetFile = File(dir, "recipe_${System.currentTimeMillis()}.$safeExt")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            targetFile
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Gabungkan BASE_URL dengan path relatif foto dari backend (misal "/uploads/abc.jpg").
     */
    fun buildImageUrl(fotoUrl: String?): String? {
        if (fotoUrl.isNullOrBlank()) return null
        if (fotoUrl.startsWith("http://") || fotoUrl.startsWith("https://")) {
            return fotoUrl
        }
        val base = RetrofitClient.BASE_URL.trimEnd('/')
        val path = if (fotoUrl.startsWith("/")) fotoUrl else "/$fotoUrl"
        return "$base$path"
    }
}
