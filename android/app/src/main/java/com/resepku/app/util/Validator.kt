package com.resepku.app.util

/**
 * Validator — kumpulan fungsi validasi form.
 * Semua validasi ada di sini, bukan di Composable (sesuai arsitektur MVVM).
 */
object Validator {

    /** Cek apakah format email valid menggunakan pola bawaan Android */
    fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /** Password minimal 8 karakter */
    fun isValidPassword(password: String): Boolean {
        return password.length >= 8
    }

    /** Nama tidak boleh kosong dan minimal 2 karakter */
    fun isValidNama(nama: String): Boolean {
        return nama.trim().length >= 2
    }

    /** Konfirmasi password harus cocok dengan password asli */
    fun isPasswordMatch(password: String, confirm: String): Boolean {
        return password == confirm
    }

    /**
     * Validasi lengkap form register.
     * Mengembalikan RegisterError pertama yang ditemukan, atau null jika semua valid.
     */
    fun validateRegisterForm(
        nama: String,
        email: String,
        password: String,
        confirm: String
    ): RegisterError? {
        return when {
            !isValidNama(nama)                  -> RegisterError.NamaTerlalupendek
            !isValidEmail(email)                -> RegisterError.FormatEmailSalah
            !isValidPassword(password)          -> RegisterError.PasswordTerlalupendek
            !isPasswordMatch(password, confirm) -> RegisterError.PasswordTidakCocok
            else                                -> null
        }
    }

    // ===== Validasi Kategori =====

    /** Nama kategori wajib diisi, maksimal 50 karakter */
    fun validateCategoryNama(nama: String): String? {
        val trimmed = nama.trim()
        return when {
            trimmed.isEmpty()   -> "Nama kategori wajib diisi"
            trimmed.length > 50 -> "Nama kategori maksimal 50 karakter"
            else                -> null
        }
    }

    /** Deskripsi kategori opsional, maksimal 255 karakter */
    fun validateCategoryDeskripsi(deskripsi: String): String? {
        return if (deskripsi.trim().length > 255) {
            "Deskripsi maksimal 255 karakter"
        } else {
            null
        }
    }

    // ===== Validasi Resep =====

    val DIFFICULTY_OPTIONS = listOf("Mudah", "Sedang", "Sulit")

    /** Judul resep wajib diisi, maksimal 120 karakter */
    fun validateRecipeJudul(judul: String): String? {
        val trimmed = judul.trim()
        return when {
            trimmed.isEmpty()    -> "Judul resep wajib diisi"
            trimmed.length > 120 -> "Judul resep maksimal 120 karakter"
            else                 -> null
        }
    }

    /** Kategori wajib dipilih */
    fun validateRecipeCategory(categoryId: Int?): String? {
        return if (categoryId == null || categoryId <= 0) {
            "Kategori wajib dipilih"
        } else {
            null
        }
    }

    /** Durasi & porsi harus bilangan bulat minimal 1 */
    fun validatePositiveInt(value: String, fieldName: String): String? {
        val parsed = value.trim().toIntOrNull()
        return if (parsed == null || parsed < 1) {
            "$fieldName harus bilangan bulat minimal 1"
        } else {
            null
        }
    }

    /** Kesulitan harus salah satu dari Mudah, Sedang, Sulit */
    fun validateRecipeDifficulty(kesulitan: String): String? {
        val valid = DIFFICULTY_OPTIONS.any { it.equals(kesulitan.trim(), ignoreCase = true) }
        return if (!valid) "Pilih tingkat kesulitan" else null
    }

    // ===== Validasi Bahan Resep =====

    /** Nama bahan wajib diisi, maksimal 100 karakter */
    fun validateIngredientNama(nama: String): String? {
        val trimmed = nama.trim()
        return when {
            trimmed.isEmpty()    -> "Nama bahan wajib diisi"
            trimmed.length > 100 -> "Nama bahan maksimal 100 karakter"
            else                 -> null
        }
    }

    /** Jumlah / satuan opsional, maksimal 30 karakter */
    fun validateIngredientShortField(value: String, label: String): String? {
        return if (value.trim().length > 30) "$label maksimal 30 karakter" else null
    }

    /** Catatan opsional, maksimal 255 karakter */
    fun validateIngredientCatatan(catatan: String): String? {
        return if (catatan.trim().length > 255) "Catatan maksimal 255 karakter" else null
    }

    // ===== Validasi Koleksi =====

    /** Nama koleksi wajib diisi, maksimal 100 karakter */
    fun validateCollectionNama(nama: String): String? {
        val trimmed = nama.trim()
        return when {
            trimmed.isEmpty()    -> "Nama koleksi wajib diisi"
            trimmed.length > 100 -> "Nama koleksi maksimal 100 karakter"
            else                 -> null
        }
    }

    /** Deskripsi koleksi opsional, maksimal 255 karakter */
    fun validateCollectionDeskripsi(deskripsi: String): String? {
        return if (deskripsi.trim().length > 255) "Deskripsi maksimal 255 karakter" else null
    }

    // ===== Validasi Manajemen Pengguna (Admin) =====

    val USER_ROLE_OPTIONS = listOf("user", "admin")

    fun validateUserRole(role: String): String? {
        val valid = USER_ROLE_OPTIONS.any { it.equals(role.trim(), ignoreCase = true) }
        return if (!valid) "Pilih peran user atau admin" else null
    }
}

/** Sealed class untuk error registrasi — mudah di-when di ViewModel */
sealed class RegisterError(val message: String) {
    data object NamaTerlalupendek    : RegisterError("Nama minimal 2 karakter")
    data object FormatEmailSalah     : RegisterError("Format email tidak valid")
    data object PasswordTerlalupendek: RegisterError("Password minimal 8 karakter")
    data object PasswordTidakCocok   : RegisterError("Konfirmasi password tidak cocok")
}
