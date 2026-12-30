package com.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.core.data.local.ShopPreferences
import com.mobile.core.data.model.Bill
import com.mobile.core.data.printer.BluetoothPrinterManager
import com.mobile.core.data.repository.BillRepository
import com.mobile.ui.state.BillHistoryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BillHistoryViewModel
    @Inject
    constructor(
        private val billRepository: BillRepository,
        private val shopPreferences: ShopPreferences,
        val printerManager: BluetoothPrinterManager,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(BillHistoryUiState())
        val uiState: StateFlow<BillHistoryUiState> = _uiState.asStateFlow()

        init {
            LoadBills()
        }

        private fun LoadBills() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                billRepository.getAllBills().collectLatest { billsList ->
                    val revenue = billsList.sumOf { it.totalAmount }
                    _uiState.update { state ->
                        val filtered = filterBills(billsList, state.searchQuery)
                        state.copy(
                            bills = billsList,
                            filteredBills = filtered,
                            totalRevenue = revenue,
                            totalBillsCount = billsList.size,
                            isLoading = false,
                        )
                    }
                }
            }
        }

        fun onSearchQueryChanged(query: String) {
            _uiState.update { state ->
                val filtered = filterBills(state.bills, query)
                state.copy(searchQuery = query, filteredBills = filtered)
            }
        }

        private fun filterBills(
            bills: List<Bill>,
            query: String,
        ): List<Bill> {
            if (query.isBlank()) return bills
            return bills.filter { bill ->
                bill.billNumber.contains(query, ignoreCase = true) ||
                    bill.customerName.contains(query, ignoreCase = true) ||
                    bill.customerPhone.contains(query, ignoreCase = true) ||
                    bill.paymentMode.contains(query, ignoreCase = true)
            }
        }

        fun selectBill(bill: Bill) {
            _uiState.update { it.copy(selectedBill = bill) }
        }

        fun clearSelectedBill() {
            _uiState.update { it.copy(selectedBill = null) }
        }

        fun deleteBill(bill: Bill) {
            viewModelScope.launch {
                billRepository.deleteBill(bill.id)
                if (_uiState.value.selectedBill?.id == bill.id) {
                    clearSelectedBill()
                }
            }
        }

        fun rePrintBill(bill: Bill) {
            viewModelScope.launch {
                printerManager.printReceipt(
                    bill = bill,
                    shopName = shopPreferences.shopName,
                    shopAddress = shopPreferences.shopAddress,
                    shopPhone = shopPreferences.shopPhone,
                    upiId = shopPreferences.upiId,
                )
            }
        }
    }
