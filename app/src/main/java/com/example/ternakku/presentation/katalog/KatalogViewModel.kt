package com.example.ternakku.presentation.katalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.domain.repository.HewanRepository
import com.example.ternakku.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class KatalogViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(KatalogUiState())
    val uiState: StateFlow<KatalogUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isRefreshing = false, errorMessage = null) }
            try {
                val data = hewanRepository.getAll()
                _uiState.value = KatalogUiState(hewan = data, isLoading = false)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.toUserMessage())
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            try {
                val data = hewanRepository.getAll()
                _uiState.value = KatalogUiState(
                    hewan = data,
                    isLoading = false,
                    isRefreshing = false
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isRefreshing = false, errorMessage = e.toUserMessage())
                }
            }
        }
    }

    companion object {
        fun factory(hewanRepository: HewanRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { KatalogViewModel(hewanRepository) }
        }
    }
}
