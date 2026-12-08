package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeDiscoveryScreen
import com.example.ui.screens.LocationPickerBottomSheet
import com.example.ui.screens.OrderHistoryScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.ProductDetailBottomSheet
import com.example.ui.screens.WhatsAppSupportBottomSheet
import com.example.ui.theme.ZapCartTheme
import com.example.viewmodel.ZapCartViewModel

object Routes {
    const val HOME = "home"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val ORDERS = "orders"
    const val TRACKING = "tracking/{orderId}"
    fun trackingRoute(orderId: String) = "tracking/$orderId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZapCartTheme {
                ZapCartApp()
            }
        }
    }
}

@Composable
fun ZapCartApp(
    viewModel: ZapCartViewModel = viewModel()
) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME
            ) {
                composable(Routes.HOME) {
                    HomeDiscoveryScreen(
                        state = state,
                        onOpenLocationSheet = { viewModel.setLocationSheetOpen(true) },
                        onOpenOrders = { navController.navigate(Routes.ORDERS) },
                        onOpenWhatsApp = { viewModel.setWhatsAppSheetOpen(true) },
                        onOpenTracking = { orderId ->
                            navController.navigate(Routes.trackingRoute(orderId))
                        },
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onSubmitSearch = viewModel::submitSearch,
                        onClearSearch = viewModel::clearSearch,
                        onClearRecentSearches = viewModel::clearRecentSearches,
                        onSelectShop = viewModel::selectShop,
                        onSelectCategory = viewModel::selectCategory,
                        onSelectSortOption = viewModel::selectSortOption,
                        onToggleFlashDeals = viewModel::toggleFlashDealsFilter,
                        onToggleSavedFavorites = viewModel::toggleSavedFavoritesFilter,
                        onToggleUnder100Tk = viewModel::toggleUnder100TkFilter,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onResetFilters = viewModel::resetFilters,
                        onProductClick = viewModel::openProductDetail,
                        onAddProduct = viewModel::incrementCartItem,
                        onRemoveProduct = viewModel::decrementCartItem,
                        onSelectWeight = viewModel::selectProductWeight,
                        onRefreshCatalog = viewModel::refreshCatalog,
                        onViewCart = { navController.navigate(Routes.CART) }
                    )
                }

                composable(Routes.CART) {
                    CartScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onAddProduct = viewModel::incrementCartItem,
                        onRemoveProduct = viewModel::decrementCartItem,
                        onApplyCoupon = viewModel::applyCouponCode,
                        onRemoveCoupon = viewModel::removeCoupon,
                        onClearCouponError = viewModel::clearCouponError,
                        onSelectRiderTip = viewModel::selectRiderTip,
                        onToggleDeliveryInstruction = viewModel::toggleDeliveryInstruction,
                        onUpdateDeliveryNote = viewModel::updateCustomDeliveryNote,
                        onProceedToCheckout = { navController.navigate(Routes.CHECKOUT) }
                    )
                }

                composable(Routes.CHECKOUT) {
                    CheckoutScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSelectAddress = viewModel::selectAddress,
                        onAddAddress = viewModel::addDeliveryAddress,
                        onSelectPaymentMethod = viewModel::selectPaymentMethod,
                        onUpdateBdWalletPhone = viewModel::updateBdWalletPhone,
                        onSelectCodChangePreference = viewModel::selectCodChangePreference,
                        onPlaceOrder = {
                            viewModel.placeOrder { newOrderId ->
                                navController.navigate(Routes.trackingRoute(newOrderId)) {
                                    popUpTo(Routes.HOME)
                                }
                            }
                        }
                    )
                }

                composable(
                    route = Routes.TRACKING,
                    arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val orderId = backStackEntry.arguments?.getString("orderId")
                    val order = state.orders.find { it.orderId == orderId }
                    OrderTrackingScreen(
                        order = order,
                        onBackToHome = {
                            navController.popBackStack(Routes.HOME, inclusive = false)
                        },
                        onOpenHistory = {
                            navController.navigate(Routes.ORDERS) {
                                popUpTo(Routes.HOME)
                            }
                        },
                        onAdvanceDemoStep = viewModel::advanceOrderStatusDemo,
                        onCancelOrder = viewModel::cancelOrder,
                        onRateOrder = viewModel::rateOrder,
                        onWhatsAppCallContact = { name, phone, msg, isVoice ->
                            viewModel.initiateWhatsAppCall(context, name, phone, msg, isVoice)
                        },
                        onOpenWhatsAppSheet = { viewModel.setWhatsAppSheetOpen(true) }
                    )
                }

                composable(Routes.ORDERS) {
                    OrderHistoryScreen(
                        orders = state.orders,
                        onBack = { navController.popBackStack() },
                        onTrackOrder = { orderId ->
                            navController.navigate(Routes.trackingRoute(orderId))
                        },
                        onReorder = { order ->
                            viewModel.reorderPastOrder(order) {
                                navController.navigate(Routes.CART)
                            }
                        }
                    )
                }
            }

            if (state.isLocationSheetOpen) {
                LocationPickerBottomSheet(
                    locationState = state.locationState,
                    serviceableZones = state.serviceableZones,
                    isCheckingLocation = state.isCheckingLocation,
                    onDismiss = { viewModel.setLocationSheetOpen(false) },
                    onCheckPinCode = viewModel::checkAndSelectPinCode,
                    onSelectZone = viewModel::selectServiceableZone,
                    onDetectLocation = { viewModel.detectLocationFromDevice(context) }
                )
            }

            state.selectedProductForDetail?.let { detailProduct ->
                val liveProduct = state.products.find { it.id == detailProduct.id } ?: detailProduct
                val similar = state.products.filter {
                    it.category == liveProduct.category && it.id != liveProduct.id
                }
                ProductDetailBottomSheet(
                    product = liveProduct,
                    cartQuantity = state.cartQuantities[liveProduct.id] ?: 0,
                    isFavorite = state.favoriteProductIds.contains(liveProduct.id),
                    favoriteProductIds = state.favoriteProductIds,
                    similarProducts = similar,
                    cartQuantities = state.cartQuantities,
                    onDismiss = viewModel::closeProductDetail,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onAddProduct = viewModel::incrementCartItem,
                    onRemoveProduct = viewModel::decrementCartItem,
                    onSelectWeight = viewModel::selectProductWeight,
                    onSelectSimilar = viewModel::openProductDetail
                )
            }

            if (state.isWhatsAppSheetOpen) {
                WhatsAppSupportBottomSheet(
                    contacts = state.whatsAppContacts,
                    callLogs = state.whatsAppCallLogs,
                    customPhone = state.customWhatsAppPhone,
                    customMessage = state.customWhatsAppMessage,
                    phoneError = state.whatsAppPhoneError,
                    onDismiss = { viewModel.setWhatsAppSheetOpen(false) },
                    onCustomPhoneChange = viewModel::updateCustomWhatsAppPhone,
                    onCustomMessageChange = viewModel::updateCustomWhatsAppMessage,
                    onCallWhatsApp = { name, phone, msg, isVoice ->
                        viewModel.initiateWhatsAppCall(context, name, phone, msg, isVoice)
                    },
                    onDialPhone = { name, phone ->
                        viewModel.initiatePhoneDialFallback(context, name, phone)
                    },
                    onCallCustomNumber = { isVoice ->
                        viewModel.initiateCustomWhatsAppCall(context, isVoice)
                    }
                )
            }
        }
    }
}
