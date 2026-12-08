package com.example.model

enum class ProductCategory(
    val id: String,
    val label: String,
    val shortLabel: String,
    val accentHex: Long,
    val bgHex: Long
) {
    ALL("all", "All Items", "All", 0xFF0C831F, 0xFFEAF6EC),
    FRESH_PRODUCE("fresh_produce", "Fresh Produce", "Produce", 0xFF15803D, 0xFFDCFCE7),
    GROCERY_STAPLES("staples", "Oil, Masala & Staples", "Oil & Masala", 0xFFB45309, 0xFFFEF3C7),
    DAIRY_BREAD("dairy_bread", "Dairy, Eggs & Bread", "Dairy & Eggs", 0xFF0369A1, 0xFFE0F2FE),
    MUNCHIES_BEVERAGES("munchies", "Chips & Beverages", "Chips & Drinks", 0xFFD97706, 0xFFFFEDD5),
    INSTANT_FOOD("instant_food", "Instant Food", "Instant", 0xFFEA580C, 0xFFFEE2E2),
    PERSONAL_CARE("personal_care", "Personal Care", "Care", 0xFF9333EA, 0xFFF3E8FF),
    HOUSEHOLD("household", "Household", "Home", 0xFF0F766E, 0xFFCCFBF1)
}

enum class SortOption(val label: String) {
    RELEVANCE("Featured"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    TOP_RATED("Top Rated"),
    HIGHEST_DISCOUNT("Best Discount")
}

data class LocalShop(
    val id: String,
    val name: String,
    val area: String,
    val specialty: String,
    val etaMinutes: Int,
    val rating: Double,
    val accentHex: Long
)

enum class ProductVisualType {
    AVOCADO, TOMATO, GARLIC, ONION, CHILI, SPINACH, BANANA,
    MILK, EGGS, BREAD, GREEK_YOGURT, BUTTER,
    KETTLE_CHIPS, SPARKLING_SODA, COLD_BREW, COOKIES,
    OIL, MASALA,
    RAMEN, PASTA, PROTEIN_OATS, DUMPLINGS,
    FACE_WASH, SUNSCREEN, BODY_LOTION, TOOTHPASTE,
    DETERGENT, DISH_GEL, PAPER_TOWEL, SURFACE_SPRAY
}

data class ProductWeightOption(
    val label: String,
    val price: Int,
    val mrp: Int
)

data class Product(
    val id: String,
    val name: String,
    val brand: String,
    val shopId: String,
    val shopName: String,
    val category: ProductCategory,
    val packSize: String,
    val mrp: Int,
    val price: Int,
    val stockCount: Int,
    val isFlashDeal: Boolean = false,
    val rating: Double = 4.7,
    val ratingCount: String = "1.2k",
    val nutritionOrUsage: String,
    val description: String,
    val shelfLife: String,
    val originInfo: String,
    val visualType: ProductVisualType,
    val badgeText: String? = null,
    val weightOptions: List<ProductWeightOption> = emptyList()
) {
    val discountPercent: Int
        get() = if (mrp > price && mrp > 0) (((mrp - price) * 100.0) / mrp).toInt() else 0
}

data class ServiceableZone(
    val pinCode: String,
    val areaName: String,
    val city: String,
    val darkStoreName: String,
    val etaMinutes: Int,
    val distanceKm: Double,
    val activeRidersNearby: Int
)

sealed interface LocationState {
    data class Serviceable(
        val zone: ServiceableZone,
        val detectedViaGps: Boolean = false
    ) : LocationState

    data class OutOfZone(
        val pinCode: String,
        val message: String
    ) : LocationState
}

data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val lineTotal: Int get() = product.price * quantity
    val lineMrpTotal: Int get() = product.mrp * quantity
}

data class PromoCoupon(
    val code: String,
    val title: String,
    val description: String,
    val minOrderAmount: Int,
    val flatDiscount: Int = 0,
    val percentDiscount: Int = 0,
    val maxDiscountCap: Int = 0
) {
    fun calculateDiscount(subtotal: Int): Int {
        if (subtotal < minOrderAmount) return 0
        return if (percentDiscount > 0) {
            val raw = (subtotal * percentDiscount) / 100
            if (maxDiscountCap > 0) minOf(raw, maxDiscountCap) else raw
        } else {
            minOf(flatDiscount, subtotal)
        }
    }
}

