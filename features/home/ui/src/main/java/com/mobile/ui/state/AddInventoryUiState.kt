package com.mobile.ui.state

import com.mobile.core.data.model.PricingType

data class AddInventoryUiState(
    val name: String = "",
    val nameError: String? = null,
    val category: String = "Grocery",
    val pricingType: PricingType = PricingType.PIECE,
    val costPrice: String = "",
    val costPriceError: String? = null,
    val sellingPrice: String = "",
    val sellingPriceError: String? = null,
    val quantity: String = "",
    val quantityError: String? = null,
    val unit: String = "Pcs",
    val minStockThreshold: String = "5",
    val barcode: String = "",
    val description: String = "",
    val editingProductId: Int? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null,
) {
    val profitPerUnit: Double?
        get() {
            val cp = costPrice.toDoubleOrNull() ?: return null
            val sp = sellingPrice.toDoubleOrNull() ?: return null
            return sp - cp
        }

    val profitPercentage: Double?
        get() {
            val cp = costPrice.toDoubleOrNull() ?: return null
            val profit = profitPerUnit ?: return null
            if (cp <= 0) return null
            return (profit / cp) * 100
        }
}
