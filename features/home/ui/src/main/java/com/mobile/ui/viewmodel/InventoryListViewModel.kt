package com.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.core.data.model.InventoryItem
import com.mobile.core.data.model.PricingType
import com.mobile.core.data.repository.InventoryRepository
import com.mobile.ui.state.InventoryListUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InventoryListViewModel
    @Inject
    constructor(
        private val repository: InventoryRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(InventoryListUiState())
        val uiState: StateFlow<InventoryListUiState> = _uiState.asStateFlow()

        init {
            loadInventoryItems()
        }

        private fun loadInventoryItems() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                repository
                    .getAllItems()
                    .catch {
                        _uiState.update { state -> state.copy(isLoading = false) }
                    }.collect { itemList ->
                        _uiState.update { state ->
                            state.copy(
                                items = itemList,
                                isLoading = false,
                            )
                        }
                    }
            }
        }

        fun onSearchQueryChanged(query: String) {
            _uiState.update { it.copy(searchQuery = query) }
        }

        fun onCategorySelected(category: String) {
            _uiState.update { it.copy(selectedCategory = category) }
        }

        fun onPricingTypeSelected(pricingType: PricingType?) {
            _uiState.update { it.copy(selectedPricingType = pricingType) }
        }

        fun deleteItem(item: InventoryItem) {
            viewModelScope.launch {
                repository.deleteItem(item)
            }
        }
    }
