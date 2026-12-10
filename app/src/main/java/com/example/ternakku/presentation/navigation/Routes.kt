package com.example.ternakku.presentation.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val KATALOG = "katalog"
    const val DETAIL = "detail/{id}"
    const val DETAIL_ARG = "id"
    const val TAMBAH = "tambah"
    const val EDIT = "edit/{id}"
    const val EDIT_ARG = "id"
    const val PROFILE = "profile"

    fun detail(id: Int): String = "detail/$id"
    fun edit(id: Int): String = "edit/$id"
}
