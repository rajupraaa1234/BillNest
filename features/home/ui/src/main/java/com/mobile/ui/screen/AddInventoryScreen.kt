package com.mobile.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mobile.core.data.model.PricingType
import com.mobile.ui.viewmodel.AddInventoryViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddInventoryScreen(
    viewModel: AddInventoryViewModel,
    onBackClick: () -> Unit,
    onSaveSuccess: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    val categories = listOf("Grocery", "General", "Medical", "Clothing", "Electronics", "Other")
    val pieceUnits = listOf("Pcs", "Box", "Pack", "Set", "Dozen")
    val weightUnits = listOf("Kg", "Grams", "Litre", "Ml", "Meter")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.editingProductId != null) "Edit Inventory Item" else "Add New Inventory",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1B1F),
                    )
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F9FE))
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Subtitle header
            Text(
                text = "Enter stock details to track your items and prices accurately.",
                fontSize = 13.sp,
                color = Color.Gray,
            )

            // 1. Item Name
            OutlinedTextField(
                value = uiState.name,
                onValueChange = viewModel::onNameChanged,
                label = { Text("Item / Product Name *") },
                placeholder = { Text("e.g. Basmati Rice 5kg / Milk 1L") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = Color(0xFF673AB7),
                    )
                },
                isError = uiState.nameError != null,
                supportingText = {
                    uiState.nameError?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                    }
                },
                singleLine = true,
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF673AB7),
                        focusedLabelColor = Color(0xFF673AB7),
                    ),
                modifier = Modifier.fillMaxWidth(),
            )

            // 2. Category Selection
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1B1F),
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { cat ->
                        val isSelected = uiState.category.equals(cat, ignoreCase = true)
                        Box(
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) Color(0xFF673AB7) else Color.White)
                                    .border(
                                        1.dp,
                                        if (isSelected) Color(0xFF673AB7) else Color.LightGray.copy(alpha = 0.5f),
                                        RoundedCornerShape(20.dp),
                                    ).clickable { viewModel.onCategoryChanged(cat) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else Color.DarkGray,
                            )
                        }
                    }
                }
            }

            // 3. Pricing Model Selection (Piece-wise vs Weight-wise)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Pricing & Stock Type *",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1B1F),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PricingOptionCard(
                        title = "Piece-wise",
                        subtitle = "Cost & price per piece/box",
                        icon = Icons.Default.Widgets,
                        isSelected = uiState.pricingType == PricingType.PIECE,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.onPricingTypeChanged(PricingType.PIECE) },
                    )

                    PricingOptionCard(
                        title = "Weight-wise",
                        subtitle = "Cost & price per kg/litre",
                        icon = Icons.Default.Scale,
                        isSelected = uiState.pricingType == PricingType.WEIGHT,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.onPricingTypeChanged(PricingType.WEIGHT) },
                    )
                }
            }

            // 4. Unit Selection
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text =
                        if (uiState.pricingType ==
                            PricingType.PIECE
                        ) {
                            "Unit Type (Piece)"
                        } else {
                            "Unit Type (Weight / Vol)"
                        },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1B1F),
                )

                val availableUnits = if (uiState.pricingType == PricingType.PIECE) pieceUnits else weightUnits

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    availableUnits.forEach { unit ->
                        val isSelected = uiState.unit.equals(unit, ignoreCase = true)
                        Box(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) Color(0xFFEDE7F6) else Color.White)
                                    .border(
                                        1.5.dp,
                                        if (isSelected) Color(0xFF673AB7) else Color.LightGray.copy(alpha = 0.4f),
                                        RoundedCornerShape(10.dp),
                                    ).clickable { viewModel.onUnitChanged(unit) }
                                    .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = unit,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color(0xFF673AB7) else Color.DarkGray,
                            )
                        }
                    }
                }
            }

            // 5. Cost Price & Selling Price Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Cost Price
                OutlinedTextField(
                    value = uiState.costPrice,
                    onValueChange = viewModel::onCostPriceChanged,
                    label = { Text("Cost Price (₹) *") },
                    placeholder = { Text("0.00") },
                    leadingIcon = {
                        Text(
                            text = "₹",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF673AB7),
                            fontSize = 16.sp,
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = uiState.costPriceError != null,
                    supportingText = {
                        uiState.costPriceError?.let {
                            Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                        }
                    },
                    singleLine = true,
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF673AB7),
                            focusedLabelColor = Color(0xFF673AB7),
                        ),
                    modifier = Modifier.weight(1f),
                )

                // Selling Price
                OutlinedTextField(
                    value = uiState.sellingPrice,
                    onValueChange = viewModel::onSellingPriceChanged,
                    label = { Text("Selling Price (₹) *") },
                    placeholder = { Text("0.00") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Sell,
                            contentDescription = null,
                            tint = Color(0xFF673AB7),
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = uiState.sellingPriceError != null,
                    supportingText = {
                        uiState.sellingPriceError?.let {
                            Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                        }
                    },
                    singleLine = true,
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF673AB7),
                            focusedLabelColor = Color(0xFF673AB7),
                        ),
                    modifier = Modifier.weight(1f),
                )
            }

            // Profit Preview Card
            uiState.profitPerUnit?.let { profit ->
                val margin = uiState.profitPercentage
                val isProfit = profit >= 0
                val accentColor = if (isProfit) Color(0xFF2E7D32) else Color(0xFFC62828)
                val bgColor = if (isProfit) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = bgColor),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = if (isProfit) "Estimated Profit Margin" else "Loss Warning",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = accentColor,
                            )
                            Text(
                                text = "₹${String.format(
                                    java.util.Locale.getDefault(),
                                    "%.2f",
                                    profit,
                                )} per ${uiState.unit}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                            )
                        }
                        margin?.let {
                            Text(
                                text = "${if (isProfit) "+" else ""}${String.format("%.1f", it)}%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                modifier =
                                    Modifier
                                        .background(Color.White, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // 6. Quantity / Stock in Hand
            OutlinedTextField(
                value = uiState.quantity,
                onValueChange = viewModel::onQuantityChanged,
                label = { Text("Stock Quantity (${uiState.unit}) *") },
                placeholder = { Text("e.g. 50") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Numbers,
                        contentDescription = null,
                        tint = Color(0xFF673AB7),
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = uiState.quantityError != null,
                supportingText = {
                    uiState.quantityError?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                    }
                },
                singleLine = true,
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF673AB7),
                        focusedLabelColor = Color(0xFF673AB7),
                    ),
                modifier = Modifier.fillMaxWidth(),
            )

            // 6b. Min Stock Alert Threshold
            OutlinedTextField(
                value = uiState.minStockThreshold,
                onValueChange = viewModel::onMinStockThresholdChanged,
                label = { Text("Low Stock Alert Threshold (${uiState.unit})") },
                placeholder = { Text("e.g. 5") },
                supportingText = { Text("Alert when stock falls below this value") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Numbers,
                        contentDescription = null,
                        tint = Color(0xFFE65100),
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE65100),
                        focusedLabelColor = Color(0xFFE65100),
                    ),
                modifier = Modifier.fillMaxWidth(),
            )

            // 7. Barcode / SKU (Optional)
            OutlinedTextField(
                value = uiState.barcode,
                onValueChange = viewModel::onBarcodeChanged,
                label = { Text("Barcode / Item Code (Optional)") },
                placeholder = { Text("Scan or enter barcode") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.QrCode,
                        contentDescription = null,
                        tint = Color.Gray,
                    )
                },
                singleLine = true,
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF673AB7),
                        focusedLabelColor = Color(0xFF673AB7),
                    ),
                modifier = Modifier.fillMaxWidth(),
            )

            // Error message banner if any
            uiState.errorMessage?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }

            // 8. Save Inventory Button
            Button(
                onClick = {
                    viewModel.saveInventoryItem(onSuccess = onSaveSuccess)
                },
                enabled = !uiState.isLoading,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Save Inventory Item",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PricingOptionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val borderColor = if (isSelected) Color(0xFF673AB7) else Color.LightGray.copy(alpha = 0.4f)
    val backgroundColor = if (isSelected) Color(0xFFEDE7F6) else Color.White

    Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(12.dp))
                .background(backgroundColor)
                .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isSelected) Color(0xFF673AB7) else Color.Gray,
                    modifier = Modifier.size(22.dp),
                )
                if (isSelected) {
                    Box(
                        modifier =
                            Modifier
                                .size(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF673AB7)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color(0xFF673AB7) else Color(0xFF1C1B1F),
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = Color.Gray,
                lineHeight = 12.sp,
            )
        }
    }
}
