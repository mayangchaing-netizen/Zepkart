package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassDarkBottom
import com.example.ui.theme.GlassDarkTop
import com.example.ui.theme.GlassLightBottom
import com.example.ui.theme.GlassLightTop
import com.example.ui.theme.GlassSpecularBright
import com.example.ui.theme.GlassSpecularSoft
import com.example.ui.theme.ZapEmerald
import com.example.ui.theme.ZapEmeraldDark
import com.example.ui.theme.ZapVoltLime

/**
 * Luminous ambient backdrop behind Liquid Glass layers, inspired by iOS 26 Liquid Glass.
 * Soft organic color orbs give translucent cards depth, refraction, and specular contrast.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val baseBg = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top-left luminous emerald orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF145C3E).copy(alpha = 0.55f), Color.Transparent)
                    } else {
                        listOf(Color(0xFF8BE8BA).copy(alpha = 0.45f), Color.Transparent)
                    },
                    center = Offset(w * 0.12f, h * 0.10f),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.12f, h * 0.10f)
            )

            // Top-right cool aqua/sky refraction orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF0E4A5C).copy(alpha = 0.42f), Color.Transparent)
                    } else {
                        listOf(Color(0xFF9DE6F5).copy(alpha = 0.42f), Color.Transparent)
                    },
                    center = Offset(w * 0.92f, h * 0.22f),
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = Offset(w * 0.92f, h * 0.22f)
            )

            // Mid-left soft lime/mint glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(ZapVoltLime.copy(alpha = 0.08f), Color.Transparent)
                    } else {
                        listOf(ZapVoltLime.copy(alpha = 0.24f), Color.Transparent)
                    },
                    center = Offset(w * 0.18f, h * 0.58f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.18f, h * 0.58f)
            )

            // Bottom-right serene pearl-teal orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(ZapEmeraldDark.copy(alpha = 0.48f), Color.Transparent)
                    } else {
                        listOf(Color(0xFFA7F3D0).copy(alpha = 0.40f), Color.Transparent)
                    },
                    center = Offset(w * 0.85f, h * 0.86f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.85f, h * 0.86f)
            )
        }

        content()
    }
}

/**
 * Translucent iOS-style Liquid Glass container with specular diagonal edge bevel,
 * frosted multi-stop sheen, and soft ambient elevation shadow.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    tintColor: Color? = null,
    isHighlighted: Boolean = false,
    elevation: Dp = 6.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()

    val fillBrush = when {
        tintColor != null -> Brush.verticalGradient(
            colors = listOf(
                tintColor.copy(alpha = if (isDark) 0.42f else 0.22f),
                tintColor.copy(alpha = if (isDark) 0.26f else 0.12f)
            )
        )
        isDark -> Brush.verticalGradient(
            colors = listOf(GlassDarkTop, GlassDarkBottom)
        )
        else -> Brush.verticalGradient(
            colors = listOf(GlassLightTop, GlassLightBottom)
        )
    }

    val borderBrush = when {
        isHighlighted && tintColor != null -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.90f),
                tintColor.copy(alpha = 0.85f),
                Color.White.copy(alpha = 0.65f)
            )
        )
        isHighlighted -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.95f),
                ZapEmerald.copy(alpha = 0.70f),
                Color.White.copy(alpha = 0.65f)
            )
        )
        isDark -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.30f),
                Color.White.copy(alpha = 0.08f),
                Color(0xFF6EE7B7).copy(alpha = 0.22f)
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(
                GlassSpecularBright,
                Color(0xFFD9ECE5).copy(alpha = 0.65f),
                GlassSpecularSoft
            )
        )
    }

    val shadowTint = if (isHighlighted) ZapEmerald.copy(alpha = 0.24f) else Color(0xFF0A2E20).copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowTint,
                spotColor = shadowTint
            )
            .clip(shape)
            .background(fillBrush)
            .border(
                width = if (isHighlighted) 1.5.dp else 1.dp,
                brush = borderBrush,
                shape = shape
            ),
        content = content
    )
}

/**
 * Rich tinted Liquid Glass surface used for floating headers, active pills, and floating docks.
 */
@Composable
fun TintedLiquidGlassSurface(
    baseColor: Color,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 12.dp,
    alphaTop: Float = 0.92f,
    alphaBottom: Float = 0.80f,
    content: @Composable BoxScope.() -> Unit
) {
    val fillBrush = Brush.verticalGradient(
        colors = listOf(
            baseColor.copy(alpha = alphaTop),
            baseColor.copy(alpha = alphaBottom)
        )
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.58f),
            Color.White.copy(alpha = 0.16f),
            Color.White.copy(alpha = 0.36f)
        )
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = baseColor.copy(alpha = 0.35f),
                spotColor = baseColor.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(fillBrush)
            .border(width = 1.dp, brush = rimBrush, shape = shape),
        content = content
    )
}

/**
 * Reusable Liquid Glass specular modifier for chips, pills, and text fields.
 */
@Composable
fun Modifier.liquidGlassSurface(
    shape: Shape = RoundedCornerShape(20.dp),
    isSelected: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary
): Modifier {
    val isDark = isSystemInDarkTheme()
    val fill = when {
        isSelected -> Brush.verticalGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.94f),
                accentColor.copy(alpha = 0.80f)
            )
        )
        isDark -> Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1A332A).copy(alpha = 0.78f),
                Color(0xFF11221C).copy(alpha = 0.62f)
            )
        )
        else -> Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.84f),
                Color(0xFFF1F8F6).copy(alpha = 0.64f)
            )
        )
    }

    val rim = when {
        isSelected -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.65f),
                Color.White.copy(alpha = 0.20f),
                Color.White.copy(alpha = 0.42f)
            )
        )
        isDark -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.18f)
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.95f),
                Color(0xFFCDE3DC).copy(alpha = 0.65f),
                Color.White.copy(alpha = 0.70f)
            )
        )
    }

    return this
        .shadow(
            elevation = if (isSelected) 6.dp else 2.dp,
            shape = shape,
            ambientColor = if (isSelected) accentColor.copy(alpha = 0.30f) else Color(0xFF0A2E20).copy(alpha = 0.10f),
            spotColor = if (isSelected) accentColor.copy(alpha = 0.30f) else Color(0xFF0A2E20).copy(alpha = 0.10f)
        )
        .clip(shape)
        .background(fill)
        .border(width = 1.dp, brush = rim, shape = shape)
}
