package com.mobile.ui.screen

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mobile.core.data.model.CartItem
import com.mobile.core.data.model.InventoryItem
import com.mobile.core.data.printer.PrinterConnectionState
import com.mobile.sdk.compose.R
import com.mobile.ui.compose.BillReceiptDialog
import com.mobile.ui.compose.DeleteConfirmationDialog
import com.mobile.ui.compose.PrinterSelectionDialog
import com.mobile.ui.compose.WeightSelectionDialog
import com.mobile.ui.viewmodel.BillingViewModel
import java.util.Locale
import kotlin.math.roundToInt

private fun formatQuantityString(quantity: Double): String =
    if (quantity % 1.0 == 0.0) {
        quantity.toInt().toString()
    } else {
        String
            .format(Locale.US, "%.3f", quantity)
            .replace(Regex("0+$"), "")
            .replace(Regex("\\.$"), "")
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingScreen(
    viewModel: BillingViewModel,
    shopName: String,
    upiId: String = stringResource(R.string.upId),
    onBackClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onHomeClick: () -> Unit = {},
    onProductsClick: () -> Unit = {},
    onSalesClick: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    fun hideKeyboard() {
        keyboardController?.hide()
        focusManager.clearFocus()
    }

    val categories = listOf("All", "Grocery", "General", "Medical", "Clothing", "Electronics", "Other")
    val paymentModes = listOf("CASH", "UPI", "CARD")

    var isCustomerSectionExpanded by remember { mutableStateOf(false) }
    var cartItemToRemove by remember { mutableStateOf<CartItem?>(null) }
    var isClearCartDialogVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToastMessage()
        }
    }

    Scaffold(
        modifier =
            Modifier
                .fillMaxSize()
                .imePadding(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "New Billing & Sale",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1C1B1F),
                        )
                        Text(
                            text = "Auto Price Calculation & BT Printer",
                            fontSize = 11.sp,
                            color = Color.Gray,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF1C1B1F),
                        )
                    }
                },
                actions = {
                    // Printer Status Icon
                    IconButton(onClick = viewModel::showPrinterDialog) {
                        val isConnected = uiState.printerState == PrinterConnectionState.CONNECTED
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = if (isConnected) Color(0xFF4CAF50) else Color(0xFFF44336),
                                )
                            },
                        ) {
                            Icon(
                                imageVector = if (isConnected) Icons.Default.BluetoothConnected else Icons.Default.BluetoothDisabled,
                                contentDescription = "Thermal Printer",
                                tint = if (isConnected) Color(0xFF2E7D32) else Color.DarkGray,
                            )
                        }
                    }

                    // History Icon
                    IconButton(onClick = onHistoryClick) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Bill History",
                            tint = Color(0xFF673AB7),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
            )
        },
        bottomBar = {
            com.mobile.ui.compose.AppNavigationBar(
                currentTab = com.mobile.ui.compose.BottomNavTab.BILLING,
                onHomeClick = onHomeClick,
                onProductsClick = onProductsClick,
                onBillingClick = {},
                onSalesClick = onSalesClick,
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F9FE))
                    .padding(innerPadding),
        ) {
            // Main Content: Products Column & Active Cart Sheet
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .weight(1f),
            ) {
                // Search Input
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChanged,
                    placeholder = { Text("Search product name or scan barcode...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = Color.Gray,
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions =
                        KeyboardActions(
                            onSearch = { hideKeyboard() },
                            onDone = { hideKeyboard() },
                        ),
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF673AB7),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                        ),
                    shape = RoundedCornerShape(12.dp),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                )

                // Category Filters
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding =
                        androidx.compose.foundation.layout
                            .PaddingValues(horizontal = 16.dp),
                ) {
                    items(categories) { category ->
                        val isSelected = uiState.selectedCategory.equals(category, ignoreCase = true)
                        Box(
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) Color(0xFF673AB7) else Color.White)
                                    .border(
                                        1.dp,
                                        if (isSelected) Color(0xFF673AB7) else Color.LightGray.copy(alpha = 0.5f),
                                        RoundedCornerShape(16.dp),
                                    ).clickable {
                                        hideKeyboard()
                                        viewModel.onCategorySelected(category)
                                    }.padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = category,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color.DarkGray,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Product Selection List
                if (uiState.filteredProducts.isEmpty()) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text =
                                if (uiState.availableProducts.isEmpty()) {
                                    "No products in inventory yet.\nPlease add items in Products section."
                                } else {
                                    "No items match search"
                                },
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        contentPadding =
                            androidx.compose.foundation.layout.PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 8.dp,
                            ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(
                            items = uiState.filteredProducts,
                            key = { it.id },
                        ) { product ->
                            val remainingStock = viewModel.getRemainingStock(product)
                            val isWeighted = viewModel.isWeightedItem(product)
                            BillingProductCard(
                                product = product,
                                remainingStock = remainingStock,
                                isWeighted = isWeighted,
                                onAddClick = {
                                    hideKeyboard()
                                    viewModel.onProductClick(product)
                                },
                            )
                        }
                    }
                }
            }

            // Bottom Section: Cart Items & Calculations Sheet
            Surface(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .imePadding(),
                color = Color.White,
                shadowElevation = 12.dp,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Cart Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = Color(0xFF673AB7),
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Current Bill (${uiState.cartItems.size} items)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1B1F),
                            )
                        }

                        if (uiState.cartItems.isNotEmpty()) {
                            Text(
                                text = "Clear Cart",
                                fontSize = 12.sp,
                                color = Color.Red,
                                fontWeight = FontWeight.SemiBold,
                                modifier =
                                    Modifier.clickable {
                                        hideKeyboard()
                                        isClearCartDialogVisible = true
                                    },
                            )
                        }
                    }

                    HorizontalDivider()

                    // Cart Line Items List (Scrollable if multiple)
                    if (uiState.cartItems.isEmpty()) {
                        Text(
                            text = "Tap '+ Add' on items above to add to cart.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    } else {
                        LazyColumn(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(130.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(
                                items = uiState.cartItems,
                                key = { it.product.id },
                            ) { cartItem ->
                                val isWeighted = viewModel.isWeightedItem(cartItem.product)
                                CartItemRow(
                                    cartItem = cartItem,
                                    isWeighted = isWeighted,
                                    onQuantityChange = { newQty ->
                                        hideKeyboard()
                                        viewModel.updateCartQuantity(cartItem.product, newQty)
                                    },
                                    onEditWeight = {
                                        hideKeyboard()
                                        viewModel.openWeightSelection(cartItem.product)
                                    },
                                    onRemove = {
                                        hideKeyboard()
                                        cartItemToRemove = cartItem
                                    },
                                )
                            }
                        }
                    }

                    HorizontalDivider()

                    // Expandable Customer & Payment Mode Section
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    hideKeyboard()
                                    isCustomerSectionExpanded = !isCustomerSectionExpanded
                                },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (uiState.customerName.isNotBlank()) "Customer: ${uiState.customerName} (${uiState.paymentMode})" else "Customer Details & Payment Mode",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF673AB7),
                        )
                        Text(
                            text = if (isCustomerSectionExpanded) "▲ Hide" else "▼ Edit",
                            fontSize = 11.sp,
                            color = Color.Gray,
                        )
                    }

                    AnimatedVisibility(visible = isCustomerSectionExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedTextField(
                                    value = uiState.customerName,
                                    onValueChange = viewModel::updateCustomerName,
                                    placeholder = { Text("Customer Name") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    shape = RoundedCornerShape(8.dp),
                                )
                                OutlinedTextField(
                                    value = uiState.customerPhone,
                                    onValueChange = viewModel::updateCustomerPhone,
                                    placeholder = { Text("Phone Number") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions =
                                        KeyboardOptions(
                                            keyboardType = KeyboardType.Phone,
                                            imeAction = ImeAction.Done,
                                        ),
                                    keyboardActions =
                                        KeyboardActions(
                                            onDone = { hideKeyboard() },
                                        ),
                                    shape = RoundedCornerShape(8.dp),
                                )
                            }

                            // Payment Mode Selector
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Payment:", fontSize = 12.sp, color = Color.Gray)
                                paymentModes.forEach { mode ->
                                    val isSelected = uiState.paymentMode == mode
                                    Box(
                                        modifier =
                                            Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) Color(0xFF673AB7) else Color(0xFFF8F9FE))
                                                .border(
                                                    1.dp,
                                                    if (isSelected) Color(0xFF673AB7) else Color.LightGray,
                                                    RoundedCornerShape(8.dp),
                                                ).clickable {
                                                    hideKeyboard()
                                                    viewModel.updatePaymentMode(mode)
                                                }.padding(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            text = mode,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else Color.DarkGray,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Real-Time Total & Checkout Action Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Grand Total", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                text = "₹${String.format(Locale.getDefault(), "%.2f", uiState.grandTotal)}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32),
                            )
                        }

                        Button(
                            onClick = {
                                hideKeyboard()
                                viewModel.generateAndSaveBill(shouldPrint = true)
                            },
                            enabled = uiState.cartItems.isNotEmpty() && !uiState.isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Print,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Generate & Print Bill",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Weight Selection Dialog
    uiState.weightDialogProduct?.let { product ->
        val inCartQty = uiState.cartItems.find { it.product.id == product.id }?.quantity ?: 0.0
        WeightSelectionDialog(
            product = product,
            maxAvailableStock = product.quantity,
            initialQuantity = if (inCartQty > 0) inCartQty else 0.5,
            onConfirm = { weightInKg ->
                viewModel.confirmWeightedItem(product, weightInKg)
            },
            onDismiss = viewModel::dismissWeightSelection,
        )
    }

    // Printer Selection Dialog
    if (uiState.isPrinterDialogVisible) {
        PrinterSelectionDialog(
            connectionState = uiState.printerState,
            connectedDevice = uiState.connectedDevice,
            pairedDevices = uiState.pairedDevices,
            onRefreshClick = viewModel::loadPairedPrinters,
            onConnectDevice = viewModel::connectToPrinterDevice,
            onDisconnectClick = viewModel::disconnectPrinter,
            onDismiss = viewModel::hidePrinterDialog,
        )
    }

    // Bill Success Receipt Dialog
    if (uiState.isReceiptDialogVisible && uiState.lastGeneratedBill != null) {
        BillReceiptDialog(
            bill = uiState.lastGeneratedBill!!,
            shopName = shopName,
            upiId = upiId,
            onPrintClick = { viewModel.printBill() },
            onSaveWithoutPrint = { viewModel.completeSaleWithoutPrint() },
            onDismiss = viewModel::dismissReceiptDialog,
        )
    }

    // Clear Cart Confirmation Dialog
    if (isClearCartDialogVisible) {
        DeleteConfirmationDialog(
            title = "Clear Cart",
            message = "Are you sure you want to clear all items from the current bill?",
            confirmButtonText = "Clear All",
            onConfirm = {
                viewModel.clearCart()
                isClearCartDialogVisible = false
            },
            onDismiss = { isClearCartDialogVisible = false },
        )
    }

    // Remove Cart Item Confirmation Dialog
    cartItemToRemove?.let { cartItem ->
        DeleteConfirmationDialog(
            title = "Remove Item",
            message = "Are you sure you want to remove '${cartItem.product.name}' from the bill?",
            confirmButtonText = "Remove",
            onConfirm = {
                viewModel.removeFromCart(cartItem.product)
                cartItemToRemove = null
            },
            onDismiss = { cartItemToRemove = null },
        )
    }
}

