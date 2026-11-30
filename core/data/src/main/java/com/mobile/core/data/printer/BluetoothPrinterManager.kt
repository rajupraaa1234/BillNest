package com.mobile.core.data.printer

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.mobile.core.data.model.Bill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

enum class PrinterConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

data class BluetoothPrinterDevice(
    val name: String,
    val address: String,
    val isPaired: Boolean = true
)

@Singleton
class BluetoothPrinterManager @Inject constructor(
    private val context: Context
) {

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        BluetoothAdapter.getDefaultAdapter()
    }

    private var socket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null

    private val _connectionState = MutableStateFlow(PrinterConnectionState.DISCONNECTED)
    val connectionState: StateFlow<PrinterConnectionState> = _connectionState.asStateFlow()

    private val _connectedDevice = MutableStateFlow<BluetoothPrinterDevice?>(null)
    val connectedDevice: StateFlow<BluetoothPrinterDevice?> = _connectedDevice.asStateFlow()

    private val _statusMessage = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val statusMessage: SharedFlow<String> = _statusMessage.asSharedFlow()

    // Standard Serial Port Profile (SPP) UUID
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    fun isBluetoothSupported(): Boolean = bluetoothAdapter != null

    fun isBluetoothEnabled(): Boolean = bluetoothAdapter?.isEnabled == true

    fun hasBluetoothPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.BLUETOOTH
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    @SuppressLint("MissingPermission")
    fun getPairedDevices(): List<BluetoothPrinterDevice> {
        if (!hasBluetoothPermission() || bluetoothAdapter == null) return emptyList()

        return try {
            bluetoothAdapter?.bondedDevices?.map { device ->
                BluetoothPrinterDevice(
                    name = device.name ?: "Unknown Device",
                    address = device.address,
                    isPaired = true
                )
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun connectToPrinter(deviceAddress: String, isAutoConnect: Boolean = false): Boolean = withContext(Dispatchers.IO) {
        if (!hasBluetoothPermission()) {
            if (!isAutoConnect) _statusMessage.tryEmit("Bluetooth permission is required")
            _connectionState.value = PrinterConnectionState.ERROR
            return@withContext false
        }

        try {
            _connectionState.value = PrinterConnectionState.CONNECTING
            if (!isAutoConnect) _statusMessage.tryEmit("Connecting to thermal printer...")

            disconnect() // Close any existing socket

            val device: BluetoothDevice = bluetoothAdapter?.getRemoteDevice(deviceAddress)
                ?: throw Exception("Bluetooth device not found")

            bluetoothAdapter?.cancelDiscovery()

            socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket?.connect()
            outputStream = socket?.outputStream

            val printerDevice = BluetoothPrinterDevice(
                name = device.name ?: "Niyama BT-58",
                address = device.address
            )
            _connectedDevice.value = printerDevice
            _connectionState.value = PrinterConnectionState.CONNECTED
            if (!isAutoConnect) _statusMessage.tryEmit("Connected to ${printerDevice.name}")
            true
        } catch (e: Exception) {
            disconnect()
            _connectionState.value = PrinterConnectionState.ERROR
            if (!isAutoConnect) _statusMessage.tryEmit("Connection failed: ${e.localizedMessage}")
            false
        }
    }

    fun disconnect() {
        try {
            outputStream?.close()
            socket?.close()
        } catch (_: Exception) {
        } finally {
            outputStream = null
            socket = null
            _connectedDevice.value = null
            _connectionState.value = PrinterConnectionState.DISCONNECTED
        }
    }

    private fun formatReceiptQuantity(item: com.mobile.core.data.model.CartItem): String {
        val qty = item.quantity
        val unitStr = item.product.unit
        val unitLower = unitStr.lowercase()
        val isVolume = unitLower.contains("ltr") || unitLower.contains("liter") || unitLower == "l"
        val isWeight = unitLower.contains("kg") || unitLower == "g" || unitLower.contains("gram") || isVolume

        return if (isWeight && qty < 1.0) {
            val smallUnit = if (isVolume) "ml" else "g"
            "${(qty * 1000).roundToInt()}$smallUnit"
        } else if (qty % 1.0 == 0.0) {
            "${qty.toInt()}$unitStr"
        } else {
            val formattedNumber = String.format(Locale.US, "%.3f", qty)
                .replace(Regex("0+$"), "")
                .replace(Regex("\\.$"), "")
            "$formattedNumber$unitStr"
        }
    }

    suspend fun printReceipt(
        bill: Bill,
        shopName: String,
        shopAddress: String = "",
        shopPhone: String = ""
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (_connectionState.value != PrinterConnectionState.CONNECTED || outputStream == null) {
            return@withContext Result.failure(Exception("Printer is not connected"))
        }

        return@withContext try {
            val bytes = generateESCPSBillData(bill, shopName, shopAddress, shopPhone)
            outputStream?.write(bytes)
            outputStream?.flush()
            _statusMessage.tryEmit("Bill printed successfully!")
            Result.success(Unit)
        } catch (e: Exception) {
            _statusMessage.tryEmit("Print error: ${e.localizedMessage}")
            Result.failure(e)
        }
    }

    /**
     * Format receipt data using ESC/POS thermal commands (58mm width = 32 chars line limit)
     */
    private fun generateESCPSBillData(
        bill: Bill,
        shopName: String,
        shopAddress: String,
        shopPhone: String
    ): ByteArray {
        val byteArray = mutableListOf<Byte>()

        fun writeBytes(vararg bytes: Byte) {
            byteArray.addAll(bytes.toList())
        }

        fun writeString(str: String) {
            byteArray.addAll(str.toByteArray(Charsets.UTF_8).toList())
        }

        fun writeLine(str: String) {
            writeString(str + "\n")
        }

        fun writeEmptyLine() {
            writeString("\n")
        }

        // ESC/POS Commands
        val ESC: Byte = 0x1B
        val GS: Byte = 0x1D

        // Initialize Printer
        writeBytes(ESC, '@'.code.toByte())

        // --- HEADER (CENTER ALIGNED) ---
        writeBytes(ESC, 'a'.code.toByte(), 1) // Align Center

        // Shop Name - Bold & Double Size
        writeBytes(ESC, 'E'.code.toByte(), 1) // Bold ON
        writeBytes(GS, '!'.code.toByte(), 0x11) // Double width + height
        writeLine(shopName.ifBlank { "BILLNEST STORE" })

        // Normal Size for subtitle
        writeBytes(GS, '!'.code.toByte(), 0x00) // Reset size
        writeBytes(ESC, 'E'.code.toByte(), 0) // Bold OFF

        if (shopAddress.isNotBlank()) {
            writeLine(shopAddress)
        }
        if (shopPhone.isNotBlank()) {
            writeLine("Ph: $shopPhone")
        }

        writeLine("--------------------------------") // 32 dashes

        // --- BILL DETAILS (LEFT ALIGNED) ---
        writeBytes(ESC, 'a'.code.toByte(), 0) // Align Left

        val dateFormat = SimpleDateFormat("dd/MM/yyyy  hh:mm a", Locale.getDefault())
        val formattedDate = dateFormat.format(Date(bill.createdAt))

        writeLine("Bill No : ${bill.billNumber}")
        writeLine("Date    : $formattedDate")
        if (bill.customerName.isNotBlank() && bill.customerName != "Walk-in Customer") {
            writeLine("Customer: ${bill.customerName}")
        }
        if (bill.customerPhone.isNotBlank()) {
            writeLine("Phone   : ${bill.customerPhone}")
        }

        writeLine("--------------------------------")

        // --- ITEM TABLE HEADER (32 Chars) ---
        // Layout: Item (14) Qty (4) Rate (6) Amt (8)
        val headerStr = String.format(Locale.getDefault(), "%-14s %3s %6s %6s", "Item", "Qty", "Rate", "Total")
        writeBytes(ESC, 'E'.code.toByte(), 1) // Bold ON
        writeLine(headerStr)
        writeBytes(ESC, 'E'.code.toByte(), 0) // Bold OFF
        writeLine("--------------------------------")

        // --- ITEMS ---
        for (item in bill.items) {
            val name = if (item.product.name.length > 14) {
                item.product.name.substring(0, 14)
            } else {
                item.product.name
            }
            val qtyStr = formatReceiptQuantity(item)
            val rateStr = String.format(Locale.getDefault(), "%.1f", item.product.sellingPrice)
            val amtStr = String.format(Locale.getDefault(), "%.1f", item.itemTotal)

            val line = String.format(Locale.getDefault(), "%-14s %3s %6s %6s", name, qtyStr, rateStr, amtStr)
            writeLine(line)
        }

        writeLine("--------------------------------")

        // --- TOTALS (RIGHT ALIGNED / BOLD) ---
        writeBytes(ESC, 'a'.code.toByte(), 2) // Align Right
        writeLine(String.format(Locale.getDefault(), "Subtotal: Rs.%.2f", bill.subtotal))
        if (bill.discount > 0) {
            writeLine(String.format(Locale.getDefault(), "Discount: -Rs.%.2f", bill.discount))
        }
        if (bill.tax > 0) {
            writeLine(String.format(Locale.getDefault(), "Tax: +Rs.%.2f", bill.tax))
        }

        writeBytes(ESC, 'E'.code.toByte(), 1) // Bold ON
        writeBytes(GS, '!'.code.toByte(), 0x01) // Double height
        writeLine(String.format(Locale.getDefault(), "TOTAL: Rs.%.2f", bill.totalAmount))
        writeBytes(GS, '!'.code.toByte(), 0x00) // Reset size
        writeBytes(ESC, 'E'.code.toByte(), 0) // Bold OFF

        writeBytes(ESC, 'a'.code.toByte(), 0) // Align Left
        writeLine("Payment : ${bill.paymentMode}")
        writeLine("--------------------------------")

        // --- FOOTER (CENTER ALIGNED) ---
        writeBytes(ESC, 'a'.code.toByte(), 1) // Align Center
        writeLine("Thank You! Visit Again")
        writeLine("Powered by BillNest POS")

        // Paper Feed & Line breaks
        writeEmptyLine()
        writeEmptyLine()
        writeEmptyLine()

        return byteArray.toByteArray()
    }
}
