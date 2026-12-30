package com.mobile.core.data.model

data class Bill(
    val id: Long = 0,
    val billNumber: String,
    val customerName: String,
    val customerPhone: String,
    val paymentMode: String,
    val subtotal: Double,
    val discount: Double,
    val tax: Double,
    val totalAmount: Double,
    val createdAt: Long = System.currentTimeMillis(),
    val items: List<CartItem>,
)
