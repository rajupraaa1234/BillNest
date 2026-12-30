package com.mobile.ui.state

import com.mobile.core.data.model.Bill
import com.mobile.core.data.model.CartItem
import com.mobile.core.data.model.InventoryItem
import com.mobile.core.data.printer.BluetoothPrinterDevice
import com.mobile.core.data.printer.PrinterConnectionState

data class BillingUiState(
    val availableProducts: List<InventoryItem> = emptyList(),
    val filteredProducts: List<InventoryItem> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val cartItems: List<CartItem> = emptyList(),
    val customerName: String = "",
    val customerPhone: String = "",
    val paymentMode: String = "CASH", // CASH, UPI, CARD
    val subtotal: Double = 0.0,
    val taxPercentage: Double = 0.0,
    val taxAmount: Double = 0.0,
    val discountAmount: Double = 0.0,
    val grandTotal: Double = 0.0,
    val printerState: PrinterConnectionState = PrinterConnectionState.DISCONNECTED,
    val connectedDevice: BluetoothPrinterDevice? = null,
    val pairedDevices: List<BluetoothPrinterDevice> = emptyList(),
    val isPrinterDialogVisible: Boolean = false,
    val isReceiptDialogVisible: Boolean = false,
    val weightDialogProduct: InventoryItem? = null,
    val lastGeneratedBill: Bill? = null,
    val isLoading: Boolean = false,
    val toastMessage: String? = null,
)
