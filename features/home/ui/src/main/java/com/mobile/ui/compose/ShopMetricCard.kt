package com.mobile.ui.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mobile.ui.state.HomeUiState
import java.util.Locale

@Composable
fun ShopMetricCard(uiState: HomeUiState = HomeUiState()) {
    val salesFormatted =
        if (uiState.todaysSales % 1.0 == 0.0) {
            "₹${String.format(Locale.getDefault(), "%,.0f", uiState.todaysSales)}"
        } else {
            "₹${String.format(Locale.getDefault(), "%,.2f", uiState.todaysSales)}"
        }
    val billsFormatted = String.format(Locale.getDefault(), "%,d", uiState.todaysBillsCount)
    val stockFormatted = String.format(Locale.getDefault(), "%,d", uiState.totalItemsInStock)
    val lowStockFormatted = String.format(Locale.getDefault(), "%,d", uiState.lowStockCount)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                title = "Today's Sales",
                value = salesFormatted,
                icon = Icons.Default.ShoppingBag,
                iconBg = Color(0xFFE8F5E9),
                iconTint = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "Today's Bills",
                value = billsFormatted,
                icon = Icons.Default.Receipt,
                iconBg = Color(0xFFE3F2FD),
                iconTint = Color(0xFF1976D2),
                modifier = Modifier.weight(1f),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                title = "Items in Stock",
                value = stockFormatted,
                icon = Icons.Default.Inventory2,
                iconBg = Color(0xFFFFF3E0),
                iconTint = Color(0xFFF57C00),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "Low Stock",
                value = lowStockFormatted,
                icon = Icons.Default.Warning,
                iconBg = Color(0xFFFFEBEE),
                iconTint = Color(0xFFD32F2F),
                modifier = Modifier.weight(1f),
            )
        }
    }
}
