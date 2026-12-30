package com.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.core.data.local.ShopPreferences
import com.mobile.core.data.model.Bill
import com.mobile.core.data.model.CartItem
import com.mobile.core.data.model.InventoryItem
import com.mobile.core.data.printer.BluetoothPrinterDevice
import com.mobile.core.data.printer.BluetoothPrinterManager
import com.mobile.core.data.printer.PrinterConnectionState
import com.mobile.core.data.repository.BillRepository
import com.mobile.core.data.repository.InventoryRepository
import com.mobile.ui.state.BillingUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BillingViewModel
    @Inject
    constructor(
        private val inventoryRepository: InventoryRepository,
        private val billRepository: BillRepository,
        private val shopPreferences: ShopPreferences,
        val printerManager: BluetoothPrinterManager,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(BillingUiState())
        val uiState: StateFlow<BillingUiState> = _uiState.asStateFlow()

        init {
            loadInventory()
            observePrinterState()
            loadPairedPrinters()
            autoConnectSavedPrinter()
        }

        private fun loadInventory() {
            viewModelScope.launch {
                inventoryRepository.getAllItems().collectLatest { products ->
                    _uiState.update { state ->
                        val filtered =
                            filterProductsList(
                                products = products,
                                query = state.searchQuery,
                                category = state.selectedCategory,
                            )
                        state.copy(
                            availableProducts = products,
                            filteredProducts = filtered,
                        )
                    }
                }
            }
        }

        private fun observePrinterState() {
            viewModelScope.launch {
                printerManager.connectionState.collectLatest { state ->
                    _uiState.update { it.copy(printerState = state) }
                }
            }
            viewModelScope.launch {
                printerManager.connectedDevice.collectLatest { device ->
                    _uiState.update { it.copy(connectedDevice = device) }
                }
            }
            viewModelScope.launch {
                printerManager.statusMessage.collectLatest { msg ->
                    if (!msg.isNullOrBlank()) {
                        _uiState.update { it.copy(toastMessage = msg) }
                    }
                }
            }
        }

        fun loadPairedPrinters() {
            val paired = printerManager.getPairedDevices()
            _uiState.update { it.copy(pairedDevices = paired) }
        }

        private fun autoConnectSavedPrinter() {
            val savedAddress = shopPreferences.printerAddress
            if (!savedAddress.isNullOrBlank() && printerManager.hasBluetoothPermission()) {
                viewModelScope.launch {
                    printerManager.connectToPrinter(savedAddress, isAutoConnect = true)
                }
            }
        }

        fun onSearchQueryChanged(query: String) {
            _uiState.update { state ->
                val filtered =
                    filterProductsList(
                        products = state.availableProducts,
                        query = query,
                        category = state.selectedCategory,
                    )
                state.copy(searchQuery = query, filteredProducts = filtered)
            }
        }

        fun onCategorySelected(category: String) {
            _uiState.update { state ->
                val filtered =
                    filterProductsList(
                        products = state.availableProducts,
                        query = state.searchQuery,
                        category = category,
                    )
                state.copy(selectedCategory = category, filteredProducts = filtered)
            }
        }

        private fun filterProductsList(
            products: List<InventoryItem>,
            query: String,
            category: String,
        ): List<InventoryItem> =
            products.filter { item ->
                val matchesCategory = category == "All" || item.category.equals(category, ignoreCase = true)
                val matchesQuery =
                    query.isBlank() ||
                        item.name.contains(query, ignoreCase = true) ||
                        item.category.contains(query, ignoreCase = true) ||
                        (item.barcode != null && item.barcode!!.contains(query, ignoreCase = true))
                matchesCategory && matchesQuery
            }

        fun getRemainingStock(product: InventoryItem): Double {
            val inCartQty =
                _uiState.value.cartItems
                    .find { it.product.id == product.id }
                    ?.quantity ?: 0.0
            return (product.quantity - inCartQty).coerceAtLeast(0.0)
        }

        fun isWeightedItem(product: InventoryItem): Boolean {
            if (product.pricingType == com.mobile.core.data.model.PricingType.WEIGHT) return true
            val unit = product.unit.lowercase()
            return unit.contains("kg") ||
                unit.contains("g") ||
                unit.contains("gram") ||
                unit.contains("ltr") ||
                unit.contains("liter") ||
                unit == "l"
        }

        fun onProductClick(product: InventoryItem) {
            val remaining = getRemainingStock(product)
            if (remaining <= 0) {
                _uiState.update { it.copy(toastMessage = "${product.name} is Out of Stock!") }
                return
            }

            if (isWeightedItem(product)) {
                _uiState.update { it.copy(weightDialogProduct = product) }
            } else {
                addToCart(product, 1.0)
            }
        }

        fun openWeightSelection(product: InventoryItem) {
            val remaining = getRemainingStock(product)
            if (remaining <= 0) {
                _uiState.update { it.copy(toastMessage = "${product.name} is Out of Stock!") }
                return
            }
            _uiState.update { it.copy(weightDialogProduct = product) }
        }

        fun dismissWeightSelection() {
            _uiState.update { it.copy(weightDialogProduct = null) }
        }

        fun confirmWeightedItem(
            product: InventoryItem,
            weightInKg: Double,
        ) {
            val totalAvailable = product.quantity

            if (weightInKg > totalAvailable) {
                _uiState.update {
                    it.copy(
                        toastMessage = "Cannot add $weightInKg ${product.unit}. Max available stock is $totalAvailable ${product.unit}!",
                    )
                }
                return
            }

            _uiState.update { state ->
                val currentCart = state.cartItems.toMutableList()
                val existingIndex = currentCart.indexOfFirst { it.product.id == product.id }

                if (existingIndex >= 0) {
                    currentCart[existingIndex] =
                        CartItem(
                            product = product,
                            quantity = weightInKg,
                            itemTotal = product.sellingPrice * weightInKg,
                        )
                } else {
                    currentCart.add(
                        CartItem(
                            product = product,
                            quantity = weightInKg,
                            itemTotal = product.sellingPrice * weightInKg,
                        ),
                    )
                }

                recalculateTotals(state.copy(cartItems = currentCart, weightDialogProduct = null))
            }
        }

        fun addToCart(
            product: InventoryItem,
            quantityToAdd: Double = 1.0,
        ) {
            val remaining = getRemainingStock(product)
            if (remaining <= 0) {
                _uiState.update { it.copy(toastMessage = "${product.name} is Out of Stock!") }
                return
            }

            val safeAddQty = if (quantityToAdd > remaining) remaining else quantityToAdd

            _uiState.update { state ->
                val currentCart = state.cartItems.toMutableList()
                val existingIndex = currentCart.indexOfFirst { it.product.id == product.id }

                if (existingIndex >= 0) {
                    val existingItem = currentCart[existingIndex]
                    val newQty = (existingItem.quantity + safeAddQty).coerceAtMost(product.quantity)
                    currentCart[existingIndex] =
                        CartItem(
                            product = product,
                            quantity = newQty,
                            itemTotal = product.sellingPrice * newQty,
                        )
                } else {
                    currentCart.add(
                        CartItem(
                            product = product,
                            quantity = safeAddQty,
                            itemTotal = product.sellingPrice * safeAddQty,
                        ),
                    )
                }

                recalculateTotals(state.copy(cartItems = currentCart))
            }
        }

        fun updateCartQuantity(
            product: InventoryItem,
            newQty: Double,
        ) {
            if (newQty > product.quantity) {
                _uiState.update {
                    it.copy(toastMessage = "Cannot exceed available stock of ${product.quantity} ${product.unit}!")
                }
            }

            val clampedQty = newQty.coerceAtMost(product.quantity)

            _uiState.update { state ->
                val currentCart = state.cartItems.toMutableList()
                val existingIndex = currentCart.indexOfFirst { it.product.id == product.id }

                if (existingIndex >= 0) {
                    if (clampedQty <= 0) {
                        currentCart.removeAt(existingIndex)
                    } else {
                        currentCart[existingIndex] =
                            CartItem(
                                product = product,
                                quantity = clampedQty,
                                itemTotal = product.sellingPrice * clampedQty,
                            )
                    }
                }

                recalculateTotals(state.copy(cartItems = currentCart))
            }
        }

        fun removeFromCart(product: InventoryItem) {
            _uiState.update { state ->
                val updatedCart = state.cartItems.filterNot { it.product.id == product.id }
                recalculateTotals(state.copy(cartItems = updatedCart))
            }
        }

        fun clearCart() {
            _uiState.update { state ->
                recalculateTotals(state.copy(cartItems = emptyList(), customerName = "", customerPhone = ""))
            }
        }

        fun updateCustomerName(name: String) {
            _uiState.update { it.copy(customerName = name) }
        }

        fun updateCustomerPhone(phone: String) {
            _uiState.update { it.copy(customerPhone = phone) }
        }

        fun updatePaymentMode(mode: String) {
            _uiState.update { it.copy(paymentMode = mode) }
        }

        fun updateDiscount(discount: Double) {
            _uiState.update { recalculateTotals(it.copy(discountAmount = discount)) }
        }

        fun updateTaxPercentage(taxPct: Double) {
            _uiState.update { recalculateTotals(it.copy(taxPercentage = taxPct)) }
        }

        private fun recalculateTotals(state: BillingUiState): BillingUiState {
            val subtotal = state.cartItems.sumOf { it.itemTotal }
            val taxAmt = (subtotal - state.discountAmount).coerceAtLeast(0.0) * (state.taxPercentage / 100.0)
            val grandTotal = (subtotal - state.discountAmount + taxAmt).coerceAtLeast(0.0)

            return state.copy(
                subtotal = subtotal,
                taxAmount = taxAmt,
                grandTotal = grandTotal,
            )
        }

        fun showPrinterDialog() {
            loadPairedPrinters()
            _uiState.update { it.copy(isPrinterDialogVisible = true) }
        }

        fun hidePrinterDialog() {
            _uiState.update { it.copy(isPrinterDialogVisible = false) }
        }

        fun connectToPrinterDevice(device: BluetoothPrinterDevice) {
            viewModelScope.launch {
                shopPreferences.printerAddress = device.address
                shopPreferences.printerName = device.name
                val success = printerManager.connectToPrinter(device.address)
                if (success) {
                    _uiState.update { it.copy(isPrinterDialogVisible = false) }
                }
            }
        }

        fun disconnectPrinter() {
            printerManager.disconnect()
            shopPreferences.printerAddress = null
            shopPreferences.printerName = null
        }

        fun generateAndSaveBill(shouldPrint: Boolean = true) {
            val currentState = _uiState.value
            if (currentState.cartItems.isEmpty()) {
                _uiState.update { it.copy(toastMessage = "Cart is empty. Add items to generate bill.") }
                return
            }

            val billNumber = "BN-${System.currentTimeMillis().toString().takeLast(6)}"
            val billPreview =
                Bill(
                    billNumber = billNumber,
                    customerName = currentState.customerName.ifBlank { "Walk-in Customer" },
                    customerPhone = currentState.customerPhone,
                    paymentMode = currentState.paymentMode,
                    subtotal = currentState.subtotal,
                    discount = currentState.discountAmount,
                    tax = currentState.taxAmount,
                    totalAmount = currentState.grandTotal,
                    createdAt = System.currentTimeMillis(),
                    items = currentState.cartItems,
                )

            _uiState.update {
                it.copy(
                    lastGeneratedBill = billPreview,
                    isReceiptDialogVisible = true,
                )
            }
        }

        fun completeSaleWithoutPrint() {
            val targetBill = _uiState.value.lastGeneratedBill ?: return

            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }

                val generatedId = billRepository.createBill(targetBill)
                val savedBill = targetBill.copy(id = generatedId)

                _uiState.update { state ->
                    recalculateTotals(
                        state.copy(
                            isLoading = false,
                            isReceiptDialogVisible = false,
                            lastGeneratedBill = null,
                            cartItems = emptyList(),
                            customerName = "",
                            customerPhone = "",
                            discountAmount = 0.0,
                            toastMessage = "Bill ${savedBill.billNumber} saved & stock updated!",
                        ),
                    )
                }
            }
        }

        fun finalizeBillAndPrint() {
            val targetBill = _uiState.value.lastGeneratedBill ?: return

            // 1. CHECK IF PRINTER IS CONNECTED
            if (printerManager.connectionState.value != PrinterConnectionState.CONNECTED) {
                _uiState.update {
                    it.copy(
                        isPrinterDialogVisible = true,
                        toastMessage = "Printer is disconnected! Please connect thermal printer to print receipt.",
                    )
                }
                return
            }

            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }

                // 2. ATTEMPT PRINT RECEIPT FIRST
                val printResult =
                    printerManager.printReceipt(
                        bill = targetBill,
                        shopName = shopPreferences.shopName,
                        shopAddress = shopPreferences.shopAddress,
                        shopPhone = shopPreferences.shopPhone,
                        upiId = shopPreferences.upiId,
                    )

                if (printResult.isSuccess) {
                    // 3. IF PRINT SUCCEEDED -> SAVE BILL & DEDUCT STOCK IN DB
                    val generatedId = billRepository.createBill(targetBill)
                    val savedBill = targetBill.copy(id = generatedId)

                    // 4. RESET CART & CLOSE RECEIPT POPUP
                    _uiState.update { state ->
                        recalculateTotals(
                            state.copy(
                                isLoading = false,
                                isReceiptDialogVisible = false,
                                lastGeneratedBill = null,
                                cartItems = emptyList(),
                                customerName = "",
                                customerPhone = "",
                                discountAmount = 0.0,
                                toastMessage = "Bill ${savedBill.billNumber} printed & stock updated!",
                            ),
                        )
                    }
                } else {
                    // 5. IF PRINT FAILED -> DO NOT DEDUCT DB, DO NOT CLEAR CART
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            toastMessage = "Print failed: ${printResult.exceptionOrNull()?.message ?: "Unknown error"}. Inventory stock not changed.",
                        )
                    }
                }
            }
        }

        fun printBill(bill: Bill? = _uiState.value.lastGeneratedBill) {
            finalizeBillAndPrint()
        }

        fun dismissReceiptDialog() {
            _uiState.update {
                it.copy(
                    isReceiptDialogVisible = false,
                )
            }
        }

        fun clearToastMessage() {
            _uiState.update { it.copy(toastMessage = null) }
        }
    }
