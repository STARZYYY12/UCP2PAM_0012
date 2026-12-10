package com.example.ternakku.presentation.katalog

import com.example.ternakku.domain.model.Hewan

data class KatalogUiState(
    val hewan: List<Hewan> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)
