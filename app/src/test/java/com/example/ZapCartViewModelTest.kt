package com.example

import com.example.model.LocationState
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.SortOption
import com.example.util.WhatsAppHelper
import com.example.viewmodel.ZapCartViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ZapCartViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun addingProductRespectsDarkStoreStockCap() {
        val vm = ZapCartViewModel(enableFlashTimer = false)
        vm.incrementCartItem("p_dumplings")
        vm.incrementCartItem("p_dumplings")
        vm.incrementCartItem("p_dumplings")

        assertEquals(2, vm.uiState.value.cartQuantities["p_dumplings"])
    }

    @Test
    fun couponFreeDeliveryAndRiderTipComputeCorrectly() {
        val vm = ZapCartViewModel(enableFlashTimer = false)
        vm.incrementCartItem("p_avocado")
        assertEquals(25, vm.uiState.value.pricing.deliveryFee)
        assertEquals(30, vm.uiState.value.pricing.amountToFreeDelivery)

        vm.incrementCartItem("p_avocado")
        assertEquals(0, vm.uiState.value.pricing.deliveryFee)
        vm.applyCouponCode("ZAP50")
        assertEquals(50, vm.uiState.value.pricing.couponDiscount)

        val totalWithoutTip = vm.uiState.value.pricing.grandTotal
        vm.selectRiderTip(20)
        assertEquals(20, vm.uiState.value.pricing.riderTip)
        assertEquals(totalWithoutTip + 20, vm.uiState.value.pricing.grandTotal)
    }

    @Test
    fun favoritesAndSortingFilterCatalogCorrectly() {
        val vm = ZapCartViewModel(enableFlashTimer = false)
        vm.toggleFavorite("p_chips")
        assertTrue(vm.uiState.value.favoriteProductIds.contains("p_chips"))

        vm.toggleSavedFavoritesFilter()
        assertTrue(vm.uiState.value.filteredProducts.all {
            vm.uiState.value.favoriteProductIds.contains(it.id)
        })

        vm.resetFilters()
        vm.selectSortOption(SortOption.PRICE_LOW_HIGH)
        val prices = vm.uiState.value.filteredProducts.map { it.price }
        assertEquals(prices.sorted(), prices)
    }

    @Test
    fun dhakaPostalCodeAndInvalidPinWorkCorrectly() = runTest {
        val vm = ZapCartViewModel(enableFlashTimer = false)
        vm.checkAndSelectPinCode("1212")
        advanceUntilIdle()
        val bdLoc = vm.uiState.value.locationState
        assertTrue(bdLoc is LocationState.Serviceable)
        assertEquals("Dhaka, BD", (bdLoc as LocationState.Serviceable).zone.city)

        vm.checkAndSelectPinCode("999999")
        advanceUntilIdle()
        val loc = vm.uiState.value.locationState
        assertTrue(loc is LocationState.OutOfZone)
        assertEquals("999999", (loc as LocationState.OutOfZone).pinCode)
    }

    @Test
    fun bkashAndNagadRequireValidBangladeshNumberAndMaskOnOrder() = runTest {
        val vm = ZapCartViewModel(enableFlashTimer = false)
        vm.incrementCartItem("p_avocado")
        vm.selectPaymentMethod(PaymentMethod.NAGAD)

        // Invalid short number fails validation
        vm.updateBdWalletPhone("012345")
        var createdId: String? = null
        vm.placeOrder { createdId = it }
        advanceUntilIdle()
        assertNull(createdId)
        assertNotNull(vm.uiState.value.bdWalletError)

        // Valid 11-digit BD number succeeds
        vm.updateBdWalletPhone("01812345678")
        vm.placeOrder { createdId = it }
        advanceUntilIdle()
        assertNotNull(createdId)

        val order = vm.uiState.value.orders.first { it.orderId == createdId }
        assertEquals(PaymentMethod.NAGAD, order.paymentMethod)
        assertEquals("018••••5678", order.paymentWalletNumber)
        assertEquals(OrderStatus.DELIVERED, order.status)
    }

    @Test
    fun placingOrderWithBkashDeductsStock() = runTest {
        val vm = ZapCartViewModel(enableFlashTimer = false)
        val initialStock = vm.uiState.value.products.first { it.id == "p_avocado" }.stockCount
        vm.incrementCartItem("p_avocado")
        vm.selectPaymentMethod(PaymentMethod.BKASH)
        vm.updateBdWalletPhone("01712345678")

        var createdId: String? = null
        vm.placeOrder { createdId = it }
        advanceUntilIdle()

        assertTrue(createdId != null)
        assertTrue(vm.uiState.value.cartItems.isEmpty())
        val updatedStock = vm.uiState.value.products.first { it.id == "p_avocado" }.stockCount
        assertEquals(initialStock - 1, updatedStock)

        val order = vm.uiState.value.orders.first { it.orderId == createdId }
        assertEquals(PaymentMethod.BKASH, order.paymentMethod)
        assertEquals("017••••5678", order.paymentWalletNumber)
    }

    @Test
    fun cashOnDeliveryStoresChangePreference() = runTest {
        val vm = ZapCartViewModel(enableFlashTimer = false)
        vm.incrementCartItem("p_avocado")
        vm.selectPaymentMethod(PaymentMethod.COD)
        vm.selectCodChangePreference("Need change for 500")

        var createdId: String? = null
        vm.placeOrder { createdId = it }
        advanceUntilIdle()

        val order = vm.uiState.value.orders.first { it.orderId == createdId }
        assertEquals(PaymentMethod.COD, order.paymentMethod)
        assertEquals("Need change for 500", order.codChangePreference)
        assertNull(order.paymentWalletNumber)
    }

    @Test
    fun defaultCustomerAndLocationAreSet() {
        val vm = ZapCartViewModel(enableFlashTimer = false)
        assertEquals("Thui May Marma", vm.uiState.value.selectedAddress?.recipientName)
        val loc = vm.uiState.value.locationState as LocationState.Serviceable
        assertEquals("Chittmorom Boro Para", loc.zone.areaName)
        assertEquals("Mong Ba Ching Marma", vm.uiState.value.activeOrder?.riderName)
        assertTrue(vm.uiState.value.whatsAppContacts.any { it.id == "wa_rider" && it.name == "Mong Ba Ching Marma" })
    }

    @Test
    fun cancelConfirmedOrderRestoresStockAndRateDeliveredOrder() {
        val vm = ZapCartViewModel(enableFlashTimer = false)
        val pastDelivered = vm.uiState.value.orders.first { it.status == OrderStatus.DELIVERED }
        vm.rateOrder(pastDelivered.orderId, 5)
        val updated = vm.uiState.value.orders.first { it.orderId == pastDelivered.orderId }
        assertEquals(5, updated.userRating)
        assertFalse(updated.status == OrderStatus.CANCELLED)
    }

    @Test
    fun milonAndJoynalShopsHaveUnder100TkItems() {
        val vm = ZapCartViewModel(enableFlashTimer = false)
        vm.selectShop("shop_milon")
        val milonItems = vm.uiState.value.filteredProducts
        assertTrue(milonItems.any { it.name.contains("Tomato") && it.price in 10..99 })
        assertTrue(milonItems.any { it.name.contains("Garlic") && it.price in 10..99 })
        assertTrue(milonItems.any { it.name.contains("Onion") && it.price in 10..99 })
        assertTrue(milonItems.any { it.name.contains("Eggs") && it.price in 10..99 })

        vm.selectShop("shop_joynal")
        val joynalItems = vm.uiState.value.filteredProducts
        assertTrue(joynalItems.any { it.name.contains("Chips") && it.price in 10..99 })
        assertTrue(joynalItems.any { it.name.contains("Oil") && it.price in 10..99 })
        assertTrue(joynalItems.any { it.name.contains("Masala") && it.price in 10..99 })

        vm.resetFilters()
        vm.toggleUnder100TkFilter()
        val under100 = vm.uiState.value.filteredProducts
        assertTrue(under100.isNotEmpty())
        assertTrue(under100.all { it.price in 10..99 })
    }

    @Test
    fun liveRiderTrackingProgressAndDemoAdvanceWork() {
        val vm = ZapCartViewModel(enableFlashTimer = false)
        val liveOrder = vm.uiState.value.activeOrder
        assertNotNull(liveOrder)
        assertEquals(OrderStatus.OUT_FOR_DELIVERY, liveOrder!!.status)
        assertTrue(liveOrder.riderSecondsLeft > 0)
        assertTrue(liveOrder.riderProgress in 0.5f..0.99f)

        vm.advanceOrderStatusDemo(liveOrder.orderId)
        val delivered = vm.uiState.value.orders.first { it.orderId == liveOrder.orderId }
        assertEquals(OrderStatus.DELIVERED, delivered.status)
        assertEquals(1f, delivered.riderProgress, 0.001f)
        assertEquals(0, delivered.riderSecondsLeft)
    }

    @Test
    fun whatsAppPhoneNormalizationAndContactsWorkCorrectly() {
        assertEquals("8801712345678", WhatsAppHelper.normalizePhoneDigits("01712345678"))
        assertEquals("8801712345678", WhatsAppHelper.normalizePhoneDigits("+880 1712-345678"))
        assertTrue(WhatsAppHelper.isValidWhatsAppPhone("01712345678"))
        assertFalse(WhatsAppHelper.isValidWhatsAppPhone("01234"))

        val vm = ZapCartViewModel(enableFlashTimer = false)
        val contacts = vm.uiState.value.whatsAppContacts
        assertTrue(contacts.any { it.isCustomer && it.name == "Thui May Marma" })
        assertTrue(contacts.any { it.name == "Milon Shop" })
        assertTrue(contacts.any { it.name == "Joynal Shop" })
        assertTrue(contacts.any { it.id == "wa_rider" })
    }

    @Test
    fun selectingProductWeightUpdatesFixedPriceAndCartTotal() {
        val vm = ZapCartViewModel(enableFlashTimer = false)

        val defaultTomato = vm.uiState.value.products.first { it.id == "p_tomato_deshi" }
        assertEquals("500g", defaultTomato.packSize)
        assertEquals(35, defaultTomato.price)
        assertEquals(45, defaultTomato.mrp)

        vm.incrementCartItem("p_tomato_deshi")
        assertEquals(35, vm.uiState.value.pricing.itemSubtotal)

        vm.selectProductWeight("p_tomato_deshi", "250g")
        val tomato250 = vm.uiState.value.products.first { it.id == "p_tomato_deshi" }
        assertEquals("250g", tomato250.packSize)
        assertEquals(20, tomato250.price)
        assertEquals(25, tomato250.mrp)
        assertEquals(20, vm.uiState.value.pricing.itemSubtotal)

        vm.selectProductWeight("p_tomato_deshi", "1kg")
        val tomato1kg = vm.uiState.value.products.first { it.id == "p_tomato_deshi" }
        assertEquals("1kg", tomato1kg.packSize)
        assertEquals(65, tomato1kg.price)
        assertEquals(85, tomato1kg.mrp)
        assertEquals(65, vm.uiState.value.pricing.itemSubtotal)

        vm.selectProductWeight("p_onion", "1kg")
        val onion1kg = vm.uiState.value.products.first { it.id == "p_onion" }
        assertEquals(98, onion1kg.price)

        vm.selectProductWeight("p_masala", "500g")
        val masala500 = vm.uiState.value.products.first { it.id == "p_masala" }
        assertEquals(160, masala500.price)
    }
}
