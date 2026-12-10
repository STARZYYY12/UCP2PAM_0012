package com.example.ternakku.presentation.form

import com.example.ternakku.domain.model.HewanStatus

data class KatalogFormUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: HewanStatus = HewanStatus.TERSEDIA,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val initialLoadFailed: Boolean = false,
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalError: String? = null,
    val hargaError: String? = null,
    val isSuccess: Boolean = false
)
