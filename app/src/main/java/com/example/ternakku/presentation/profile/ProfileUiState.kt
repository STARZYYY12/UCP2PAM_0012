package com.example.ternakku.presentation.profile

data class ProfileUiState(
    val username: String = "",
    val email: String = "",
    val isLoading: Boolean = true,
    val isLoggingOut: Boolean = false,
    val isLoggedOut: Boolean = false,
    val errorMessage: String? = null
)
