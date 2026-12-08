package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.ZapEmeraldDark
import com.example.ui.theme.ZapGoldStar
import com.example.ui.theme.ZapVoltDark
import com.example.ui.theme.ZapVoltLime
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderTrackingScreen(
    order: OrderRecord?,
    onBackToHome: () -> Unit,
    onOpenHistory: () -> Unit,
    onAdvanceDemoStep: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onRateOrder: (String, Int) -> Unit,
    onWhatsAppCallContact: (name: String, phone: String, message: String, isVoiceCall: Boolean) -> Unit,
    onOpenWhatsAppSheet: () -> Unit
) {
    LiquidGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = order?.let { "Order ${it.orderId}" } ?: "Order Tracking",
                                style = MaterialTheme.typography.titleLarge
                            )
                            if (order != null) {
                                Text(
                                    text = order.darkStoreName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackToHome, modifier = Modifier.testTag("tracking_back_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Home"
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenHistory,
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("All Orders")
                        }
                        Button(
                            onClick = onBackToHome,
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("continue_shopping_button")
                        ) {
                            Text("Shop More")
                        }
                    }
                }
            }
        ) { innerPadding ->
        if (order == null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().padding(innerPadding)
            ) {
                Text("Order not found")
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Live Delivery Card
            item(key = "hero_tracking") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_delivery_rider),
                        contentDescription = "Express courier on electric scooter",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ZapEmeraldDark.copy(alpha = 0.75f),
                                        Color.Transparent,
                                        ZapEmeraldDark.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ZapVoltLime
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = ZapVoltDark,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    val mins = order.riderSecondsLeft / 60
                                    val secs = order.riderSecondsLeft % 60
                                    val countdownText = if (order.riderSecondsLeft > 0) {
                                        "%02d:%02d".format(mins, secs)
                                    } else {
                                        "${order.etaMinutes} MINS"
                                    }
                                    Text(
                                        text = when (order.status) {
                                            OrderStatus.DELIVERED -> "DELIVERED ON TIME"
                                            OrderStatus.CANCELLED -> "CANCELLED"
                                            else -> "ON TIME • $countdownText"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ZapVoltDark
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                val paymentBadge = when {
                                    order.paymentWalletNumber != null ->
                                        "${order.paymentMethod.title} • ${order.paymentWalletNumber}"
                                    order.codChangePreference != null ->
                                        "${order.paymentMethod.title} • ${order.codChangePreference}"
                                    else -> order.paymentMethod.title
                                }
                                Text(
                                    text = paymentBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = order.status.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Text(
                                text = "${order.riderLocationText} • Partner: ${order.riderName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            // Live Rider Location & On-Time Tracker Map Card
            if (order.status != OrderStatus.CANCELLED) {
                item(key = "live_rider_map") {
                    LiveRiderMapCard(order = order)
                }
                item(key = "whatsapp_quick_call") {
                    WhatsAppOrderCallCard(
                        order = order,
                        onCallRider = {
                            onWhatsAppCallContact(
                                order.riderName,
                                "+880 1911-778899",
                                "Hi ${order.riderName}, calling regarding ZapCart order ${order.orderId} at ${order.address.flatAndBuilding}.",
                                true
                            )
                        },
                        onCallShop = {
                            val isJoynal = order.darkStoreName.contains("Joynal", ignoreCase = true)
                            val shopPhone = if (isJoynal) "+880 1811-445566" else "+880 1711-223344"
                            onWhatsAppCallContact(
                                order.darkStoreName,
                                shopPhone,
                                "Hello ${order.darkStoreName}, customer ${order.address.recipientName} calling about order ${order.orderId}.",
                                true
                            )
                        },
                        onOpenDirectory = onOpenWhatsAppSheet
                    )
                }
            }

            // Live Order Status Timeline
            item(key = "timeline") {
                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Live Order Status",
                                style = MaterialTheme.typography.titleLarge
                            )
                            if (order.status != OrderStatus.DELIVERED && order.status != OrderStatus.CANCELLED) {
                                AssistChip(
                                    onClick = { onAdvanceDemoStep(order.orderId) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.FastForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text("Next Demo Step", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (order.status == OrderStatus.CANCELLED) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Cancel,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "This order was cancelled before packing. Items have been returned to dark-store inventory.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        } else {
                            val timelineSteps = OrderStatus.entries.filter { it != OrderStatus.CANCELLED }
                            timelineSteps.forEachIndexed { idx, step ->
                                val isCompleted = order.status.stepIndex > step.stepIndex ||
                                    (order.status == OrderStatus.DELIVERED && step == OrderStatus.DELIVERED)
                                val isCurrent = order.status == step && order.status != OrderStatus.DELIVERED
                                val icon: ImageVector = when (step) {
                                    OrderStatus.CONFIRMED -> Icons.Rounded.CheckCircle
                                    OrderStatus.PACKING -> Icons.Rounded.Inventory2
                                    OrderStatus.OUT_FOR_DELIVERY -> Icons.Rounded.DeliveryDining
                                    OrderStatus.DELIVERED -> Icons.Rounded.Storefront
                                    OrderStatus.CANCELLED -> Icons.Rounded.Cancel
                                }

                                TimelineStepRow(
                                    title = step.title,
                                    subtitle = step.subtitle,
                                    icon = icon,
                                    isCompleted = isCompleted,
                                    isCurrent = isCurrent,
                                    showConnector = idx < timelineSteps.lastIndex
                                )
                            }
                        }

                        if (order.status == OrderStatus.CONFIRMED) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { onCancelOrder(order.orderId) },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("cancel_order_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cancel,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cancel Order (Before Packing)")
                            }
                        }
                    }
                }
            }

            // Rate Delivery Card once Delivered
            if (order.status == OrderStatus.DELIVERED) {
                item(key = "rate_delivery") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        ) {
                            Text(
                                text = if (order.userRating == null) {
                                    "Rate Your 10-Min Delivery"
                                } else {
                                    "You rated this delivery ${order.userRating}/5"
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Courier: ${order.riderName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                (1..5).forEach { star ->
                                    val filled = (order.userRating ?: 0) >= star
                                    IconButton(
                                        onClick = { onRateOrder(order.orderId, star) },
                                        modifier = Modifier.testTag("rate_star_$star")
                                    ) {
                                        Icon(
                                            imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                            contentDescription = "Rate $star stars",
                                            tint = if (filled) ZapGoldStar else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Delivery Address & Items Summary
            item(key = "order_details") {
                LiquidGlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Delivering to ${order.address.label} (${order.address.pinCode})",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${order.address.flatAndBuilding}, ${order.address.streetAndLandmark}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        Text(
                            text = "Items (${order.items.sumOf { it.quantity }})",
                            style = MaterialTheme.typography.titleSmall
                        )
                        order.items.forEach { item ->
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${item.quantity}x ${item.product.name} (${item.product.packSize})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Text(
                                    text = "৳${item.lineTotal}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Paid (${order.paymentMethod.title})", style = MaterialTheme.typography.titleMedium)
                            Text("৳${order.grandTotal}", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun TimelineStepRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isCompleted: Boolean,
    isCurrent: Boolean,
    showConnector: Boolean
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCompleted -> MaterialTheme.colorScheme.primary
                            isCurrent -> ZapVoltLime
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Rounded.Check else icon,
                    contentDescription = null,
                    tint = when {
                        isCompleted -> MaterialTheme.colorScheme.onPrimary
                        isCurrent -> ZapVoltDark
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(18.dp)
                )
            }
            if (showConnector) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(34.dp)
                        .background(
                            if (isCompleted) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.padding(top = 2.dp, bottom = if (showConnector) 14.dp else 0.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isCompleted || isCurrent) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                if (isCurrent) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primary) {
                        Text(
                            text = "IN PROGRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun LiveRiderMapCard(order: OrderRecord) {
    val animatedProgress by animateFloatAsState(
        targetValue = order.riderProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700),
        label = "rider_route_progress"
    )
    val pulseTransition = rememberInfiniteTransition(label = "rider_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )

    val mins = order.riderSecondsLeft / 60
    val secs = order.riderSecondsLeft % 60
    val timerLabel = if (order.status == OrderStatus.DELIVERED) {
        "ARRIVED"
    } else if (order.riderSecondsLeft > 0) {
        "%02d:%02d left".format(mins, secs)
    } else {
        "${order.etaMinutes} min ETA"
    }

    LiquidGlassCard(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_rider_map_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Live Rider Location",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = order.riderLocationText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = timerLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFEFF7F1))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
            ) {
                val widthPx = constraints.maxWidth.toFloat()
                val heightPx = constraints.maxHeight.toFloat()

                val startPt = Offset(widthPx * 0.12f, heightPx * 0.70f)
                val midPt = Offset(widthPx * 0.50f, heightPx * 0.28f)
                val endPt = Offset(widthPx * 0.88f, heightPx * 0.70f)

                val riderPt = if (animatedProgress <= 0.5f) {
                    val t = animatedProgress * 2f
                    Offset(
                        x = startPt.x + (midPt.x - startPt.x) * t,
                        y = startPt.y + (midPt.y - startPt.y) * t
                    )
                } else {
                    val t = (animatedProgress - 0.5f) * 2f
                    Offset(
                        x = midPt.x + (endPt.x - midPt.x) * t,
                        y = midPt.y + (endPt.y - midPt.y) * t
                    )
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val gridColor = Color(0xFF0C831F).copy(alpha = 0.08f)
                    for (i in 1..4) {
                        val y = size.height * i / 5f
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 2f)
                    }
                    for (i in 1..5) {
                        val x = size.width * i / 6f
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 2f)
                    }

                    // Dashed remaining route
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                    drawLine(
                        color = Color(0xFF9FB4A3),
                        start = startPt,
                        end = midPt,
                        strokeWidth = 7f,
                        cap = StrokeCap.Round,
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = Color(0xFF9FB4A3),
                        start = midPt,
                        end = endPt,
                        strokeWidth = 7f,
                        cap = StrokeCap.Round,
                        pathEffect = dashEffect
                    )

                    // Completed green route up to rider
                    if (animatedProgress <= 0.5f) {
                        drawLine(
                            color = Color(0xFF0C831F),
                            start = startPt,
                            end = riderPt,
                            strokeWidth = 8f,
                            cap = StrokeCap.Round
                        )
                    } else {
                        drawLine(
                            color = Color(0xFF0C831F),
                            start = startPt,
                            end = midPt,
                            strokeWidth = 8f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0xFF0C831F),
                            start = midPt,
                            end = riderPt,
                            strokeWidth = 8f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Pulse halo behind rider
                    if (order.status != OrderStatus.DELIVERED) {
                        drawCircle(
                            color = Color(0xFFC5F82A).copy(alpha = (1.7f - pulseScale).coerceIn(0f, 0.55f)),
                            radius = 22f * pulseScale,
                            center = riderPt
                        )
                    }
                }

                val density = LocalDensity.current
                val smallPinHalfPx = with(density) { 14.dp.roundToPx() }
                val riderPinHalfPx = with(density) { 17.dp.roundToPx() }

                // Shop pin
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = startPt.x.roundToInt() - smallPinHalfPx,
                                y = startPt.y.roundToInt() - smallPinHalfPx
                            )
                        }
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = "Shop origin",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Customer Home pin (Thui May Marma)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = endPt.x.roundToInt() - smallPinHalfPx,
                                y = endPt.y.roundToInt() - smallPinHalfPx
                            )
                        }
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(ZapEmeraldDark)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = "Customer home",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Animated Rider Pin
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = riderPt.x.roundToInt() - riderPinHalfPx,
                                y = riderPt.y.roundToInt() - riderPinHalfPx
                            )
                        }
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ZapVoltLime)
                        .border(2.dp, ZapEmeraldDark, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeliveryDining,
                        contentDescription = "Live rider ${order.riderName}",
                        tint = ZapVoltDark,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // On Time pill inside map corner
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ZapEmeraldDark,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (order.status == OrderStatus.DELIVERED) "DELIVERED" else "ON TIME",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZapVoltLime,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Rider: ${order.riderName} (${(animatedProgress * 100).roundToInt()}% route)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "To: ${order.address.flatAndBuilding}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun WhatsAppOrderCallCard(
    order: OrderRecord,
    onCallRider: () -> Unit,
    onCallShop: () -> Unit,
    onOpenDirectory: () -> Unit
) {
    LiquidGlassCard(
        shape = RoundedCornerShape(22.dp),
        tintColor = Color(0xFF25D366),
        isHighlighted = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tracking_whatsapp_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF25D366))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneInTalk,
                            contentDescription = null,
                            tint = Color(0xFF052E16),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Customer WhatsApp Calling",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFF075E54)
                        )
                        Text(
                            text = "Direct call to rider (${order.riderName}), shop or customer",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF14532D),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onCallRider,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF075E54),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("tracking_whatsapp_call_rider")
                ) {
                    Text("Call Rider", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onCallShop,
                    border = BorderStroke(1.dp, Color(0xFF075E54)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("tracking_whatsapp_call_shop")
                ) {
                    Text("Call Shop", color = Color(0xFF075E54), style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onOpenDirectory,
                    border = BorderStroke(1.dp, Color(0xFF075E54).copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("tracking_whatsapp_more")
                ) {
                    Text("All", color = Color(0xFF075E54), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
