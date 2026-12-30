package com.mobile.ui.state

data class HomeUiState(
    val todaysSales: Double = 0.0,
    val todaysBillsCount: Int = 0,
    val totalItemsInStock: Int = 0,
    val lowStockCount: Int = 0,
    val isLoading: Boolean = false,
)
