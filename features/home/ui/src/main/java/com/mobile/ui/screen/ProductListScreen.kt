package com.mobile.ui.screen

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mobile.core.data.model.InventoryItem
import com.mobile.core.data.model.PricingType
import com.mobile.ui.compose.AppNavigationBar
import com.mobile.ui.compose.BottomNavTab
import com.mobile.ui.compose.DeleteConfirmationDialog
import com.mobile.ui.viewmodel.ProductListViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    viewModel: ProductListViewModel,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit = {},
    onBillingClick: () -> Unit = {},
    onSalesClick: () -> Unit = {},
    onAddProductClick: () -> Unit,
    onEditProductClick: (Int) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    var productToDelete by remember { mutableStateOf<InventoryItem?>(null) }

    val categories = listOf("All", "Grocery", "General", "Medical", "Clothing", "Electronics", "Other")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Products & Catalog",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1C1B1F),
                        )
                        Text(
                            text = "Analyze pricing, margin & stock details",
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
                    IconButton(onClick = onAddProductClick) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Product",
                            tint = Color(0xFF673AB7),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
            )
        },
        bottomBar = {
            AppNavigationBar(
                currentTab = BottomNavTab.PRODUCTS,
                onHomeClick = onHomeClick,
                onProductsClick = {},
                onBillingClick = onBillingClick,
                onSalesClick = onSalesClick,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddProductClick,
                containerColor = Color(0xFF673AB7),
                contentColor = Color.White,
                shape = CircleShape,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add Product",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F9FE))
                    .padding(innerPadding),
        ) {
            // Analytics Overview Cards Row
            LazyRow(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding =
                    androidx.compose.foundation.layout
                        .PaddingValues(horizontal = 16.dp),
            ) {
                item {
                    AnalyticsCard(
                        title = "Total Products",
                        value = uiState.totalProductsCount.toString(),
                        subtitle = "Items in catalog",
                        icon = Icons.Default.Category,
                        containerColor = Color(0xFF673AB7),
                        contentColor = Color.White,
                    )
                }

                item {
                    AnalyticsCard(
                        title = "Stock Value",
                        value = "₹${String.format(Locale.getDefault(), "%.2f", uiState.totalStockValue)}",
                        subtitle = "Selling value",
                        icon = Icons.Default.Analytics,
                        containerColor = Color(0xFF1565C0),
                        contentColor = Color.White,
                    )
                }

                item {
                    AnalyticsCard(
                        title = "Expected Profit",
                        value = "₹${String.format(Locale.getDefault(), "%.2f", uiState.totalPotentialProfit)}",
                        subtitle = "Avg Margin: ${String.format(
                            Locale.getDefault(),
                            "%.1f",
                            uiState.averageMarginPercentage,
                        )}%",
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        containerColor = Color(0xFF2E7D32),
                        contentColor = Color.White,
                    )
                }
            }

            // Search Input
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                placeholder = { Text("Search by name, category, or barcode...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = Color.Gray,
                    )
                },
                singleLine = true,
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
                        .padding(horizontal = 16.dp),
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Category Filter Chips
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
                                ).clickable { viewModel.onCategorySelected(category) }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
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

            Spacer(modifier = Modifier.height(12.dp))

            // Products List / Loading / Empty
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = Color(0xFF673AB7))
                }
            } else if (uiState.filteredProducts.isEmpty()) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEDE7F6)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = null,
                                tint = Color(0xFF673AB7),
                                modifier = Modifier.size(36.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "No Products Found",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1C1B1F),
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text =
                                if (uiState.products.isEmpty()) {
                                    "Add products to view selling price, cost price, and profitability breakdown."
                                } else {
                                    "No products match your search or filter criteria."
                                },
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding =
                        androidx.compose.foundation.layout.PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 80.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(
                        items = uiState.filteredProducts,
                        key = { it.id },
                    ) { product ->
                        ProductItemCard(
                            product = product,
                            onClick = { viewModel.onProductSelected(product) },
                        )
                    }
                }
            }
        }
    }

    // Product Details Bottom Sheet Modal
    uiState.selectedProduct?.let { product ->
        ProductDetailsBottomSheet(
            product = product,
            onDismiss = viewModel::onDismissDetails,
            onEditClick = {
                viewModel.onDismissDetails()
                onEditProductClick(product.id)
            },
            onDeleteClick = { productToDelete = product },
        )
    }

    // Delete Confirmation Dialog
    productToDelete?.let { product ->
        DeleteConfirmationDialog(
            title = "Delete Product",
            message = "Are you sure you want to delete '${product.name}'? This action cannot be undone.",
            confirmButtonText = "Delete",
            onConfirm = {
                viewModel.deleteProduct(product)
                viewModel.onDismissDetails()
                productToDelete = null
            },
            onDismiss = { productToDelete = null },
        )
    }
}

