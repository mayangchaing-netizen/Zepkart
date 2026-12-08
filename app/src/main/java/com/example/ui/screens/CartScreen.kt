package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CartItem
import com.example.model.LocationState
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.ProductVisualArtwork
import com.example.ui.components.QuantityStepperButton
import com.example.ui.theme.ZapAmberFlash
import com.example.ui.theme.ZapVoltDark
import com.example.ui.theme.ZapVoltLime
import com.example.viewmodel.ZapCartUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CartScreen(
    state: ZapCartUiState,
    onBack: () -> Unit,
    onAddProduct: (String) -> Unit,
    onRemoveProduct: (String) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onRemoveCoupon: () -> Unit,
    onClearCouponError: () -> Unit,
    onSelectRiderTip: (Int) -> Unit,
    onToggleDeliveryInstruction: (String) -> Unit,
    onUpdateDeliveryNote: (String) -> Unit,
    onProceedToCheckout: () -> Unit
) {
    val pricing = state.pricing
    var couponInput by remember { mutableStateOf("") }

    LiquidGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Your Cart",
                                style = MaterialTheme.typography.titleLarge
                            )
                            val etaText = (state.locationState as? LocationState.Serviceable)?.let {
                                "Delivery in ${it.zone.etaMinutes} mins • ${it.zone.darkStoreName}"
                            } ?: "Select serviceable location"
                            Text(
                                text = etaText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("cart_back_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White.copy(alpha = 0.65f)
                    )
                )
            },
            bottomBar = {
                if (state.cartItems.isNotEmpty()) {
                    LiquidGlassCard(
                        shape = RoundedCornerShape(28.dp),
                        elevation = 14.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "৳${pricing.grandTotal}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "You save ৳${pricing.productSavings + pricing.couponDiscount} total",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Button(
                                onClick = onProceedToCheckout,
                                shape = RoundedCornerShape(24.dp),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("proceed_checkout_button")
                            ) {
                                Text(
                                    text = "Proceed to Checkout",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
        if (state.cartItems.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(28.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_cart),
                        contentDescription = "Empty cart illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(190.dp)
                            .clip(RoundedCornerShape(24.dp))
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Your basket is empty",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Add farm-fresh produce, dairy, snacks, or daily essentials for 10-minute delivery.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onBack,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Start Shopping")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Free-delivery progress bar card
                item(key = "delivery_progress") {
                    val progress = (pricing.itemSubtotal.toFloat() / pricing.freeDeliveryThreshold.toFloat())
                        .coerceIn(0f, 1f)
                    LiquidGlassCard(
                        shape = RoundedCornerShape(22.dp),
                        tintColor = if (pricing.amountToFreeDelivery == 0) MaterialTheme.colorScheme.primary else null,
                        isHighlighted = pricing.amountToFreeDelivery == 0
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (pricing.amountToFreeDelivery == 0) {
                                        Icons.Rounded.CheckCircle
                                    } else {
                                        Icons.Rounded.LocalShipping
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (pricing.amountToFreeDelivery == 0) {
                                        "Yay! FREE express delivery unlocked (saved ৳25)"
                                    } else {
                                        "Add ৳${pricing.amountToFreeDelivery} more to unlock FREE delivery"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                strokeCap = StrokeCap.Round,
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                            )
                            if (pricing.itemSubtotal < 99) {
                                Text(
                                    text = "Small-cart fee of ৳15 applies below ৳99 (${99 - pricing.itemSubtotal} away from waiver)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ZapAmberFlash,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Cart Items Card
                item(key = "cart_items_card") {
                    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(6.dp), color = ZapVoltLime) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = ZapVoltDark,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "${pricing.itemCount} ITEMS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ZapVoltDark
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Shipment from Dark Store",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            state.cartItems.forEachIndexed { idx, item ->
                                CartItemRow(
                                    item = item,
                                    onAdd = { onAddProduct(item.product.id) },
                                    onRemove = { onRemoveProduct(item.product.id) }
                                )
                                if (idx < state.cartItems.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                        modifier = Modifier.padding(vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Coupon / Promo Code Card
                item(key = "coupon_section") {
                    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Coupons & Offers",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (state.appliedCoupon != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = "${state.appliedCoupon.code} Applied!",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "Saving ৳${pricing.couponDiscount} on this order",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        IconButton(onClick = onRemoveCoupon) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove coupon"
                                            )
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = couponInput,
                                        onValueChange = {
                                            couponInput = it.uppercase()
                                            onClearCouponError()
                                        },
                                        placeholder = { Text("Enter promo code (e.g. ZAP50)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Characters,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = { onApplyCoupon(couponInput) }
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("coupon_input")
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { onApplyCoupon(couponInput) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("apply_coupon_button")
                                    ) {
                                        Text("Apply")
                                    }
                                }

                                if (state.couponError != null) {
                                    Text(
                                        text = state.couponError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 10.dp)
                                ) {
                                    state.availableCoupons.forEach { coupon ->
                                        AssistChip(
                                            onClick = {
                                                couponInput = coupon.code
                                                onApplyCoupon(coupon.code)
                                            },
                                            label = {
                                                Text(
                                                    text = "${coupon.code} • ${coupon.title}",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Delivery Instructions & Rider Tip Card
                item(key = "delivery_prefs_and_tip") {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.EditNote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Delivery Instructions",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(
                                        "Leave at door",
                                        "Don't ring bell",
                                        "Call on arrival",
                                        "Leave with guard"
                                    ).forEach { tag ->
                                        val selected = state.selectedDeliveryInstructions.contains(tag)
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onToggleDeliveryInstruction(tag) },
                                            label = { Text(tag, style = MaterialTheme.typography.bodySmall) }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = state.customDeliveryNote,
                                    onValueChange = onUpdateDeliveryNote,
                                    placeholder = { Text("Add gate code or landmark note (optional)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = null,
                                        tint = Color(0xFFE11D48),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Tip Your Courier Partner",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "100% of your tip goes directly to the rider",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    listOf(0, 10, 20, 30).forEach { tip ->
                                        val selected = state.riderTip == tip
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onSelectRiderTip(tip) },
                                            label = {
                                                Text(
                                                    text = if (tip == 0) "No Tip" else "৳$tip",
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                            },
                                            modifier = Modifier.testTag("tip_chip_$tip")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bill Details Card
                item(key = "bill_summary") {
                    LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Receipt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Bill Summary",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))
                            BillRow("Item Subtotal", "৳${pricing.itemSubtotal}")
                            if (pricing.productSavings > 0) {
                                BillRow(
                                    label = "MRP Discount Savings",
                                    value = "-৳${pricing.productSavings}",
                                    valueColor = MaterialTheme.colorScheme.primary
                                )
                            }
                            BillRow(
                                label = if (pricing.itemSubtotal < 99) {
                                    "Handling + Small Cart Fee"
                                } else {
                                    "Cold-Pack & Handling Fee"
                                },
                                value = "৳${pricing.handlingFee}"
                            )
                            BillRow(
                                label = "Express Delivery Fee",
                                value = if (pricing.deliveryFee == 0) "FREE" else "৳${pricing.deliveryFee}",
                                valueColor = if (pricing.deliveryFee == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (pricing.riderTip > 0) {
                                BillRow(
                                    label = "Courier Partner Tip",
                                    value = "৳${pricing.riderTip}"
                                )
                            }
                            if (pricing.couponDiscount > 0) {
                                BillRow(
                                    label = "Coupon (${state.appliedCoupon?.code})",
                                    value = "-৳${pricing.couponDiscount}",
                                    valueColor = MaterialTheme.colorScheme.primary
                                )
                            }
                            BillRow("Taxes & GST (5%)", "৳${pricing.taxes}")

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )

                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Grand Total",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "৳${pricing.grandTotal}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        ProductVisualArtwork(
            visualType = item.product.visualType,
            modifier = Modifier.size(62.dp),
            iconSize = 28.dp,
            cornerRadius = 12.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.product.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${item.product.packSize} • ${item.product.stockCount - item.quantity} left in hub",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = "৳${item.lineTotal}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (item.lineMrpTotal > item.lineTotal) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "৳${item.lineMrpTotal}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = TextDecoration.LineThrough
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        QuantityStepperButton(
            quantity = item.quantity,
            stockCount = item.product.stockCount,
            onAdd = onAdd,
            onRemove = onRemove,
            productId = item.product.id
        )
    }
}

@Composable
private fun BillRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = valueColor
        )
    }
}
