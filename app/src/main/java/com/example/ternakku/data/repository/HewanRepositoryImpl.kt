package com.example.ternakku.data.repository

import com.example.ternakku.data.model.toDto
import com.example.ternakku.data.model.toDomain
import com.example.ternakku.data.remote.HewanApi
import com.example.ternakku.domain.model.Hewan
import com.example.ternakku.domain.model.HewanRequest
import com.example.ternakku.domain.repository.HewanRepository
import com.example.ternakku.util.SessionManager

class HewanRepositoryImpl(
    private val api: HewanApi,
    private val sessionManager: SessionManager
) : HewanRepository {
    override suspend fun getAll(): List<Hewan> =
        wrap { api.getHewan().data.map { it.toDomain() } }

    override suspend fun getById(id: Int): Hewan =
        wrap { api.getHewanById(id).data.toDomain() }

    override suspend fun create(hewan: HewanRequest): Hewan =
        wrap { api.createHewan(hewan.toDto()).data.toDomain() }

    override suspend fun update(id: Int, hewan: HewanRequest): Hewan =
        wrap { api.updateHewan(id, hewan.toDto()).data.toDomain() }

    override suspend fun delete(id: Int) {
        wrap { api.deleteHewan(id) }
    }

    private suspend fun <T> wrap(block: suspend () -> T): T =
        try {
            block()
        } catch (e: Exception) {
            sessionManager.handleException(e)
            throw e
        }
}
