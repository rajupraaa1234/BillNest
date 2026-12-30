package com.mobile.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mobile.core.data.local.ShopPreferences
import com.mobile.core.data.repository.DataBackupEntryPoint
import com.mobile.ui.screen.AddInventoryScreen
import com.mobile.ui.screen.BillHistoryScreen
import com.mobile.ui.screen.BillingScreen
import com.mobile.ui.screen.HomeScreen
import com.mobile.ui.screen.InventoryListScreen
import com.mobile.ui.screen.LowStockAlertScreen
import com.mobile.ui.screen.OnboardingScreen
import com.mobile.ui.screen.ProductListScreen
import com.mobile.ui.screen.ShopSetupScreen
import com.mobile.ui.screen.SplashScreen
import com.mobile.ui.viewmodel.AddInventoryViewModel
import com.mobile.ui.viewmodel.BillHistoryViewModel
import com.mobile.ui.viewmodel.BillingViewModel
import com.mobile.ui.viewmodel.HomeViewModel
import com.mobile.ui.viewmodel.InventoryListViewModel
import com.mobile.ui.viewmodel.LowStockAlertViewModel
import com.mobile.ui.viewmodel.ProductListViewModel
import dagger.hilt.android.EntryPointAccessors

@Suppress("FunctionName")
@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val prefs = remember(context) { ShopPreferences(context) }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.SPLASH,
    ) {
        composable(AppRoutes.SPLASH) {
            SplashScreen(
                onSplashFinished = {
                    val destination =
                        if (prefs.isSetupComplete) {
                            AppRoutes.HOME
                        } else {
                            AppRoutes.ONBOARDING
                        }
                    navController.navigate(destination) {
                        popUpTo(AppRoutes.SPLASH) { inclusive = true }
                    }
                },
            )
        }

        composable(AppRoutes.ONBOARDING) {
            OnboardingScreen(
                onOnboardingFinished = {
                    navController.navigate(AppRoutes.SETUP) {
                        popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                    }
                },
            )
        }

        composable(AppRoutes.SETUP) {
            val backupRepository =
                remember(context) {
                    try {
                        EntryPointAccessors
                            .fromApplication(
                                context.applicationContext,
                                DataBackupEntryPoint::class.java,
                            ).dataBackupRepository()
                    } catch (_: Exception) {
                        null
                    }
                }

            ShopSetupScreen(
                initialShopName = prefs.shopName,
                initialLogoUri = prefs.shopLogoUri,
                initialBusinessType = prefs.businessType,
                dataBackupRepository = backupRepository,
                onSetupComplete = { newShopName, newLogoUri, newBusinessType ->
                    prefs.shopName = newShopName
                    prefs.shopLogoUri = newLogoUri
                    prefs.businessType = newBusinessType
                    prefs.isSetupComplete = true

                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.SETUP) { inclusive = true }
                    }
                },
            )
        }

        fun navigateToTab(route: String) {
            navController.navigate(route) {
                popUpTo(AppRoutes.HOME) {
                    saveState = true
                    inclusive = (route == AppRoutes.HOME)
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        composable(AppRoutes.HOME) {
            val viewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                viewModel = viewModel,
                shopName = prefs.shopName,
                logoUri = prefs.shopLogoUri,
                businessType = prefs.businessType,
                onEditShopClick = {
                    navController.navigate(AppRoutes.SETUP)
                },
                onInventoryClick = {
                    navController.navigate(AppRoutes.INVENTORY)
                },
                onProductsClick = {
                    navigateToTab(AppRoutes.PRODUCTS)
                },
                onNewSaleClick = {
                    navigateToTab(AppRoutes.BILLING)
                },
                onBillHistoryClick = {
                    navigateToTab(AppRoutes.BILL_HISTORY)
                },
                onLowStockClick = {
                    navController.navigate(AppRoutes.LOW_STOCK_ALERTS)
                },
            )
        }

        composable(AppRoutes.BILLING) {
            val viewModel: BillingViewModel = hiltViewModel()
            BillingScreen(
                viewModel = viewModel,
                shopName = prefs.shopName,
                onBackClick = {
                    navController.popBackStack()
                },
                onHistoryClick = {
                    navigateToTab(AppRoutes.BILL_HISTORY)
                },
                onHomeClick = {
                    navigateToTab(AppRoutes.HOME)
                },
                onProductsClick = {
                    navigateToTab(AppRoutes.PRODUCTS)
                },
                onSalesClick = {
                    navigateToTab(AppRoutes.BILL_HISTORY)
                },
            )
        }

        composable(AppRoutes.BILL_HISTORY) {
            val viewModel: BillHistoryViewModel = hiltViewModel()
            BillHistoryScreen(
                viewModel = viewModel,
                shopName = prefs.shopName,
                onBackClick = {
                    navController.popBackStack()
                },
                onHomeClick = {
                    navigateToTab(AppRoutes.HOME)
                },
                onProductsClick = {
                    navigateToTab(AppRoutes.PRODUCTS)
                },
                onBillingClick = {
                    navigateToTab(AppRoutes.BILLING)
                },
            )
        }

        composable(AppRoutes.LOW_STOCK_ALERTS) {
            val viewModel: LowStockAlertViewModel = hiltViewModel()
            LowStockAlertScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onEditItemClick = { productId ->
                    navController.navigate("${AppRoutes.ADD_INVENTORY}?productId=$productId")
                },
            )
        }

        composable(AppRoutes.PRODUCTS) {
            val viewModel: ProductListViewModel = hiltViewModel()
            ProductListScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onHomeClick = {
                    navigateToTab(AppRoutes.HOME)
                },
                onBillingClick = {
                    navigateToTab(AppRoutes.BILLING)
                },
                onSalesClick = {
                    navigateToTab(AppRoutes.BILL_HISTORY)
                },
                onAddProductClick = {
                    navController.navigate(AppRoutes.ADD_INVENTORY)
                },
                onEditProductClick = { productId ->
                    navController.navigate("${AppRoutes.ADD_INVENTORY}?productId=$productId")
                },
            )
        }

        composable(AppRoutes.INVENTORY) {
            val viewModel: InventoryListViewModel = hiltViewModel()
            InventoryListScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onHomeClick = {
                    navigateToTab(AppRoutes.HOME)
                },
                onProductsClick = {
                    navigateToTab(AppRoutes.PRODUCTS)
                },
                onBillingClick = {
                    navigateToTab(AppRoutes.BILLING)
                },
                onSalesClick = {
                    navigateToTab(AppRoutes.BILL_HISTORY)
                },
                onAddItemClick = {
                    navController.navigate(AppRoutes.ADD_INVENTORY)
                },
                onEditItemClick = { productId ->
                    navController.navigate("${AppRoutes.ADD_INVENTORY}?productId=$productId")
                },
            )
        }

        composable(
            route = "${AppRoutes.ADD_INVENTORY}?productId={productId}",
            arguments =
                listOf(
                    navArgument("productId") {
                        type = NavType.IntType
                        defaultValue = -1
                    },
                ),
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: -1
            val viewModel: AddInventoryViewModel = hiltViewModel()

            LaunchedEffect(productId) {
                if (productId > 0) {
                    viewModel.loadItemForEditing(productId)
                } else {
                    viewModel.resetState()
                }
            }

            AddInventoryScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onSaveSuccess = {
                    navController.popBackStack()
                },
            )
        }
    }
}