@Composable
private fun BillingProductCard(
    product: InventoryItem,
    remainingStock: Double,
    isWeighted: Boolean,
    onAddClick: () -> Unit,
) {
    val isOutOfStock = remainingStock <= 0.0

    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(enabled = !isOutOfStock, onClick = onAddClick),
        shape = RoundedCornerShape(12.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = if (isOutOfStock) Color(0xFFFAFAFA) else Color.White,
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isOutOfStock) 0.dp else 1.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = product.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOutOfStock) Color.Gray else Color(0xFF1C1B1F),
                    )
                    if (isWeighted) {
                        Box(
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFE0F2F1))
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "Weighted",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00796B),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "₹${String.format(Locale.getDefault(), "%.2f", product.sellingPrice)} / ${product.unit}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOutOfStock) Color.Gray else Color(0xFF2E7D32),
                    )
                    Text("•", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text =
                            if (isOutOfStock) {
                                "Out of Stock (0 ${product.unit})"
                            } else {
                                "Stock: ${formatQuantityString(
                                    remainingStock,
                                )} ${product.unit}"
                            },
                        fontSize = 11.sp,
                        fontWeight = if (isOutOfStock || remainingStock <= 5) FontWeight.Bold else FontWeight.Normal,
                        color = if (isOutOfStock || remainingStock <= 5) Color(0xFFC62828) else Color.Gray,
                    )
                }
            }

            Button(
                onClick = onAddClick,
                enabled = !isOutOfStock,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEDE7F6),
                        disabledContainerColor = Color(0xFFEEEEEE),
                    ),
                contentPadding =
                    androidx.compose.foundation.layout
                        .PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp),
            ) {
                Icon(
                    imageVector = if (isWeighted) Icons.Default.Scale else Icons.Default.Add,
                    contentDescription = "Add",
                    tint = if (isOutOfStock) Color.Gray else Color(0xFF673AB7),
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text =
                        if (isOutOfStock) {
                            "Out of Stock"
                        } else if (isWeighted) {
                            "+ Weight"
                        } else {
                            "+ Add"
                        },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOutOfStock) Color.Gray else Color(0xFF673AB7),
                )
            }
        }
    }
}