data class DeliveryAddress(
    val id: String,
    val label: String,
    val recipientName: String,
    val phone: String,
    val flatAndBuilding: String,
    val streetAndLandmark: String,
    val pinCode: String,
    val isDefault: Boolean = false
)

enum class PaymentMethod(
    val id: String,
    val title: String,
    val subtitle: String,
    val demoNote: String,
    val accentHex: Long,
    val requiresBdWallet: Boolean = false
) {
    BKASH(
        id = "bkash",
        title = "bKash",
        subtitle = "Bangladesh Mobile Wallet (01XXXXXXXXX)",
        demoNote = "Demo Mode • Simulated bKash Bangladesh checkout",
        accentHex = 0xFFE2136E,
        requiresBdWallet = true
    ),
    NAGAD(
        id = "nagad",
        title = "Nagad",
        subtitle = "Bangladesh MFS Wallet (01XXXXXXXXX)",
        demoNote = "Demo Mode • Simulated Nagad Bangladesh checkout",
        accentHex = 0xFFF26522,
        requiresBdWallet = true
    ),
    UPI(
        id = "upi",
        title = "UPI Instant Pay",
        subtitle = "GPay, PhonePe, Paytm, BHIM",
        demoNote = "Demo Mode • Instant simulated approval",
        accentHex = 0xFF0C831F
    ),
    CARD(
        id = "card",
        title = "Credit / Debit Card",
        subtitle = "Visa, Mastercard, RuPay",
        demoNote = "Demo Mode • No real charge",
        accentHex = 0xFF1D4ED8
    ),
    COD(
        id = "cod",
        title = "Cash on Delivery",
        subtitle = "Pay when rider arrives at door",
        demoNote = "Demo Mode • Pay at doorstep",
        accentHex = 0xFF0F766E
    )
}

enum class OrderStatus(
    val stepIndex: Int,
    val title: String,
    val subtitle: String
) {
    CONFIRMED(0, "Order Confirmed", "Order received by shop & hub"),
    PACKING(1, "Packing at Shop", "Pickers are sealing your items safely"),
    OUT_FOR_DELIVERY(2, "Out for Delivery", "Courier is zipping toward your address"),
    DELIVERED(3, "Delivered", "Dropped off safely at your doorstep"),
    CANCELLED(-1, "Cancelled", "Order cancelled & stock restored")
}

data class OrderRecord(
    val orderId: String,
    val placedAtLabel: String,
    val etaMinutes: Int,
    val status: OrderStatus,
    val items: List<CartItem>,
    val itemSubtotal: Int,
    val handlingFee: Int,
    val deliveryFee: Int,
    val riderTip: Int = 0,
    val discountAmount: Int,
    val taxes: Int,
    val grandTotal: Int,
    val address: DeliveryAddress,
    val paymentMethod: PaymentMethod,
    val darkStoreName: String,
    val riderName: String,
    val appliedCouponCode: String? = null,
    val deliveryInstructions: List<String> = emptyList(),
    val deliveryNote: String = "",
    val userRating: Int? = null,
    val paymentWalletNumber: String? = null,
    val codChangePreference: String? = null,
    val riderProgress: Float = 1f,
    val riderSecondsLeft: Int = 0,
    val riderLocationText: String = "Delivered at Chittmorom Boro Para"
)

data class CartPricingBreakdown(
    val itemCount: Int,
    val itemSubtotal: Int,
    val totalMrp: Int,
    val productSavings: Int,
    val handlingFee: Int,
    val deliveryFee: Int,
    val riderTip: Int,
    val freeDeliveryThreshold: Int,
    val amountToFreeDelivery: Int,
    val couponDiscount: Int,
    val taxes: Int,
    val grandTotal: Int
)

data class WhatsAppContact(
    val id: String,
    val name: String,
    val role: String,
    val phone: String,
    val defaultMessage: String,
    val isCustomer: Boolean = false
)

data class WhatsAppCallLog(
    val id: String,
    val contactName: String,
    val phone: String,
    val callMode: String,
    val timestampLabel: String,
    val statusNote: String
)
