package com.example.viewmodel

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogRepository
import com.example.model.CartItem
import com.example.model.CartPricingBreakdown
import com.example.model.DeliveryAddress
import com.example.model.LocalShop
import com.example.model.LocationState
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.PromoCoupon
import com.example.model.ServiceableZone
import com.example.model.SortOption
import com.example.model.WhatsAppCallLog
import com.example.model.WhatsAppContact
import com.example.util.WhatsAppHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class ZapCartUiState(
    val products: List<Product> = CatalogRepository.initialProducts,
    val shops: List<LocalShop> = CatalogRepository.shops,
    val selectedShopId: String? = null,
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val sortOption: SortOption = SortOption.RELEVANCE,
    val onlyFlashDeals: Boolean = false,
    val onlySavedFavorites: Boolean = false,
    val onlyUnder100Tk: Boolean = false,
    val favoriteProductIds: Set<String> = setOf("p_tomato_deshi", "p_masala", "p_milk"),
    val searchQuery: String = "",
    val recentSearches: List<String> = listOf("Tomato", "Garlic", "Oil"),
    val cartQuantities: Map<String, Int> = emptyMap(),
    val riderTip: Int = 0,
    val selectedDeliveryInstructions: Set<String> = setOf("Leave at door"),
    val customDeliveryNote: String = "",
    val flashDealSecondsRemaining: Int = 524,
    val locationState: LocationState = LocationState.Serviceable(
        zone = CatalogRepository.serviceableZones.first(),
        detectedViaGps = false
    ),
    val serviceableZones: List<ServiceableZone> = CatalogRepository.serviceableZones,
    val isCheckingLocation: Boolean = false,
    val isRefreshingCatalog: Boolean = false,
    val appliedCoupon: PromoCoupon? = null,
    val couponError: String? = null,
    val availableCoupons: List<PromoCoupon> = CatalogRepository.coupons,
    val addresses: List<DeliveryAddress> = CatalogRepository.initialAddresses,
    val selectedAddressId: String = CatalogRepository.initialAddresses.first().id,
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.BKASH,
    val bdWalletPhone: String = "",
    val bdWalletError: String? = null,
    val codChangePreference: String = "Exact cash ready",
    val isPlacingOrder: Boolean = false,
    val orders: List<OrderRecord> = CatalogRepository.buildInitialOrderHistory(CatalogRepository.initialProducts),
    val selectedProductForDetail: Product? = null,
    val isLocationSheetOpen: Boolean = false,
    val isWhatsAppSheetOpen: Boolean = false,
    val customWhatsAppPhone: String = "01712345678",
    val customWhatsAppMessage: String = "Hello, calling regarding ZapCart delivery at Chittmorom Boro Para.",
    val whatsAppPhoneError: String? = null,
    val whatsAppCallLogs: List<WhatsAppCallLog> = CatalogRepository.initialWhatsAppCallLogs
) {
    val cartItems: List<CartItem>
        get() = cartQuantities.mapNotNull { (productId, qty) ->
            val product = products.find { it.id == productId }
            if (product != null && qty > 0) CartItem(product, qty) else null
        }

    val pricing: CartPricingBreakdown
        get() {
            val items = cartItems
            val itemCount = items.sumOf { it.quantity }
            val subtotal = items.sumOf { it.lineTotal }
            val totalMrp = items.sumOf { it.lineMrpTotal }
            val productSavings = (totalMrp - subtotal).coerceAtLeast(0)
            val freeThreshold = 199
            val deliveryFee = if (subtotal == 0 || subtotal >= freeThreshold) 0 else 25
            val smallCartFee = if (subtotal in 1 until 99) 15 else 0
            val handlingFee = if (subtotal > 0) 5 + smallCartFee else 0
            val tip = if (subtotal > 0) riderTip else 0
            val discount = appliedCoupon?.calculateDiscount(subtotal) ?: 0
            val taxable = (subtotal - discount).coerceAtLeast(0)
            val taxes = if (subtotal > 0) (taxable * 0.05).roundToInt() else 0
            val grandTotal = (subtotal + handlingFee + deliveryFee + tip + taxes - discount).coerceAtLeast(0)

            return CartPricingBreakdown(
                itemCount = itemCount,
                itemSubtotal = subtotal,
                totalMrp = totalMrp,
                productSavings = productSavings,
                handlingFee = handlingFee,
                deliveryFee = deliveryFee,
                riderTip = tip,
                freeDeliveryThreshold = freeThreshold,
                amountToFreeDelivery = (freeThreshold - subtotal).coerceAtLeast(0),
                couponDiscount = discount,
                taxes = taxes,
                grandTotal = grandTotal
            )
        }

    val selectedAddress: DeliveryAddress?
        get() = addresses.find { it.id == selectedAddressId } ?: addresses.firstOrNull()

    val filteredProducts: List<Product>
        get() {
            val q = searchQuery.trim().lowercase()
            val base = products.filter { product ->
                val matchesShop = selectedShopId == null || product.shopId == selectedShopId
                val matchesCat = selectedCategory == ProductCategory.ALL || product.category == selectedCategory
                val matchesFlash = !onlyFlashDeals || product.isFlashDeal
                val matchesFav = !onlySavedFavorites || favoriteProductIds.contains(product.id)
                val matchesUnder100 = !onlyUnder100Tk || product.price in 10..99
                val matchesQuery = q.isEmpty() ||
                    product.name.lowercase().contains(q) ||
                    product.brand.lowercase().contains(q) ||
                    product.shopName.lowercase().contains(q) ||
                    product.category.label.lowercase().contains(q)
                matchesShop && matchesCat && matchesFlash && matchesFav && matchesUnder100 && matchesQuery
            }
            return when (sortOption) {
                SortOption.RELEVANCE -> base
                SortOption.PRICE_LOW_HIGH -> base.sortedBy { it.price }
                SortOption.PRICE_HIGH_LOW -> base.sortedByDescending { it.price }
                SortOption.TOP_RATED -> base.sortedByDescending { it.rating }
                SortOption.HIGHEST_DISCOUNT -> base.sortedByDescending { it.discountPercent }
            }
        }

    val searchSuggestions: List<String>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return CatalogRepository.trendingSearchTerms
            val productMatches = products
                .filter {
                    it.name.lowercase().contains(q) ||
                        it.brand.lowercase().contains(q) ||
                        it.category.label.lowercase().contains(q)
                }
                .map { it.name }
            val termMatches = CatalogRepository.trendingSearchTerms.filter {
                it.lowercase().contains(q)
            }
            return (termMatches + productMatches).distinct().take(6)
        }

    val activeOrder: OrderRecord?
        get() = orders.firstOrNull {
            it.status != OrderStatus.DELIVERED && it.status != OrderStatus.CANCELLED
        }

    val whatsAppContacts: List<WhatsAppContact>
        get() = CatalogRepository.buildWhatsAppContacts(
            customerName = selectedAddress?.recipientName ?: "Thui May Marma",
            customerPhone = selectedAddress?.phone ?: "+880 1712-345678",
            activeRiderName = activeOrder?.riderName,
            activeOrderId = activeOrder?.orderId
        )
}

