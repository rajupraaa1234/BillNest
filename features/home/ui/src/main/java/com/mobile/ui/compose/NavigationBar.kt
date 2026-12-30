package com.mobile.ui.compose

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class BottomNavTab {
    HOME,
    PRODUCTS,
    BILLING,
    SALES,
}

@Composable
fun AppNavigationBar(
    currentTab: BottomNavTab = BottomNavTab.HOME,
    onHomeClick: () -> Unit = {},
    onProductsClick: () -> Unit = {},
    onBillingClick: () -> Unit = {},
    onSalesClick: () -> Unit = {},
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp,
    ) {
        val navItems =
            listOf(
                NavTabItem(BottomNavTab.HOME, "Home", Icons.Default.Storefront, onHomeClick),
                NavTabItem(BottomNavTab.PRODUCTS, "Product", Icons.Default.Category, onProductsClick),
                NavTabItem(BottomNavTab.BILLING, "Billing", Icons.Default.ShoppingCart, onBillingClick),
                NavTabItem(BottomNavTab.SALES, "Sales", Icons.Default.PointOfSale, onSalesClick),
            )

        navItems.forEach { item ->
            val isSelected = currentTab == item.tab
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (!isSelected) {
                        item.onClick()
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                },
                colors =
                    NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF673AB7),
                        selectedTextColor = Color(0xFF673AB7),
                        indicatorColor = Color(0xFFEDE7F6),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                    ),
            )
        }
    }
}

private data class NavTabItem(
    val tab: BottomNavTab,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val onClick: () -> Unit,
)
