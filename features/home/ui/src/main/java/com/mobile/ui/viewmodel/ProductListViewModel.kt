package com.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.core.data.model.InventoryItem
import com.mobile.core.data.repository.InventoryRepository
import com.mobile.ui.state.ProductListUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductListViewModel
    @Inject
    constructor(
        private val repository: InventoryRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(ProductListUiState())
        val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

        init {
            loadProducts()
        }

        private fun loadProducts() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                repository
                    .getAllItems()
                    .catch {
                        _uiState.update { state -> state.copy(isLoading = false) }
                    }.collect { items ->
                        _uiState.update { state ->
                            state.copy(
                                products = items,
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

        fun onProductSelected(product: InventoryItem) {
            _uiState.update { it.copy(selectedProduct = product) }
        }

        fun onDismissDetails() {
            _uiState.update { it.copy(selectedProduct = null) }
        }

        fun deleteProduct(product: InventoryItem) {
            viewModelScope.launch {
                repository.deleteItem(product)
                if (_uiState.value.selectedProduct?.id == product.id) {
                    _uiState.update { it.copy(selectedProduct = null) }
                }
            }
        }
    }