class ZapCartViewModel(
    private val enableFlashTimer: Boolean
) : ViewModel() {

    constructor() : this(enableFlashTimer = true)

    private val _uiState = MutableStateFlow(ZapCartUiState())
    val uiState: StateFlow<ZapCartUiState> = _uiState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>()
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    init {
        if (enableFlashTimer) {
            startLiveTimers()
        }
    }

    private fun startLiveTimers() {
        viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.update { state ->
                    val nextFlash = if (state.flashDealSecondsRemaining <= 1) 600 else state.flashDealSecondsRemaining - 1
                    val updatedOrders = state.orders.map { ord ->
                        when (ord.status) {
                            OrderStatus.CONFIRMED, OrderStatus.PACKING, OrderStatus.OUT_FOR_DELIVERY -> {
                                val nextSec = (ord.riderSecondsLeft - 1).coerceAtLeast(25)
                                val nextEta = ((nextSec + 59) / 60).coerceAtLeast(1)
                                val nextProg = when (ord.status) {
                                    OrderStatus.CONFIRMED -> (ord.riderProgress + 0.004f).coerceAtMost(0.20f)
                                    OrderStatus.PACKING -> (ord.riderProgress + 0.005f).coerceAtMost(0.45f)
                                    OrderStatus.OUT_FOR_DELIVERY -> (ord.riderProgress + 0.004f).coerceAtMost(0.96f)
                                    else -> ord.riderProgress
                                }
                                ord.copy(
                                    riderSecondsLeft = nextSec,
                                    etaMinutes = nextEta,
                                    riderProgress = nextProg,
                                    riderLocationText = riderLocationForProgress(
                                        status = ord.status,
                                        progress = nextProg,
                                        areaName = ord.address.flatAndBuilding
                                    )
                                )
                            }
                            else -> ord
                        }
                    }
                    state.copy(
                        flashDealSecondsRemaining = nextFlash,
                        orders = updatedOrders
                    )
                }
            }
        }
    }

    fun selectShop(shopId: String?) {
        _uiState.update { state ->
            val nextShopId = if (shopId != null && state.selectedShopId == shopId) null else shopId
            state.copy(selectedShopId = nextShopId)
        }
    }

    fun selectCategory(category: ProductCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectSortOption(option: SortOption) {
        _uiState.update { it.copy(sortOption = option) }
    }

    fun toggleFlashDealsFilter() {
        _uiState.update { it.copy(onlyFlashDeals = !it.onlyFlashDeals) }
    }

    fun toggleSavedFavoritesFilter() {
        _uiState.update { it.copy(onlySavedFavorites = !it.onlySavedFavorites) }
    }

    fun toggleUnder100TkFilter() {
        _uiState.update { it.copy(onlyUnder100Tk = !it.onlyUnder100Tk) }
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                selectedShopId = null,
                selectedCategory = ProductCategory.ALL,
                sortOption = SortOption.RELEVANCE,
                onlyFlashDeals = false,
                onlySavedFavorites = false,
                onlyUnder100Tk = false,
                searchQuery = ""
            )
        }
    }

    fun toggleFavorite(productId: String) {
        val product = _uiState.value.products.find { it.id == productId } ?: return
        _uiState.update { state ->
            val next = state.favoriteProductIds.toMutableSet()
            val added = if (next.contains(productId)) {
                next.remove(productId)
                false
            } else {
                next.add(productId)
                true
            }
            emitMessage(if (added) "Saved ${product.name} to Favorites" else "Removed from Favorites")
            state.copy(favoriteProductIds = next)
        }
    }

    fun selectRiderTip(tip: Int) {
        _uiState.update { it.copy(riderTip = tip) }
    }

    fun toggleDeliveryInstruction(instruction: String) {
        _uiState.update { state ->
            val next = state.selectedDeliveryInstructions.toMutableSet()
            if (next.contains(instruction)) next.remove(instruction) else next.add(instruction)
            state.copy(selectedDeliveryInstructions = next)
        }
    }

    fun updateCustomDeliveryNote(note: String) {
        _uiState.update { it.copy(customDeliveryNote = note.take(80)) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun submitSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            val updatedRecent = (listOf(trimmed) + state.recentSearches.filterNot {
                it.equals(trimmed, ignoreCase = true)
            }).take(6)
            state.copy(searchQuery = trimmed, recentSearches = updatedRecent)
        }
    }

    fun clearSearch() {
        _uiState.update { it.copy(searchQuery = "") }
    }

    fun clearRecentSearches() {
        _uiState.update { it.copy(recentSearches = emptyList()) }
    }

    fun openProductDetail(product: Product) {
        _uiState.update { it.copy(selectedProductForDetail = product) }
    }

    fun closeProductDetail() {
        _uiState.update { it.copy(selectedProductForDetail = null) }
    }

    fun selectProductWeight(productId: String, weightLabel: String) {
        _uiState.update { state ->
            val targetProduct = state.products.find { it.id == productId } ?: return@update state
            val option = targetProduct.weightOptions.find { it.label == weightLabel } ?: return@update state
            val updatedProduct = targetProduct.copy(
                packSize = option.label,
                price = option.price,
                mrp = option.mrp
            )
            val updatedProducts = state.products.map { product ->
                if (product.id == productId) updatedProduct else product
            }
            val updatedDetail = if (state.selectedProductForDetail?.id == productId) {
                updatedProduct
            } else {
                state.selectedProductForDetail
            }
            val updatedCoupon = revalidateCoupon(state.appliedCoupon, state.cartQuantities, updatedProducts)
            state.copy(
                products = updatedProducts,
                selectedProductForDetail = updatedDetail,
                appliedCoupon = updatedCoupon
            )
        }
    }

    fun setLocationSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isLocationSheetOpen = open) }
    }

    fun setWhatsAppSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isWhatsAppSheetOpen = open, whatsAppPhoneError = null) }
    }

    fun updateCustomWhatsAppPhone(raw: String) {
        val cleaned = raw.filter { it.isDigit() || it == '+' }.take(14)
        _uiState.update { it.copy(customWhatsAppPhone = cleaned, whatsAppPhoneError = null) }
    }

    fun updateCustomWhatsAppMessage(msg: String) {
        _uiState.update { it.copy(customWhatsAppMessage = msg.take(140)) }
    }

    fun initiateWhatsAppCall(
        context: Context,
        contactName: String,
        rawPhone: String,
        message: String,
        isVoiceCall: Boolean
    ) {
        if (!WhatsAppHelper.isValidWhatsAppPhone(rawPhone)) {
            val err = "Enter a valid BD WhatsApp number (e.g. 01712345678)"
            _uiState.update { it.copy(whatsAppPhoneError = err) }
            emitMessage(err)
            return
        }
        val launched = WhatsAppHelper.openWhatsApp(context, rawPhone, message)
        val modeLabel = if (isVoiceCall) "WhatsApp Call" else "WhatsApp Chat"
        val statusNote = if (launched) {
            if (isVoiceCall) "WhatsApp opened — tap Call icon" else "WhatsApp chat opened"
        } else {
            "WhatsApp unavailable — logged request"
        }
        appendWhatsAppLog(contactName, rawPhone, modeLabel, statusNote)
        emitMessage(
            if (launched) "Connecting $modeLabel to $contactName..."
            else "WhatsApp not installed on device; call logged for $contactName"
        )
    }

    fun initiateCustomWhatsAppCall(context: Context, isVoiceCall: Boolean) {
        val state = _uiState.value
        initiateWhatsAppCall(
            context = context,
            contactName = state.selectedAddress?.recipientName ?: "Customer",
            rawPhone = state.customWhatsAppPhone,
            message = state.customWhatsAppMessage.ifBlank {
                "Hi, calling from ZapCart Chittmorom delivery."
            },
            isVoiceCall = isVoiceCall
        )
    }

    fun initiatePhoneDialFallback(context: Context, contactName: String, rawPhone: String) {
        val launched = WhatsAppHelper.openPhoneDialer(context, rawPhone)
        val statusNote = if (launched) "Opened phone dialer" else "Dialer unavailable on device"
        appendWhatsAppLog(contactName, rawPhone, "Phone Dialer", statusNote)
        if (!launched) {
            emitMessage("No phone dialer found; number $rawPhone logged")
        }
    }

    private fun appendWhatsAppLog(
        contactName: String,
        phone: String,
        callMode: String,
        statusNote: String
    ) {
        val log = WhatsAppCallLog(
            id = "wa_log_${System.currentTimeMillis()}",
            contactName = contactName,
            phone = phone,
            callMode = callMode,
            timestampLabel = "Just now",
            statusNote = statusNote
        )
        _uiState.update { state ->
            state.copy(whatsAppCallLogs = listOf(log) + state.whatsAppCallLogs.take(9))
        }
    }

    fun incrementCartItem(productId: String) {
        val state = _uiState.value
        val product = state.products.find { it.id == productId } ?: return
        if (state.locationState is LocationState.OutOfZone) {
            emitMessage("Switch to a serviceable PIN code before adding items")
            _uiState.update { it.copy(isLocationSheetOpen = true) }
            return
        }
        val currentQty = state.cartQuantities[productId] ?: 0
        if (currentQty >= product.stockCount) {
            emitMessage("Max dark-store stock (${product.stockCount}) reached for ${product.name}")
            return
        }
        _uiState.update { current ->
            val nextMap = current.cartQuantities.toMutableMap()
            nextMap[productId] = currentQty + 1
            val updatedCoupon = revalidateCoupon(current.appliedCoupon, nextMap, current.products)
            current.copy(cartQuantities = nextMap, appliedCoupon = updatedCoupon)
        }
    }

    fun decrementCartItem(productId: String) {
        _uiState.update { current ->
            val currentQty = current.cartQuantities[productId] ?: 0
            val nextMap = current.cartQuantities.toMutableMap()
            if (currentQty <= 1) {
                nextMap.remove(productId)
            } else {
                nextMap[productId] = currentQty - 1
            }
            val updatedCoupon = revalidateCoupon(current.appliedCoupon, nextMap, current.products)
            current.copy(cartQuantities = nextMap, appliedCoupon = updatedCoupon)
        }
    }

    private fun revalidateCoupon(
        coupon: PromoCoupon?,
        cart: Map<String, Int>,
        products: List<Product>
    ): PromoCoupon? {
        if (coupon == null) return null
        val subtotal = cart.entries.sumOf { (id, qty) ->
            (products.find { it.id == id }?.price ?: 0) * qty
        }
        return if (subtotal >= coupon.minOrderAmount) coupon else null
    }

    fun applyCouponCode(rawCode: String) {
        val code = rawCode.trim().uppercase()
        if (code.isEmpty()) {
            _uiState.update { it.copy(couponError = "Enter a promo code") }
            return
        }
        val coupon = _uiState.value.availableCoupons.find { it.code.equals(code, ignoreCase = true) }
        if (coupon == null) {
            _uiState.update { it.copy(couponError = "Invalid code. Try ZAP50 or FRESH15") }
            return
        }
        val subtotal = _uiState.value.pricing.itemSubtotal
        if (subtotal < coupon.minOrderAmount) {
            _uiState.update {
                it.copy(
                    couponError = "Add ৳${coupon.minOrderAmount - subtotal} more to unlock ${coupon.code}"
                )
            }
            return
        }
        _uiState.update { it.copy(appliedCoupon = coupon, couponError = null) }
        emitMessage("Coupon ${coupon.code} applied! Saved ৳${coupon.calculateDiscount(subtotal)}")
    }

    fun removeCoupon() {
        _uiState.update { it.copy(appliedCoupon = null, couponError = null) }
    }

    fun clearCouponError() {
        _uiState.update { it.copy(couponError = null) }
    }

    fun checkAndSelectPinCode(rawPin: String) {
        val pin = rawPin.trim()
        if (pin.length !in 4..6 || !pin.all { it.isDigit() }) {
            emitMessage("Enter a valid 4 to 6-digit PIN / postal code")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingLocation = true) }
            delay(350)
            val matchedZone = CatalogRepository.serviceableZones.find { it.pinCode == pin }
            if (matchedZone != null) {
                _uiState.update {
                    it.copy(
                        isCheckingLocation = false,
                        locationState = LocationState.Serviceable(matchedZone, detectedViaGps = false),
                        isLocationSheetOpen = false
                    )
                }
                emitMessage("Switched to ${matchedZone.areaName} • ${matchedZone.etaMinutes} min delivery")
            } else {
                _uiState.update {
                    it.copy(
                        isCheckingLocation = false,
                        locationState = LocationState.OutOfZone(
                            pinCode = pin,
                            message = "No dark store currently serves PIN $pin within 15 minutes. Try 560038, 400050, or 110001."
                        ),
                        isLocationSheetOpen = false
                    )
                }
            }
        }
    }

    fun selectServiceableZone(zone: ServiceableZone) {
        _uiState.update {
            it.copy(
                locationState = LocationState.Serviceable(zone, detectedViaGps = false),
                isLocationSheetOpen = false
            )
        }
        emitMessage("Delivering in ${zone.etaMinutes} mins from ${zone.darkStoreName}")
    }

    @SuppressLint("MissingPermission")
    fun detectLocationFromDevice(context: Context) {
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasCoarse) {
            emitMessage("Location permission needed to auto-detect your hub")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingLocation = true) }
            delay(450)
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val location = lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)

            val matchedZone = if (location != null && location.latitude in 12.0..13.5) {
                CatalogRepository.serviceableZones[0]
            } else if (location != null && location.latitude in 18.5..19.5) {
                CatalogRepository.serviceableZones[2]
            } else {
                CatalogRepository.serviceableZones.first()
            }

            _uiState.update {
                it.copy(
                    isCheckingLocation = false,
                    locationState = LocationState.Serviceable(matchedZone, detectedViaGps = true),
                    isLocationSheetOpen = false
                )
            }
            emitMessage("Detected nearest dark store: ${matchedZone.darkStoreName}")
        }
    }

    fun selectAddress(addressId: String) {
        _uiState.update { it.copy(selectedAddressId = addressId) }
    }

    fun addDeliveryAddress(
        label: String,
        recipientName: String,
        phone: String,
        flatAndBuilding: String,
        streetAndLandmark: String,
        pinCode: String
    ) {
        val newAddress = DeliveryAddress(
            id = "addr_${System.currentTimeMillis()}",
            label = label.ifBlank { "Other" },
            recipientName = recipientName.trim(),
            phone = phone.trim(),
            flatAndBuilding = flatAndBuilding.trim(),
            streetAndLandmark = streetAndLandmark.trim(),
            pinCode = pinCode.trim()
        )
        _uiState.update {
            it.copy(
                addresses = listOf(newAddress) + it.addresses,
                selectedAddressId = newAddress.id
            )
        }
        emitMessage("Saved new delivery address (${newAddress.label})")
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(selectedPaymentMethod = method, bdWalletError = null) }
    }

    fun updateBdWalletPhone(rawPhone: String) {
        val digitsOnly = rawPhone.filter { it.isDigit() }.take(11)
        _uiState.update { it.copy(bdWalletPhone = digitsOnly, bdWalletError = null) }
    }

    fun selectCodChangePreference(option: String) {
        _uiState.update { it.copy(codChangePreference = option) }
    }

    private fun isValidBangladeshWalletPhone(phone: String): Boolean {
        return phone.matches(Regex("^01[3-9]\\d{8}$"))
    }

    private fun maskWalletPhone(phone: String): String {
        return if (phone.length == 11) {
            "${phone.take(3)}••••${phone.takeLast(4)}"
        } else {
            phone
        }
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingCatalog = true) }
            delay(500)
            _uiState.update { it.copy(isRefreshingCatalog = false) }
            emitMessage("Inventory synced with dark store")
        }
    }

    fun placeOrder(onOrderCreated: (String) -> Unit) {
        val state = _uiState.value
        val items = state.cartItems
        val address = state.selectedAddress
        val loc = state.locationState
        if (items.isEmpty()) {
            emitMessage("Your cart is empty")
            return
        }
        if (address == null) {
            emitMessage("Please select or add a delivery address")
            return
        }
        if (loc !is LocationState.Serviceable) {
            emitMessage("Selected location is outside the delivery zone")
            return
        }
        if (state.selectedPaymentMethod.requiresBdWallet && !isValidBangladeshWalletPhone(state.bdWalletPhone)) {
            val errorMsg = "Enter a valid 11-digit ${state.selectedPaymentMethod.title} number (e.g. 01712345678)"
            _uiState.update { it.copy(bdWalletError = errorMsg) }
            emitMessage(errorMsg)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isPlacingOrder = true) }
            delay(850)

            val pricing = state.pricing
            val orderId = "ZAP-${(10000..99999).random()}"
            val riderName = "Mong Ba Ching Marma"
            val distinctShops = items.map { it.product.shopName }.distinct()
            val dispatchStoreLabel = if (distinctShops.size == 1) {
                "${distinctShops.first()} • ${loc.zone.areaName}"
            } else {
                loc.zone.darkStoreName
            }
            val maskedWallet = if (state.selectedPaymentMethod.requiresBdWallet) {
                maskWalletPhone(state.bdWalletPhone)
            } else {
                null
            }
            val initialSeconds = loc.zone.etaMinutes * 60
            val newOrder = OrderRecord(
                orderId = orderId,
                placedAtLabel = "Just now",
                etaMinutes = loc.zone.etaMinutes,
                status = OrderStatus.CONFIRMED,
                items = items,
                itemSubtotal = pricing.itemSubtotal,
                handlingFee = pricing.handlingFee,
                deliveryFee = pricing.deliveryFee,
                riderTip = pricing.riderTip,
                discountAmount = pricing.couponDiscount,
                taxes = pricing.taxes,
                grandTotal = pricing.grandTotal,
                address = address,
                paymentMethod = state.selectedPaymentMethod,
                darkStoreName = dispatchStoreLabel,
                riderName = riderName,
                appliedCouponCode = state.appliedCoupon?.code,
                deliveryInstructions = state.selectedDeliveryInstructions.toList(),
                deliveryNote = state.customDeliveryNote.trim(),
                paymentWalletNumber = maskedWallet,
                codChangePreference = if (state.selectedPaymentMethod == PaymentMethod.COD) {
                    state.codChangePreference
                } else {
                    null
                },
                riderProgress = 0.12f,
                riderSecondsLeft = initialSeconds,
                riderLocationText = "Order confirmed at ${distinctShops.first()}"
            )

            val updatedProducts = state.products.map { product ->
                val bought = state.cartQuantities[product.id] ?: 0
                if (bought > 0) {
                    product.copy(stockCount = (product.stockCount - bought).coerceAtLeast(0))
                } else {
                    product
                }
            }

            _uiState.update {
                it.copy(
                    isPlacingOrder = false,
                    products = updatedProducts,
                    cartQuantities = emptyMap(),
                    riderTip = 0,
                    customDeliveryNote = "",
                    appliedCoupon = null,
                    couponError = null,
                    orders = listOf(newOrder) + it.orders
                )
            }
            onOrderCreated(orderId)
            simulateOrderLifecycle(orderId)
        }
    }

    private fun simulateOrderLifecycle(orderId: String) {
        viewModelScope.launch {
            val steps = listOf(
                OrderStatus.PACKING,
                OrderStatus.OUT_FOR_DELIVERY,
                OrderStatus.DELIVERED
            )
            for (nextStatus in steps) {
                delay(5500)
                val current = _uiState.value.orders.find { it.orderId == orderId } ?: return@launch
                if (current.status == OrderStatus.CANCELLED) return@launch
                if (current.status.stepIndex >= nextStatus.stepIndex) continue
                _uiState.update { state ->
                    state.copy(
                        orders = state.orders.map { ord ->
                            if (ord.orderId == orderId && ord.status != OrderStatus.CANCELLED) {
                                applyStatusTransition(ord, nextStatus)
                            } else ord
                        }
                    )
                }
            }
        }
    }

    fun advanceOrderStatusDemo(orderId: String) {
        _uiState.update { state ->
            state.copy(
                orders = state.orders.map { ord ->
                    if (ord.orderId == orderId && ord.status != OrderStatus.CANCELLED) {
                        val next = when (ord.status) {
                            OrderStatus.CONFIRMED -> OrderStatus.PACKING
                            OrderStatus.PACKING -> OrderStatus.OUT_FOR_DELIVERY
                            OrderStatus.OUT_FOR_DELIVERY -> OrderStatus.DELIVERED
                            OrderStatus.DELIVERED, OrderStatus.CANCELLED -> ord.status
                        }
                        applyStatusTransition(ord, next)
                    } else ord
                }
            )
        }
    }

    private fun applyStatusTransition(ord: OrderRecord, next: OrderStatus): OrderRecord {
        val nextEta = when (next) {
            OrderStatus.PACKING -> (ord.etaMinutes - 2).coerceAtLeast(4)
            OrderStatus.OUT_FOR_DELIVERY -> (ord.etaMinutes - 3).coerceAtLeast(2)
            OrderStatus.DELIVERED -> 0
            else -> ord.etaMinutes
        }
        val nextProg = when (next) {
            OrderStatus.CONFIRMED -> 0.14f
            OrderStatus.PACKING -> 0.34f
            OrderStatus.OUT_FOR_DELIVERY -> maxOf(ord.riderProgress, 0.65f)
            OrderStatus.DELIVERED -> 1f
            OrderStatus.CANCELLED -> 0f
        }
        val nextSec = when (next) {
            OrderStatus.DELIVERED, OrderStatus.CANCELLED -> 0
            else -> minOf(ord.riderSecondsLeft, nextEta * 60)
        }
        return ord.copy(
            status = next,
            etaMinutes = nextEta,
            riderProgress = nextProg,
            riderSecondsLeft = nextSec,
            riderLocationText = riderLocationForProgress(next, nextProg, ord.address.flatAndBuilding)
        )
    }

    private fun riderLocationForProgress(status: OrderStatus, progress: Float, areaName: String): String {
        return when (status) {
            OrderStatus.CONFIRMED -> "Order confirmed at shop"
            OrderStatus.PACKING -> "Packing items at shop counter"
            OrderStatus.OUT_FOR_DELIVERY -> when {
                progress < 0.55f -> "Leaving shop • 0.55 km away"
                progress < 0.78f -> "Crossing Chittmorom Bazar Rd • 0.30 km away"
                progress < 0.92f -> "Entering $areaName • 0.12 km away"
                else -> "Arriving at your gate • 40 m away"
            }
            OrderStatus.DELIVERED -> "Delivered at $areaName"
            OrderStatus.CANCELLED -> "Order cancelled"
        }
    }

    fun cancelOrder(orderId: String) {
        val target = _uiState.value.orders.find { it.orderId == orderId } ?: return
        if (target.status != OrderStatus.CONFIRMED) {
            emitMessage("Order is already being packed and cannot be cancelled")
            return
        }
        val restoredQtyById = target.items.associate { it.product.id to it.quantity }
        _uiState.update { state ->
            val restoredProducts = state.products.map { p ->
                val addBack = restoredQtyById[p.id] ?: 0
                if (addBack > 0) p.copy(stockCount = p.stockCount + addBack) else p
            }
            val updatedOrders = state.orders.map { ord ->
                if (ord.orderId == orderId) {
                    ord.copy(
                        status = OrderStatus.CANCELLED,
                        etaMinutes = 0,
                        riderProgress = 0f,
                        riderSecondsLeft = 0,
                        riderLocationText = "Order cancelled"
                    )
                } else ord
            }
            state.copy(products = restoredProducts, orders = updatedOrders)
        }
        emitMessage("Order $orderId cancelled and dark-store stock restored")
    }

    fun rateOrder(orderId: String, stars: Int) {
        _uiState.update { state ->
            state.copy(
                orders = state.orders.map { ord ->
                    if (ord.orderId == orderId) ord.copy(userRating = stars) else ord
                }
            )
        }
        emitMessage("Thanks for rating your delivery $stars★!")
    }

    fun reorderPastOrder(order: OrderRecord, onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.locationState is LocationState.OutOfZone) {
            emitMessage("Switch to a serviceable PIN code to reorder")
            _uiState.update { it.copy(isLocationSheetOpen = true) }
            return
        }
        val nextMap = state.cartQuantities.toMutableMap()
        var addedCount = 0
        order.items.forEach { pastItem ->
            val liveProduct = state.products.find { it.id == pastItem.product.id }
            if (liveProduct != null && liveProduct.stockCount > 0) {
                val existing = nextMap[liveProduct.id] ?: 0
                val target = (existing + pastItem.quantity).coerceAtMost(liveProduct.stockCount)
                if (target > existing) {
                    nextMap[liveProduct.id] = target
                    addedCount += (target - existing)
                }
            }
        }
        if (addedCount == 0) {
            emitMessage("Items from ${order.orderId} are currently out of stock")
            return
        }
        _uiState.update { it.copy(cartQuantities = nextMap) }
        emitMessage("Added $addedCount items from ${order.orderId} to cart")
        onSuccess()
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            _toastEvents.emit(message)
        }
    }
}
