package com.example.ternakku.data.model

data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String? = null,
    val harga: Long,
    val status: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanRequestDto(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String? = null,
    val harga: Long,
    val status: String
)

data class HewanListResponseDto(
    val success: Boolean,
    val message: String,
    val data: List<HewanDto>
)

data class HewanDetailResponseDto(
    val success: Boolean,
    val message: String,
    val data: HewanDto
)

data class HewanActionResponseDto(
    val success: Boolean,
    val message: String,
    val data: HewanDto
)

data class DeleteResponseDto(
    val success: Boolean,
    val message: String
)
