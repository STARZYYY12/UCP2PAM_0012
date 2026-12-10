package com.example.ternakku.data.model

import com.example.ternakku.domain.model.Hewan
import com.example.ternakku.domain.model.HewanRequest
import com.example.ternakku.domain.model.HewanStatus
import java.time.LocalDate

fun HewanDto.toDomain(): Hewan {
    return Hewan(
        id = id,
        nama = nama,
        jenis = jenis,
        tanggalLahir = tanggal_lahir?.let { LocalDate.parse(it) },
        harga = harga,
        status = if (status == "terjual") HewanStatus.TERJUAL else HewanStatus.TERSEDIA,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun HewanRequest.toDto(): HewanRequestDto {
    return HewanRequestDto(
        nama = nama,
        jenis = jenis,
        tanggal_lahir = tanggalLahir?.toString(),
        harga = harga,
        status = when (status) {
            HewanStatus.TERJUAL -> "terjual"
            HewanStatus.TERSEDIA -> "tersedia"
        }
    )
}
