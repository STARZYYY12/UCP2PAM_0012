package com.example.ternakku.presentation.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.domain.model.HewanRequest
import com.example.ternakku.domain.model.HewanStatus
import com.example.ternakku.domain.repository.HewanRepository
import com.example.ternakku.util.DateUtils
import com.example.ternakku.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class KatalogFormViewModel(
    private val hewanRepository: HewanRepository,
    private val editId: Int?
) : ViewModel() {
    private val _uiState = MutableStateFlow(KatalogFormUiState())
    val uiState: StateFlow<KatalogFormUiState> = _uiState.asStateFlow()

    init {
        if (editId != null) loadEdit()
    }

    fun loadEdit() {
        val id = editId ?: return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, initialLoadFailed = false)
            }
            try {
                val hewan = hewanRepository.getById(id)
                _uiState.value = KatalogFormUiState(
                    nama = hewan.nama,
                    jenis = hewan.jenis,
                    tanggalLahir = hewan.tanggalLahir?.toString().orEmpty(),
                    harga = hewan.harga.toString(),
                    status = hewan.status,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.toUserMessage(),
                        initialLoadFailed = true
                    )
                }
            }
        }
    }

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, namaError = null, errorMessage = null) }
    }

    fun onJenisChange(value: String) {
        _uiState.update { it.copy(jenis = value, jenisError = null, errorMessage = null) }
    }

    fun onTanggalLahirChange(value: String) {
        _uiState.update {
            it.copy(tanggalLahir = value, tanggalError = null, errorMessage = null)
        }
    }

    fun onHargaChange(value: String) {
        val cleaned = value.filter { it.isDigit() }.take(10)
        _uiState.update {
            it.copy(harga = cleaned, hargaError = null, errorMessage = null)
        }
    }

    fun onStatusChange(status: HewanStatus) {
        _uiState.update { it.copy(status = status, errorMessage = null) }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving) return

        val trimmedNama = state.nama.trim()
        val trimmedJenis = state.jenis.trim()
        val namaError = if (trimmedNama.isEmpty()) "Nama wajib diisi." else null
        val jenisError = if (trimmedJenis.isEmpty()) "Jenis wajib diisi." else null
        val tanggalError = when {
            state.tanggalLahir.isBlank() -> null
            !DateUtils.isValidIsoDate(state.tanggalLahir) -> "Format tanggal harus YYYY-MM-DD."
            else -> {
                val date = DateUtils.parseOrNull(state.tanggalLahir)
                if (date != null && date.isAfter(LocalDate.now())) {
                    "Tanggal lahir tidak boleh di masa depan."
                } else {
                    null
                }
            }
        }
        val digits = state.harga.filter { it.isDigit() }
        val price = digits.toLongOrNull()
        val hargaError = when {
            digits.isEmpty() -> "Harga wajib diisi."
            price == null -> "Harga harus berupa angka."
            price <= 0 -> "Harga harus lebih dari 0."
            price > Int.MAX_VALUE -> "Harga terlalu besar."
            else -> null
        }

        if (namaError != null || jenisError != null || tanggalError != null || hargaError != null) {
            _uiState.update {
                it.copy(
                    namaError = namaError,
                    jenisError = jenisError,
                    tanggalError = tanggalError,
                    hargaError = hargaError,
                    errorMessage = "Periksa data yang diisi."
                )
            }
            return
        }

        val request = HewanRequest(
            nama = trimmedNama,
            jenis = trimmedJenis,
            tanggalLahir = DateUtils.parseOrNull(state.tanggalLahir),
            harga = price ?: 0L,
            status = state.status
        )

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
                    try {
                        val duplicate = hewanRepository.getAll().find { hewan ->
                                            hewan.id != editId &&
                                            hewan.nama.trim().equals(request.nama, ignoreCase = true)
                                        }
                                        if (duplicate != null) {
                                            _uiState.update {
                                                it.copy(
                                                    isSaving = false,
                                                    errorMessage = "Nama hewan sudah ada. Gunakan nama yang lain."
                                                )
                                            }
                                            return@launch
                                        }

                        if (editId == null) {
                            hewanRepository.create(request)
                        } else {
                            hewanRepository.update(editId, request)
                        }
                        _uiState.update { it.copy(isSaving = false, isSuccess = true) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, errorMessage = e.toUserMessage())
                }
            }
        }
    }

    companion object {
        fun factory(
            hewanRepository: HewanRepository,
            editId: Int?
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { KatalogFormViewModel(hewanRepository, editId) }
        }
    }
}
