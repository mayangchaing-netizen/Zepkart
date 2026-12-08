package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.AssistChip
import androidx.compose.ui.text.font.FontWeight
import com.example.model.DeliveryAddress
import com.example.model.LocationState
import com.example.model.PaymentMethod
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.ZapAmberContainer
import com.example.ui.theme.ZapAmberFlash
import com.example.viewmodel.ZapCartUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CheckoutScreen(
    state: ZapCartUiState,
    onBack: () -> Unit,
    onSelectAddress: (String) -> Unit,
    onAddAddress: (label: String, name: String, phone: String, flat: String, street: String, pin: String) -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit,
    onUpdateBdWalletPhone: (String) -> Unit,
    onSelectCodChangePreference: (String) -> Unit,
    onPlaceOrder: () -> Unit
) {
    val pricing = state.pricing
    var showNewAddressForm by remember { mutableStateOf(false) }

    var addrLabel by remember { mutableStateOf("Home") }
    var addrName by remember { mutableStateOf("") }
    var addrPhone by remember { mutableStateOf("") }
    var addrFlat by remember { mutableStateOf("") }
    var addrStreet by remember { mutableStateOf("") }
    var addrPin by remember {
        mutableStateOf((state.locationState as? LocationState.Serviceable)?.zone?.pinCode ?: "560038")
    }
    var formError by remember { mutableStateOf<String?>(null) }

    LiquidGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Checkout", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${pricing.itemCount} items • ৳${pricing.grandTotal}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("checkout_back_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to cart"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White.copy(alpha = 0.65f)
                    )
                )
            },
            bottomBar = {
                LiquidGlassCard(
                    shape = RoundedCornerShape(28.dp),
                    elevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Button(
                            onClick = onPlaceOrder,
                            enabled = !state.isPlacingOrder && state.selectedAddress != null && state.cartItems.isNotEmpty(),
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("place_order_button")
                        ) {
                            if (state.isPlacingOrder) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Confirming with Dark Store...", style = MaterialTheme.typography.labelLarge)
                            } else {
                                Text(
                                    text = "Place Demo Order • ৳${pricing.grandTotal}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Demo / Test Mode Notice
            item(key = "demo_notice") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ZapAmberContainer,
                    border = BorderStroke(1.dp, ZapAmberFlash.copy(alpha = 0.4f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Science,
                            contentDescription = null,
                            tint = ZapAmberFlash,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Demo / Test Payment Mode",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF6B2A00)
                            )
                            Text(
                                text = "All payment methods run in simulated test mode unless live gateway keys are configured.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF7D3300)
                            )
                        }
                    }
                }
            }

            // Delivery Address Selection & Add New Form
            item(key = "address_section") {
                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Delivery Address",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            TextButton(
                                onClick = { showNewAddressForm = !showNewAddressForm },
                                modifier = Modifier.testTag("toggle_add_address")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (showNewAddressForm) "Cancel" else "Add New")
                            }
                        }

                        AnimatedVisibility(visible = showNewAddressForm) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Home", "Work", "Other").forEach { tag ->
                                        val selected = addrLabel == tag
                                        OutlinedButton(
                                            onClick = { addrLabel = tag },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                            )
                                        ) {
                                            Text(
                                                text = tag,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = addrName,
                                    onValueChange = { addrName = it; formError = null },
                                    label = { Text("Recipient Name") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = addrPhone,
                                    onValueChange = { addrPhone = it; formError = null },
                                    label = { Text("Phone Number") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = addrFlat,
                                    onValueChange = { addrFlat = it; formError = null },
                                    label = { Text("Flat / House No. & Building") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = addrStreet,
                                    onValueChange = { addrStreet = it; formError = null },
                                    label = { Text("Street & Nearby Landmark") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = addrPin,
                                    onValueChange = {
                                        if (it.length <= 6 && it.all(Char::isDigit)) addrPin = it
                                        formError = null
                                    },
                                    label = { Text("4–6 Digit PIN / Post Code") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (formError != null) {
                                    Text(
                                        text = formError!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (addrName.isBlank() || addrPhone.isBlank() || addrFlat.isBlank() || addrPin.length !in 4..6) {
                                            formError = "Fill name, phone, flat/building, and a 4–6 digit PIN/post code."
                                        } else {
                                            onAddAddress(addrLabel, addrName, addrPhone, addrFlat, addrStreet, addrPin)
                                            addrName = ""
                                            addrPhone = ""
                                            addrFlat = ""
                                            addrStreet = ""
                                            showNewAddressForm = false
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("Save & Select Address")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        state.addresses.forEach { address ->
                            AddressOptionCard(
                                address = address,
                                isSelected = address.id == state.selectedAddressId,
                                onSelect = { onSelectAddress(address.id) }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            // Payment Method Selection
            item(key = "payment_section") {
                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Payments,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Payment Method",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        PaymentMethod.entries.forEach { method ->
                            val selected = state.selectedPaymentMethod == method
                            val brandColor = Color(method.accentHex)
                            val icon = when (method) {
                                PaymentMethod.BKASH, PaymentMethod.NAGAD -> Icons.Rounded.PhoneAndroid
                                PaymentMethod.UPI -> Icons.Rounded.AccountBalanceWallet
                                PaymentMethod.CARD -> Icons.Rounded.CreditCard
                                PaymentMethod.COD -> Icons.Rounded.LocalShipping
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    brandColor.copy(alpha = 0.08f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                },
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) brandColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectPaymentMethod(method) }
                                    .testTag("payment_option_${method.id}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(brandColor.copy(alpha = 0.14f))
                                        ) {
                                            if (method.requiresBdWallet) {
                                                Text(
                                                    text = if (method == PaymentMethod.BKASH) "bK" else "Ng",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = brandColor
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = null,
                                                    tint = brandColor,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = method.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (method.requiresBdWallet || method == PaymentMethod.COD) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = brandColor.copy(alpha = 0.15f)
                                                    ) {
                                                        Text(
                                                            text = if (method == PaymentMethod.COD) "PAY AT DOOR" else "BD WALLET",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = brandColor,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = method.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = method.demoNote,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ZapAmberFlash,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                        Icon(
                                            imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (selected) brandColor else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    AnimatedVisibility(visible = selected && method.requiresBdWallet) {
                                        Column(modifier = Modifier.padding(top = 10.dp)) {
                                            OutlinedTextField(
                                                value = state.bdWalletPhone,
                                                onValueChange = onUpdateBdWalletPhone,
                                                label = { Text("${method.title} Account Number") },
                                                placeholder = { Text("017XXXXXXXX") },
                                                singleLine = true,
                                                isError = state.bdWalletError != null,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("bd_wallet_phone_input")
                                            )
                                            if (state.bdWalletError != null) {
                                                Text(
                                                    text = state.bdWalletError,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.padding(top = 4.dp)
                                                )
                                            }
                                            AssistChip(
                                                onClick = { onUpdateBdWalletPhone("01712345678") },
                                                label = { Text("Use Demo Number (01712345678)") },
                                                modifier = Modifier
                                                    .padding(top = 4.dp)
                                                    .testTag("fill_demo_bd_wallet")
                                            )
                                        }
                                    }

                                    AnimatedVisibility(visible = selected && method == PaymentMethod.COD) {
                                        Column(modifier = Modifier.padding(top = 10.dp)) {
                                            Text(
                                                text = "Cash preference for rider:",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                listOf(
                                                    "Exact cash ready",
                                                    "Need change for 500",
                                                    "Need change for 1000"
                                                ).forEach { pref ->
                                                    val isPrefSelected = state.codChangePreference == pref
                                                    OutlinedButton(
                                                        onClick = { onSelectCodChangePreference(pref) },
                                                        shape = RoundedCornerShape(10.dp),
                                                        border = BorderStroke(
                                                            1.dp,
                                                            if (isPrefSelected) brandColor else MaterialTheme.colorScheme.outline
                                                        )
                                                    ) {
                                                        Text(
                                                            text = pref,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isPrefSelected) brandColor else MaterialTheme.colorScheme.onSurface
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
                }
            }

            // Order Summary Footer Card
            item(key = "checkout_summary") {
                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "Order Summary",
                            style = MaterialTheme.typography.titleMedium
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Items (${pricing.itemCount})", style = MaterialTheme.typography.bodyMedium)
                            Text("৳${pricing.itemSubtotal}", style = MaterialTheme.typography.titleSmall)
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Handling & Delivery", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = if (pricing.deliveryFee == 0) "৳${pricing.handlingFee} (Free Delivery)" else "৳${pricing.handlingFee + pricing.deliveryFee}",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        if (pricing.riderTip > 0) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Courier Partner Tip", style = MaterialTheme.typography.bodyMedium)
                                Text("৳${pricing.riderTip}", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                        if (pricing.couponDiscount > 0) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Promo Discount", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                Text("-৳${pricing.couponDiscount}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Taxes & GST", style = MaterialTheme.typography.bodyMedium)
                            Text("৳${pricing.taxes}", style = MaterialTheme.typography.titleSmall)
                        }
                        if (state.selectedDeliveryInstructions.isNotEmpty() || state.customDeliveryNote.isNotBlank()) {
                            val prefs = (state.selectedDeliveryInstructions.toList() + listOfNotNull(
                                state.customDeliveryNote.trim().takeIf { it.isNotEmpty() }
                            )).joinToString(" • ")
                            Text(
                                text = "Instructions: $prefs",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("To Pay", style = MaterialTheme.typography.titleLarge)
                            Text("৳${pricing.grandTotal}", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun AddressOptionCard(
    address: DeliveryAddress,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val labelIcon = if (address.label.equals("Work", ignoreCase = true)) {
        Icons.Rounded.Work
    } else {
        Icons.Rounded.Home
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        },
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = labelIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 2.dp).size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${address.label} • ${address.recipientName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${address.flatAndBuilding}, ${address.streetAndLandmark}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = "PIN ${address.pinCode} • ${address.phone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
