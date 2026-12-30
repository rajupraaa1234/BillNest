package com.mobile.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.mobile.sdk.compose.R
import com.mobile.sdk.compose.components.CustomButton
import com.mobile.sdk.compose.theme.Dimens
import com.mobile.ui.compose.AppNavigationBar
import com.mobile.ui.compose.BackupRestoreDialog
import com.mobile.ui.compose.BottomNavTab
import com.mobile.ui.compose.QuickActionGrid
import com.mobile.ui.compose.ShopMetricCard
import com.mobile.ui.compose.StatusBanner
import com.mobile.ui.compose.TopActionBar
import com.mobile.ui.compose.TopAppBar
import com.mobile.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    shopName: String,
    logoUri: String?,
    businessType: String,
    onEditShopClick: () -> Unit,
    onInventoryClick: () -> Unit = {},
    onProductsClick: () -> Unit = {},
    onNewSaleClick: () -> Unit = {},
    onBillHistoryClick: () -> Unit = {},
    onLowStockClick: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    var isBackupDialogVisible by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { TopAppBar() },
                actions = { TopActionBar(onEditShopClick, logoUri, shopName) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
            )
        },
        bottomBar = {
            AppNavigationBar(
                currentTab = BottomNavTab.HOME,
                onHomeClick = {},
                onProductsClick = onProductsClick,
                onBillingClick = onNewSaleClick,
                onSalesClick = onBillHistoryClick,
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F9FE))
                    .padding(paddingValues = innerPadding)
                    .padding(horizontal = Dimens.paddingLarge)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.paddingLarge),
        ) {
            Spacer(modifier = Modifier.height(Dimens.paddingExtraSmall))
            StatusBanner(onEditShopClick, shopName)
            ShopMetricCard(uiState = uiState)
            CustomButton(onNewSaleClick, stringResource(R.string.btn_new_sale))
            QuickActionGrid(
                onQuickActionClick = { isBackupDialogVisible = true },
                onInventoryClick = onInventoryClick,
                onProductsClick = onProductsClick,
                onBillHistoryClick = onBillHistoryClick,
                onLowStockClick = onLowStockClick,
            )
            Spacer(modifier = Modifier.height(Dimens.paddingLarge))
        }
    }

    if (isBackupDialogVisible) {
        BackupRestoreDialog(
            onDismiss = { isBackupDialogVisible = false },
        )
    }
}
