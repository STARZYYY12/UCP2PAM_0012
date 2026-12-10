package com.example.ternakku.domain.repository

import com.example.ternakku.domain.model.Hewan
import com.example.ternakku.domain.model.HewanRequest

interface HewanRepository {
    suspend fun getAll(): List<Hewan>
    suspend fun getById(id: Int): Hewan
    suspend fun create(hewan: HewanRequest): Hewan
    suspend fun update(id: Int, hewan: HewanRequest): Hewan
    suspend fun delete(id: Int)
}