@Composable
private fun CartItemRow(
    cartItem: CartItem,
    isWeighted: Boolean,
    onQuantityChange: (Double) -> Unit,
    onEditWeight: () -> Unit,
    onRemove: () -> Unit,
) {
    val unitLower = cartItem.product.unit.lowercase()
    val isVolume = unitLower.contains("ltr") || unitLower.contains("liter") || unitLower == "l"
    val smallUnit = if (isVolume) "ml" else "g"

    val displayQtyStr =
        if (isWeighted && cartItem.quantity < 1.0) {
            "${(cartItem.quantity * 1000).roundToInt()} $smallUnit"
        } else {
            "${formatQuantityString(cartItem.quantity)} ${cartItem.product.unit}"
        }

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF8F9FE))
                .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier =
                Modifier
                    .weight(1.2f)
                    .clickable(enabled = isWeighted, onClick = onEditWeight),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = cartItem.product.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1B1F),
                )
                if (isWeighted) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Weight",
                        tint = Color(0xFF00796B),
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            Text(
                text = "₹${String.format(
                    Locale.getDefault(),
                    "%.2f",
                    cartItem.product.sellingPrice,
                )} / ${cartItem.product.unit}",
                fontSize = 11.sp,
                color = Color.Gray,
            )
        }

        // Quantity +/- selector
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable {
                            val step = if (isWeighted) 0.1 else 1.0
                            onQuantityChange(cartItem.quantity - step)
                        },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease",
                    modifier = Modifier.size(14.dp),
                    tint = Color.DarkGray,
                )
            }

            Text(
                text = displayQtyStr,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF673AB7),
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(enabled = isWeighted, onClick = onEditWeight)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
            )

            val canIncrease = cartItem.quantity < cartItem.product.quantity
            Box(
                modifier =
                    Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (canIncrease) Color(0xFFEDE7F6) else Color(0xFFEEEEEE))
                        .clickable(enabled = canIncrease) {
                            val step = if (isWeighted) 0.1 else 1.0
                            onQuantityChange(cartItem.quantity + step)
                        },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase",
                    modifier = Modifier.size(14.dp),
                    tint = if (canIncrease) Color(0xFF673AB7) else Color.Gray,
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Item total & delete icon
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "₹${String.format(Locale.getDefault(), "%.2f", cartItem.itemTotal)}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32),
            )

            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(24.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Remove",
                    tint = Color.Red,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
