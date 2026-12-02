package com.resepku.app.navigation

/**
 * Routes — seluruh rute navigasi aplikasi didefinisikan terpusat di sini.
 */
object Routes {
    const val LOGIN    = "login"
    const val REGISTER = "register"
    const val HOME     = "home"

    // Tab di dalam Scaffold + NavigationBar
    const val TAB_BERANDA  = "tab_beranda"
    const val TAB_KATEGORI = "tab_kategori"
    const val TAB_PROFIL   = "tab_profil"

    // Form kategori (tambah & ubah)
    const val CATEGORY_FORM_BASE    = "category_form"
    const val CATEGORY_FORM_PATTERN = "category_form?id={id}"

    fun categoryForm(id: Int? = null): String {
        return if (id != null) "$CATEGORY_FORM_BASE?id=$id" else CATEGORY_FORM_BASE
    }
}
