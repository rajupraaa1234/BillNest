package com.mobile.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mobile.sdk.compose.R
import com.mobile.sdk.compose.theme.Dimens

@Suppress("FunctionName")
@Composable
fun QuickActionGrid(
    onQuickActionClick: () -> Unit = {},
    onInventoryClick: () -> Unit = {},
    onProductsClick: () -> Unit = {},
    onBillHistoryClick: () -> Unit = {},
    onLowStockClick: () -> Unit = {},
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.cornerLarge),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier.padding(Dimens.paddingLarge),
            verticalArrangement = Arrangement.spacedBy(Dimens.paddingLarge),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                ActionItem(title = stringResource(R.string.action_products), icon = Icons.Default.Category, onClick = onProductsClick)
                ActionItem(title = stringResource(R.string.action_inventory), icon = Icons.Default.Inventory2, onClick = onInventoryClick)
                ActionItem(title = stringResource(R.string.action_sales_history), icon = Icons.Default.Analytics, onClick = onBillHistoryClick)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                ActionItem(title = stringResource(R.string.action_low_stock), icon = Icons.Default.ShoppingCart, onClick = onLowStockClick)
                ActionItem(title = stringResource(R.string.action_backup_data), icon = Icons.Default.Settings, onClick = onQuickActionClick)
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun ActionItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit = {},
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            Modifier
                .clickable(onClick = onClick)
                .padding(Dimens.paddingSmall),
    ) {
        Box(
            modifier =
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF8F9FE)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color(0xFF673AB7),
                modifier = Modifier.size(Dimens.iconSizeLarge),
            )
        }
        Spacer(modifier = Modifier.height(Dimens.cornerSmall))
        Text(
            text = title,
            fontSize = Dimens.fontSizeBody,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1C1B1F),
        )
    }
}
