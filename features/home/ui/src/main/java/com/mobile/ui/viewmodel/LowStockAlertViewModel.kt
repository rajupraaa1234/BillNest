package com.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.core.data.model.InventoryItem
import com.mobile.core.data.repository.InventoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.update

import kotlinx.coroutines.flow.MutableStateFlow


import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow


import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch



import javax.inject.Inject

data class LowStockUiState(
    val lowStockItems: List<InventoryItem> = emptyList(),
    val isLoading: Boolean = false,
    val toastMessage: String? = null,
)

@HiltViewModel
class LowStockAlertViewModel
    @Inject
    constructor(
        private val repository: InventoryRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(LowStockUiState())
        val uiState: StateFlow<LowStockUiState> = _uiState.asStateFlow()

        init {
            observeLowStock()
        }

        private fun observeLowStock() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                repository.getLowStockItems().collectLatest { items ->
                    _uiState.update { it.copy(lowStockItems = items, isLoading = false) }
                }
            }
        }

        fun refillStock(
            item: InventoryItem,
            additionalQty: Double,
        ) {
            viewModelScope.launch {
                val updated = item.copy(quantity = item.quantity + additionalQty)
                repository.updateItem(updated)
                _uiState.update { it.copy(toastMessage = "Added +$additionalQty ${item.unit} to ${item.name} stock!") }
            }
        }

        fun clearToastMessage() {
            _uiState.update { it.copy(toastMessage = null) }
        }
    }
