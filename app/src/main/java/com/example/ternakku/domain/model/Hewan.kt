package com.example.ternakku.domain.model

import java.time.LocalDate

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggalLahir: LocalDate?,
    val harga: Long,
    val status: HewanStatus,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

enum class HewanStatus {
    TERSEDIA,
    TERJUAL
}

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val tanggalLahir: LocalDate?,
    val harga: Long,
    val status: HewanStatus
)
