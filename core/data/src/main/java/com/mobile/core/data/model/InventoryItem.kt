package com.mobile.core.data.model

enum class PricingType(
    val displayName: String,
) {
    PIECE("Piece-wise"),
    WEIGHT("Weight-wise"),
}

data class InventoryItem(
    val id: Int = 0,
    val name: String,
    val category: String = "General",
    val pricingType: PricingType = PricingType.PIECE,
    val costPrice: Double,
    val sellingPrice: Double,
    val quantity: Double,
    val unit: String = "Pcs",
    val minStockThreshold: Double = 5.0,
    val barcode: String? = null,
    val description: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)
