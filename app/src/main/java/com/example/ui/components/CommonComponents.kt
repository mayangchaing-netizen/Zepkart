package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.ui.theme.ZapAmberFlash
import com.example.ui.theme.ZapEmeraldDark
import com.example.ui.theme.ZapGoldStar
import com.example.ui.theme.ZapVoltDark
import com.example.ui.theme.ZapVoltLime

@Composable
fun QuantityStepperButton(
    quantity: Int,
    stockCount: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    productId: String = ""
) {
    val isOutOfStock = stockCount <= 0
    val maxReached = quantity >= stockCount

    AnimatedContent(
        targetState = quantity > 0,
        label = "stepper_transition",
        modifier = modifier
    ) { inCart ->
        if (!inCart) {
            OutlinedButton(
                onClick = onAdd,
                enabled = !isOutOfStock,
                shape = CircleShape,
                border = BorderStroke(
                    1.25.dp,
                    if (isOutOfStock) {
                        MaterialTheme.colorScheme.outline
                    } else {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                    }
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White.copy(alpha = 0.72f),
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(36.dp)
                    .testTag("add_button_$productId")
            ) {
                Text(
                    text = if (isOutOfStock) "SOLD OUT" else "+ ADD",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        } else {
            TintedLiquidGlassSurface(
                baseColor = MaterialTheme.colorScheme.primary,
                shape = CircleShape,
                elevation = 4.dp,
                alphaTop = 0.94f,
                alphaBottom = 0.84f,
                modifier = Modifier.height(36.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .clickable(onClick = onRemove)
                            .testTag("decrement_$productId")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Decrease quantity",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = quantity.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .clickable(enabled = !maxReached, onClick = onAdd)
                            .testTag("increment_$productId")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Increase quantity",
                            tint = if (maxReached) {
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.4f)
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            },
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductQuickCard(
    product: Product,
    cartQuantity: Int,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    onCardClick: () -> Unit,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onSelectWeight: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val remainingStock = (product.stockCount - cartQuantity).coerceAtLeast(0)

    LiquidGlassCard(
        shape = RoundedCornerShape(22.dp),
        isHighlighted = cartQuantity > 0,
        elevation = if (cartQuantity > 0) 8.dp else 5.dp,
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onCardClick)
            .testTag("product_card_${product.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                ProductVisualArtwork(
                    visualType = product.visualType,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                    iconSize = 42.dp,
                    cornerRadius = 16.dp
                )

                // Glass Discount pill top-left
                if (product.discountPercent > 0) {
                    TintedLiquidGlassSurface(
                        baseColor = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(topStart = 14.dp, bottomEnd = 12.dp),
                        elevation = 2.dp,
                        alphaTop = 0.90f,
                        alphaBottom = 0.78f,
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "${product.discountPercent}% OFF",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Flash deal glass badge top-right
                if (product.isFlashDeal) {
                    Surface(
                        shape = CircleShape,
                        color = ZapVoltLime.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = ZapVoltDark,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "FLASH",
                                style = MaterialTheme.typography.labelSmall,
                                color = ZapVoltDark,
                                fontSize = 9.sp
                            )
                        }
                    }
                }

                if (onToggleFavorite != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.88f),
                                        Color.White.copy(alpha = 0.65f)
                                    )
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.95f), CircleShape)
                            .clickable(onClick = onToggleFavorite)
                            .testTag("fav_button_${product.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove from favorites" else "Save to favorites",
                            tint = if (isFavorite) Color(0xFFE11D48) else Color(0xFF4D625A),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Pack size & Rating
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .liquidGlassSurface(shape = CircleShape, isSelected = false)
                ) {
                    Text(
                        text = product.packSize,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = ZapGoldStar,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = product.rating.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (product.weightOptions.isNotEmpty() && onSelectWeight != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    product.weightOptions.forEach { option ->
                        val isSelected = option.label == product.packSize
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .liquidGlassSurface(
                                    shape = CircleShape,
                                    isSelected = isSelected,
                                    accentColor = MaterialTheme.colorScheme.primary
                                )
                                .clickable { onSelectWeight(option.label) }
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                                .testTag("weight_${product.id}_${option.label}")
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = product.shopName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Stock indicator + Fixed Price tag
            val stockText = when {
                remainingStock == 0 -> "Out of stock"
                remainingStock <= 4 -> "Only $remainingStock left!"
                else -> "$remainingStock in stock"
            }
            val stockColor = when {
                remainingStock == 0 -> MaterialTheme.colorScheme.error
                remainingStock <= 4 -> ZapAmberFlash
                else -> MaterialTheme.colorScheme.primary
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stockText,
                    style = MaterialTheme.typography.labelSmall,
                    color = stockColor
                )
                if (product.weightOptions.isNotEmpty()) {
                    Text(
                        text = "Fixed",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "৳${product.price}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (product.mrp > product.price) {
                        Text(
                            text = "৳${product.mrp}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
                QuantityStepperButton(
                    quantity = cartQuantity,
                    stockCount = product.stockCount,
                    onAdd = onAdd,
                    onRemove = onRemove,
                    productId = product.id
                )
            }
        }
    }
}

@Composable
fun StickyCartBar(
    itemCount: Int,
    grandTotal: Int,
    amountToFreeDelivery: Int,
    onViewCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (itemCount <= 0) return

    TintedLiquidGlassSurface(
        baseColor = ZapEmeraldDark,
        shape = RoundedCornerShape(28.dp),
        elevation = 14.dp,
        alphaTop = 0.88f,
        alphaBottom = 0.78f,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .navigationBarsPadding()
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onViewCart)
            .testTag("sticky_cart_bar")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.28f),
                                    Color.White.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingBag,
                        contentDescription = "Cart items",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "$itemCount ${if (itemCount == 1) "ITEM" else "ITEMS"} • ৳$grandTotal",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = if (amountToFreeDelivery == 0) {
                            "FREE 10-min delivery unlocked!"
                        } else {
                            "Add ৳$amountToFreeDelivery more for FREE delivery"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ZapVoltLime
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.96f),
                                Color(0xFFEAF7F1).copy(alpha = 0.86f)
                            )
                        )
                    )
                    .border(1.dp, Color.White, CircleShape)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = "View Cart",
                        style = MaterialTheme.typography.labelLarge,
                        color = ZapEmeraldDark
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = ZapEmeraldDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
