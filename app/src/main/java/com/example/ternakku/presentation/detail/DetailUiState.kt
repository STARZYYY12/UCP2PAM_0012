package com.example.ternakku.presentation.detail

import com.example.ternakku.domain.model.Hewan

data class DetailUiState(
    val hewan: Hewan? = null,
    val isLoading: Boolean = true,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null,
    val deleteSuccess: Boolean = false
)
