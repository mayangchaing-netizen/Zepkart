package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val ZapDarkColorScheme = darkColorScheme(
    primary = ZapEmeraldLight,
    onPrimary = Color(0xFF04260D),
    primaryContainer = ZapEmeraldDark,
    onPrimaryContainer = ZapMintContainer,
    secondary = ZapVoltLime,
    onSecondary = ZapVoltDark,
    secondaryContainer = Color(0xFF2B3D08),
    onSecondaryContainer = ZapVoltLime,
    tertiary = ZapAmberFlash,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF4A2000),
    onTertiaryContainer = ZapAmberContainer,
    background = ZapCanvasDark,
    onBackground = ZapTextLight,
    surface = ZapSurfaceDark,
    onSurface = ZapTextLight,
    surfaceVariant = ZapSurfaceVariantDark,
    onSurfaceVariant = ZapTextMutedDark,
    outline = ZapOutlineDark,
    error = Color(0xFFFF6B6B),
    errorContainer = Color(0xFF491414),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val ZapLightColorScheme = lightColorScheme(
    primary = ZapEmerald,
    onPrimary = Color.White,
    primaryContainer = ZapMintContainer,
    onPrimaryContainer = ZapEmeraldDark,
    secondary = ZapVoltLime,
    onSecondary = ZapVoltDark,
    secondaryContainer = ZapMintSurface,
    onSecondaryContainer = ZapEmeraldDark,
    tertiary = ZapAmberFlash,
    onTertiary = Color.White,
    tertiaryContainer = ZapAmberContainer,
    onTertiaryContainer = Color(0xFF6B2A00),
    background = ZapCanvasLight,
    onBackground = ZapInkDark,
    surface = ZapSurfaceWhite,
    onSurface = ZapInkDark,
    surfaceVariant = ZapSurfaceVariantLight,
    onSurfaceVariant = ZapInkMuted,
    outline = ZapOutlineLight,
    error = ZapErrorRed,
    errorContainer = ZapErrorContainer,
    onErrorContainer = Color(0xFF690005)
)

val ZapShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ZapCartTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ZapDarkColorScheme
        else -> ZapLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ZapTypography,
        shapes = ZapShapes,
        content = content
    )
}
