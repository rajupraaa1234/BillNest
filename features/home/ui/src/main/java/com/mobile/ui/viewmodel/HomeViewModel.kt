package com.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.core.data.repository.BillRepository
import com.mobile.core.data.repository.InventoryRepository
import com.mobile.ui.state.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val inventoryRepository: InventoryRepository,
    private val billRepository: BillRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeHomeData()
    }

    private fun observeHomeData() {
        viewModelScope.launch {
            combine(
                billRepository.getAllBills(),
                inventoryRepository.getAllItems()
            ) { bills, items ->
                val startOfDay = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                val todaysBills = bills.filter { it.createdAt >= startOfDay }
                val todaysSales = todaysBills.sumOf { it.totalAmount }
                val todaysBillsCount = todaysBills.size

                val totalItemsInStock = items.filter { it.quantity > 0 }.sumOf { it.quantity }.toInt()
                val lowStockCount = items.count { it.quantity <= 5.0 }

                HomeUiState(
                    todaysSales = todaysSales,
                    todaysBillsCount = todaysBillsCount,
                    totalItemsInStock = totalItemsInStock,
                    lowStockCount = lowStockCount,
                    isLoading = false
                )
            }.collectLatest { state ->
                _uiState.value = state
            }
        }
    }
}
