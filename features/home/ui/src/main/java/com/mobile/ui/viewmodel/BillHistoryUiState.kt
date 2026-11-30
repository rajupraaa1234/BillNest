package com.mobile.ui.viewmodel

import com.mobile.core.data.model.Bill

data class BillHistoryUiState(
    val bills: List<Bill> = emptyList(),
    val filteredBills: List<Bill> = emptyList(),
    val searchQuery: String = "",
    val selectedBill: Bill? = null,
    val isLoading: Boolean = false,
    val totalRevenue: Double = 0.0,
    val totalBillsCount: Int = 0
)
