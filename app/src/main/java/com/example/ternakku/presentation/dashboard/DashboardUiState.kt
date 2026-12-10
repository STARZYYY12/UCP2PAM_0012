package com.example.ternakku.presentation.dashboard

import com.example.ternakku.domain.model.Hewan

data class DashboardUiState(
    val isLoading: Boolean = true,
    val hewan: List<Hewan> = emptyList(),
    val errorMessage: String? = null
)
