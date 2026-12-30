package com.mobile.ui.state

import com.mobile.core.data.model.InventoryItem

data class ProductListUiState(
    val products: List<InventoryItem> = emptyList(),
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val selectedProduct: InventoryItem? = null,
) {
    val filteredProducts: List<InventoryItem>
        get() =
            products.filter { item ->
                val matchesQuery =
                    searchQuery.isBlank() ||
                        item.name.contains(searchQuery, ignoreCase = true) ||
                        item.category.contains(searchQuery, ignoreCase = true) ||
                        (item.barcode?.contains(searchQuery, ignoreCase = true) == true)

                val matchesCategory = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)

                matchesQuery && matchesCategory
            }

    val totalProductsCount: Int
        get() = filteredProducts.size

    val totalStockValue: Double
        get() = filteredProducts.sumOf { it.quantity * it.sellingPrice }

    val totalCostValue: Double
        get() = filteredProducts.sumOf { it.quantity * it.costPrice }

    val totalPotentialProfit: Double
        get() = totalStockValue - totalCostValue

    val averageMarginPercentage: Double
        get() {
            if (totalCostValue <= 0) return 0.0
            return (totalPotentialProfit / totalCostValue) * 100
        }
}
