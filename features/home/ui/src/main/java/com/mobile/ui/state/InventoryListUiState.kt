package com.mobile.ui.state

import com.mobile.core.data.model.InventoryItem
import com.mobile.core.data.model.PricingType

data class InventoryListUiState(
    val items: List<InventoryItem> = emptyList(),
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val selectedPricingType: PricingType? = null,
) {
    val filteredItems: List<InventoryItem>
        get() =
            items.filter { item ->
                val matchesQuery =
                    searchQuery.isBlank() ||
                        item.name.contains(searchQuery, ignoreCase = true) ||
                        item.category.contains(searchQuery, ignoreCase = true) ||
                        (item.barcode?.contains(searchQuery, ignoreCase = true) == true)

                val matchesCategory = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)
                val matchesPricing = selectedPricingType == null || item.pricingType == selectedPricingType

                matchesQuery && matchesCategory && matchesPricing
            }

    val totalStockValue: Double
        get() = filteredItems.sumOf { it.quantity * it.sellingPrice }

    val totalItemsCount: Int
        get() = filteredItems.size
}
