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
    const val TAB_KOLEKSI  = "tab_koleksi"
    const val TAB_KATEGORI = "tab_kategori"
    const val TAB_PENGGUNA = "tab_pengguna"
    const val TAB_PROFIL   = "tab_profil"

    // Form kategori (tambah & ubah)
    const val CATEGORY_FORM_BASE    = "category_form"
    const val CATEGORY_FORM_PATTERN = "category_form?id={id}"

    fun categoryForm(id: Int? = null): String {
        return if (id != null) "$CATEGORY_FORM_BASE?id=$id" else CATEGORY_FORM_BASE
    }

    // Detail & Form Resep
    const val RECIPE_DETAIL_PATTERN = "recipe_detail/{id}"
    const val RECIPE_FORM_BASE      = "recipe_form"
    const val RECIPE_FORM_PATTERN   = "recipe_form?id={id}"

    fun recipeDetail(id: Int): String = "recipe_detail/$id"

    fun recipeForm(id: Int? = null): String {
        return if (id != null) "$RECIPE_FORM_BASE?id=$id" else RECIPE_FORM_BASE
    }

    // Detail Koleksi
    const val COLLECTION_DETAIL_PATTERN = "collection_detail/{id}"

    fun collectionDetail(id: Int): String = "collection_detail/$id"
}