@Composable
private fun AnalyticsCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier.width(160.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    color = contentColor.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Medium,
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp),
                )
            }

            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
            )

            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = contentColor.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun ProductItemCard(
    product: InventoryItem,
    onClick: () -> Unit,
) {
    val profitPerUnit = product.sellingPrice - product.costPrice
    val marginPercent = if (product.costPrice > 0) (profitPerUnit / product.costPrice) * 100 else 0.0
    val isProfit = profitPerUnit >= 0

    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header: Name, Category, Pricing Type & Profit Margin Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1B1F),
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = product.category,
                            fontSize = 11.sp,
                            color = Color.Gray,
                        )

                        Text(text = "•", fontSize = 11.sp, color = Color.Gray)

                        val isPiece = product.pricingType == PricingType.PIECE
                        val badgeBg = if (isPiece) Color(0xFFEDE7F6) else Color(0xFFE0F2F1)
                        val badgeColor = if (isPiece) Color(0xFF673AB7) else Color(0xFF00796B)

                        Box(
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(badgeBg)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = product.pricingType.displayName,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = badgeColor,
                            )
                        }
                    }
                }

                // Margin Badge
                val marginBg = if (isProfit) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                val marginColor = if (isProfit) Color(0xFF2E7D32) else Color(0xFFC62828)

                Box(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(marginBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "${if (isProfit) "+" else ""}${String.format(
                            Locale.getDefault(),
                            "%.1f",
                            marginPercent,
                        )}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = marginColor,
                    )
                }
            }

            // Key Financial Metrics Grid
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF8F9FE))
                        .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Cost Price
                Column {
                    Text(text = "Cost Price", fontSize = 10.sp, color = Color.Gray)
                    Text(
                        text = "₹${String.format(Locale.getDefault(), "%.2f", product.costPrice)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.DarkGray,
                    )
                }

                // Selling Price
                Column {
                    Text(text = "Selling Price", fontSize = 10.sp, color = Color.Gray)
                    Text(
                        text = "₹${String.format(Locale.getDefault(), "%.2f", product.sellingPrice)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                    )
                }

                // Profit / Unit
                Column {
                    Text(text = "Profit/Unit", fontSize = 10.sp, color = Color.Gray)
                    Text(
                        text = "₹${String.format(Locale.getDefault(), "%.2f", profitPerUnit)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isProfit) Color(0xFF2E7D32) else Color(0xFFC62828),
                    )
                }

                // Stock Quantity
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Quantity", fontSize = 10.sp, color = Color.Gray)
                    Text(
                        text = "${product.quantity} ${product.unit}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF673AB7),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductDetailsBottomSheet(
    product: InventoryItem,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val profitPerUnit = product.sellingPrice - product.costPrice
    val marginPercent = if (product.costPrice > 0) (profitPerUnit / product.costPrice) * 100 else 0.0
    val totalStockVal = product.quantity * product.sellingPrice
    val totalPotentialProfit = product.quantity * profitPerUnit
    val isProfit = profitPerUnit >= 0

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val formattedDate = remember(product.createdAt) { dateFormat.format(Date(product.createdAt)) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header with Close & Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1B1F),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp),
                    ) {
                        Text(
                            text = product.category,
                            fontSize = 12.sp,
                            color = Color.Gray,
                        )
                        Text(text = "•", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            text = product.pricingType.displayName,
                            fontSize = 12.sp,
                            color = Color(0xFF673AB7),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            HorizontalDivider()

            // Key Financial Metrics Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = if (isProfit) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                    ),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Profit Margin / Unit",
                            fontSize = 11.sp,
                            color = if (isProfit) Color(0xFF2E7D32) else Color(0xFFC62828),
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "₹${String.format(Locale.getDefault(), "%.2f", profitPerUnit)} / ${product.unit}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isProfit) Color(0xFF2E7D32) else Color(0xFFC62828),
                        )
                    }

                    Box(
                        modifier =
                            Modifier
                                .background(Color.White, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "${if (isProfit) "+" else ""}${String.format(
                                Locale.getDefault(),
                                "%.1f",
                                marginPercent,
                            )}%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isProfit) Color(0xFF2E7D32) else Color(0xFFC62828),
                        )
                    }
                }
            }

            // Detailed Breakdown Grid
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Product Financial Analysis",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C1B1F),
                )

                DetailRow(
                    label = "Cost Price (Buying)",
                    value = "₹${String.format(Locale.getDefault(), "%.2f", product.costPrice)} per ${product.unit}",
                    icon = Icons.Default.Sell,
                )

                DetailRow(
                    label = "Selling Price (MRP/Sale)",
                    value = "₹${String.format(Locale.getDefault(), "%.2f", product.sellingPrice)} per ${product.unit}",
                    icon = Icons.Default.Sell,
                )

                DetailRow(
                    label = "Current Stock Quantity",
                    value = "${product.quantity} ${product.unit}",
                    icon = Icons.Default.Numbers,
                )

                DetailRow(
                    label = "Total Stock Valuation",
                    value = "₹${String.format(Locale.getDefault(), "%.2f", totalStockVal)}",
                    icon = Icons.Default.Analytics,
                )

                DetailRow(
                    label = "Potential Profit on Stock",
                    value = "₹${String.format(Locale.getDefault(), "%.2f", totalPotentialProfit)}",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                )

                if (!product.barcode.isNullOrBlank()) {
                    DetailRow(
                        label = "Barcode / SKU",
                        value = product.barcode.orEmpty(),
                        icon = Icons.Default.QrCode,
                    )
                }

                DetailRow(
                    label = "Added On",
                    value = formattedDate,
                    icon = Icons.Default.Inventory2,
                )
            }

            // Action Buttons (Edit & Delete)
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.material3.OutlinedButton(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Product",
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Product")
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.background(Color(0xFFFFEBEE), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Product",
                        tint = Color.Red,
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFF8F9FE))
                .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF673AB7),
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color.Gray,
            )
        }

        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1C1B1F),
        )
    }
}
