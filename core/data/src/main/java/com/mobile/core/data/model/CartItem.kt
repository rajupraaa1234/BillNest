package com.mobile.core.data.model

data class CartItem(
    val product: InventoryItem,
    val quantity: Double,
    val itemTotal: Double = product.sellingPrice * quantity,
)
