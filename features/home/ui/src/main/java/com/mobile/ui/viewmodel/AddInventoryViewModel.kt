package com.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.core.data.model.InventoryItem
import com.mobile.core.data.model.PricingType
import com.mobile.core.data.repository.InventoryRepository
import com.mobile.ui.state.AddInventoryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddInventoryViewModel
    @Inject
    constructor(
        private val repository: InventoryRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(AddInventoryUiState())
        val uiState: StateFlow<AddInventoryUiState> = _uiState.asStateFlow()

        fun onNameChanged(name: String) {
            _uiState.update {
                it.copy(
                    name = name,
                    nameError = if (name.isNotBlank()) null else it.nameError,
                )
            }
        }

        fun onCategoryChanged(category: String) {
            _uiState.update { it.copy(category = category) }
        }

        fun onPricingTypeChanged(pricingType: PricingType) {
            val defaultUnit = if (pricingType == PricingType.PIECE) "Pcs" else "Kg"
            _uiState.update {
                it.copy(
                    pricingType = pricingType,
                    unit = defaultUnit,
                )
            }
        }

        fun onCostPriceChanged(costPrice: String) {
            _uiState.update {
                it.copy(
                    costPrice = costPrice,
                    costPriceError = if (costPrice.toDoubleOrNull() != null) null else it.costPriceError,
                )
            }
        }

        fun onSellingPriceChanged(sellingPrice: String) {
            _uiState.update {
                it.copy(
                    sellingPrice = sellingPrice,
                    sellingPriceError = if (sellingPrice.toDoubleOrNull() != null) null else it.sellingPriceError,
                )
            }
        }

        fun onQuantityChanged(quantity: String) {
            _uiState.update {
                it.copy(
                    quantity = quantity,
                    quantityError = if (quantity.toDoubleOrNull() != null) null else it.quantityError,
                )
            }
        }

        fun onUnitChanged(unit: String) {
            _uiState.update { it.copy(unit = unit) }
        }

        fun onMinStockThresholdChanged(threshold: String) {
            _uiState.update { it.copy(minStockThreshold = threshold) }
        }

        fun loadItemForEditing(productId: Int) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                val item = repository.getItemById(productId)
                if (item != null) {
                    _uiState.update {
                        it.copy(
                            editingProductId = item.id,
                            name = item.name,
                            category = item.category,
                            pricingType = item.pricingType,
                            costPrice = item.costPrice.toString(),
                            sellingPrice = item.sellingPrice.toString(),
                            quantity = item.quantity.toString(),
                            unit = item.unit,
                            minStockThreshold = item.minStockThreshold.toString(),
                            barcode = item.barcode ?: "",
                            description = item.description ?: "",
                            isLoading = false,
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Item not found") }
                }
            }
        }

        fun onBarcodeChanged(barcode: String) {
            _uiState.update { it.copy(barcode = barcode) }
        }

        fun onDescriptionChanged(description: String) {
            _uiState.update { it.copy(description = description) }
        }

        fun saveInventoryItem(onSuccess: () -> Unit) {
            val state = _uiState.value

            var isValid = true
            var nameErr: String? = null
            var costErr: String? = null
            var sellErr: String? = null
            var qtyErr: String? = null

            if (state.name.isBlank()) {
                nameErr = "Item name is required"
                isValid = false
            }

            val costPriceVal = state.costPrice.toDoubleOrNull()
            if (costPriceVal == null || costPriceVal < 0) {
                costErr = "Enter a valid cost price"
                isValid = false
            }

            val sellingPriceVal = state.sellingPrice.toDoubleOrNull()
            if (sellingPriceVal == null || sellingPriceVal < 0) {
                sellErr = "Enter a valid selling price"
                isValid = false
            }

            val quantityVal = state.quantity.toDoubleOrNull()
            if (quantityVal == null || quantityVal < 0) {
                qtyErr = "Enter valid stock quantity"
                isValid = false
            }

            if (!isValid) {
                _uiState.update {
                    it.copy(
                        nameError = nameErr,
                        costPriceError = costErr,
                        sellingPriceError = sellErr,
                        quantityError = qtyErr,
                    )
                }
                return
            }

            val minThresholdVal = state.minStockThreshold.toDoubleOrNull() ?: 5.0

            val item =
                InventoryItem(
                    id = state.editingProductId ?: 0,
                    name = state.name.trim(),
                    category = state.category,
                    pricingType = state.pricingType,
                    costPrice = costPriceVal!!,
                    sellingPrice = sellingPriceVal!!,
                    quantity = quantityVal!!,
                    unit = state.unit.trim().ifEmpty { if (state.pricingType == PricingType.PIECE) "Pcs" else "Kg" },
                    minStockThreshold = minThresholdVal,
                    barcode = state.barcode.trim().ifEmpty { null },
                    description = state.description.trim().ifEmpty { null },
                )

            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                try {
                    if (state.editingProductId != null && state.editingProductId > 0) {
                        repository.updateItem(item)
                    } else {
                        repository.insertItem(item)
                    }
                    _uiState.update { it.copy(isLoading = false, isSaved = true) }
                    onSuccess()
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.localizedMessage ?: "Failed to save inventory item",
                        )
                    }
                }
            }
        }

        fun resetState() {
            _uiState.value = AddInventoryUiState()
        }
    }
