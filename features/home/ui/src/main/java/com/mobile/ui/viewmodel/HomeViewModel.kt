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
class HomeViewModel
    @Inject
    constructor(
        private val inventoryRepository: InventoryRepository,
        private val billRepository: BillRepository,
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
                    inventoryRepository.getAllItems(),
                ) { bills, items ->
                    val calendar = Calendar.getInstance()
                    calendar.set(Calendar.HOUR_OF_DAY, 0)
                    calendar.set(Calendar.MINUTE, 0)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)
                    val startOfDay = calendar.timeInMillis

                    val endOfDayCalendar = Calendar.getInstance()
                    endOfDayCalendar.set(Calendar.HOUR_OF_DAY, 23)
                    endOfDayCalendar.set(Calendar.MINUTE, 59)
                    endOfDayCalendar.set(Calendar.SECOND, 59)
                    endOfDayCalendar.set(Calendar.MILLISECOND, 999)
                    val endOfDay = endOfDayCalendar.timeInMillis

                    val todaysBills = bills.filter { it.createdAt in startOfDay..endOfDay }
                    val todaysSales = todaysBills.sumOf { it.totalAmount }
                    val todaysBillsCount = todaysBills.size

                    val totalItemsInStock =
                        items
                            .filter { it.quantity > 0 }
                            .sumOf { it.quantity }
                            .let { kotlin.math.round(it).toInt() }

                    val lowStockCount = items.count { it.quantity <= 5.0 }

                    HomeUiState(
                        todaysSales = todaysSales,
                        todaysBillsCount = todaysBillsCount,
                        totalItemsInStock = totalItemsInStock,
                        lowStockCount = lowStockCount,
                        isLoading = false,
                    )
                }.collectLatest { state ->
                    _uiState.value = state
                }
            }
        }
    }
