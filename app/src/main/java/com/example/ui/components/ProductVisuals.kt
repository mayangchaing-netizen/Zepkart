package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.OilBarrel
import androidx.compose.material.icons.rounded.RamenDining
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Sanitizer
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ProductCategory
import com.example.model.ProductVisualType

data class VisualSpec(
    val icon: ImageVector,
    val primaryTint: Color,
    val bgStart: Color,
    val bgEnd: Color,
    val accentDot: Color,
    @DrawableRes val photoRes: Int? = null
)

fun categoryIcon(category: ProductCategory): ImageVector = when (category) {
    ProductCategory.ALL -> Icons.Rounded.Eco
    ProductCategory.FRESH_PRODUCE -> Icons.Rounded.Eco
    ProductCategory.GROCERY_STAPLES -> Icons.Rounded.LocalFireDepartment
    ProductCategory.DAIRY_BREAD -> Icons.Rounded.BakeryDining
    ProductCategory.MUNCHIES_BEVERAGES -> Icons.Rounded.LocalDrink
    ProductCategory.INSTANT_FOOD -> Icons.Rounded.RamenDining
    ProductCategory.PERSONAL_CARE -> Icons.Rounded.Spa
    ProductCategory.HOUSEHOLD -> Icons.Rounded.CleaningServices
}

fun productVisualSpec(type: ProductVisualType): VisualSpec = when (type) {
    ProductVisualType.AVOCADO -> VisualSpec(
        Icons.Rounded.Eco, Color(0xFF166534), Color(0xFFDCFCE7), Color(0xFFBBF7D0), Color(0xFF84CC16),
        photoRes = R.drawable.img_prod_fresh_produce_1796689486566
    )
    ProductVisualType.TOMATO -> VisualSpec(
        Icons.Rounded.Eco, Color(0xFFDC2626), Color(0xFFFEE2E2), Color(0xFFFECACA), Color(0xFF16A34A),
        photoRes = R.drawable.img_prod_tomato_veggies_1796689484858
    )
    ProductVisualType.GARLIC -> VisualSpec(
        Icons.Rounded.Spa, Color(0xFF92400E), Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFD97706),
        photoRes = R.drawable.img_prod_tomato_veggies_1796689484858
    )
    ProductVisualType.ONION -> VisualSpec(
        Icons.Rounded.Eco, Color(0xFF9333EA), Color(0xFFF3E8FF), Color(0xFFE9D5FF), Color(0xFFA855F7),
        photoRes = R.drawable.img_prod_tomato_veggies_1796689484858
    )
    ProductVisualType.CHILI -> VisualSpec(
        Icons.Rounded.LocalFireDepartment, Color(0xFF15803D), Color(0xFFDCFCE7), Color(0xFFBBF7D0), Color(0xFFEF4444),
        photoRes = R.drawable.img_prod_tomato_veggies_1796689484858
    )
    ProductVisualType.SPINACH -> VisualSpec(
        Icons.Rounded.Spa, Color(0xFF15803D), Color(0xFFDCFCE7), Color(0xFFA7F3D0), Color(0xFF059669),
        photoRes = R.drawable.img_prod_fresh_produce_1796689486566
    )
    ProductVisualType.BANANA -> VisualSpec(
        Icons.Rounded.Eco, Color(0xFFCA8A04), Color(0xFFFEF9C3), Color(0xFFFEF08A), Color(0xFFEAB308),
        photoRes = R.drawable.img_prod_fresh_produce_1796689486566
    )
    ProductVisualType.MILK -> VisualSpec(
        Icons.Rounded.WaterDrop, Color(0xFF0284C7), Color(0xFFE0F2FE), Color(0xFFBAE6FD), Color(0xFF38BDF8),
        photoRes = R.drawable.img_prod_eggs_dairy_1796689484832
    )
    ProductVisualType.EGGS -> VisualSpec(
        Icons.Rounded.Egg, Color(0xFFB45309), Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFF59E0B),
        photoRes = R.drawable.img_prod_eggs_dairy_1796689484832
    )
    ProductVisualType.BREAD -> VisualSpec(
        Icons.Rounded.BakeryDining, Color(0xFFB45309), Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFD97706),
        photoRes = R.drawable.img_prod_eggs_dairy_1796689484832
    )
    ProductVisualType.GREEK_YOGURT -> VisualSpec(
        Icons.Rounded.Icecream, Color(0xFF0369A1), Color(0xFFE0F2FE), Color(0xFFCFFAFE), Color(0xFF06B6D4),
        photoRes = R.drawable.img_prod_eggs_dairy_1796689484832
    )
    ProductVisualType.BUTTER -> VisualSpec(
        Icons.Rounded.Kitchen, Color(0xFFD97706), Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFF59E0B),
        photoRes = R.drawable.img_prod_eggs_dairy_1796689484832
    )
    ProductVisualType.KETTLE_CHIPS -> VisualSpec(
        Icons.Rounded.Fastfood, Color(0xFFC2410C), Color(0xFFFFEDD5), Color(0xFFFED7AA), Color(0xFFF97316),
        photoRes = R.drawable.img_prod_chips_drinks_1796689486154
    )
    ProductVisualType.SPARKLING_SODA -> VisualSpec(
        Icons.Rounded.LocalDrink, Color(0xFF0D9488), Color(0xFFCCFBF1), Color(0xFF99F6E4), Color(0xFF14B8A6),
        photoRes = R.drawable.img_prod_chips_drinks_1796689486154
    )
    ProductVisualType.COLD_BREW -> VisualSpec(
        Icons.Rounded.Coffee, Color(0xFF57361C), Color(0xFFF3E8DF), Color(0xFFE6D0BE), Color(0xFF92400E),
        photoRes = R.drawable.img_prod_chips_drinks_1796689486154
    )
    ProductVisualType.COOKIES -> VisualSpec(
        Icons.Rounded.Cookie, Color(0xFF78350F), Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFB45309),
        photoRes = R.drawable.img_prod_chips_drinks_1796689486154
    )
    ProductVisualType.OIL -> VisualSpec(
        Icons.Rounded.OilBarrel, Color(0xFFCA8A04), Color(0xFFFEF9C3), Color(0xFFFDE047), Color(0xFFEAB308),
        photoRes = R.drawable.img_prod_oil_masala_1796689485124
    )
    ProductVisualType.MASALA -> VisualSpec(
        Icons.Rounded.LocalFireDepartment, Color(0xFFB91C1C), Color(0xFFFEE2E2), Color(0xFFFED7AA), Color(0xFFEA580C),
        photoRes = R.drawable.img_prod_oil_masala_1796689485124
    )
    ProductVisualType.RAMEN -> VisualSpec(
        Icons.Rounded.RamenDining, Color(0xFFDC2626), Color(0xFFFEE2E2), Color(0xFFFED7AA), Color(0xFFEA580C),
        photoRes = R.drawable.img_prod_oil_masala_1796689485124
    )
    ProductVisualType.PASTA -> VisualSpec(
        Icons.Rounded.Restaurant, Color(0xFFD97706), Color(0xFFFEF3C7), Color(0xFFFED7AA), Color(0xFFF59E0B),
        photoRes = R.drawable.img_prod_oil_masala_1796689485124
    )
    ProductVisualType.PROTEIN_OATS -> VisualSpec(
        Icons.Rounded.LocalCafe, Color(0xFF4338CA), Color(0xFFE0E7FF), Color(0xFFC7D2FE), Color(0xFF6366F1),
        photoRes = R.drawable.img_prod_eggs_dairy_1796689484832
    )
    ProductVisualType.DUMPLINGS -> VisualSpec(
        Icons.Rounded.LunchDining, Color(0xFFEA580C), Color(0xFFFFEDD5), Color(0xFFFECACA), Color(0xFFF97316),
        photoRes = R.drawable.img_prod_oil_masala_1796689485124
    )
    ProductVisualType.FACE_WASH -> VisualSpec(
        Icons.Rounded.FaceRetouchingNatural, Color(0xFF7E22CE), Color(0xFFF3E8FF), Color(0xFFE9D5FF), Color(0xFFA855F7)
    )
    ProductVisualType.SUNSCREEN -> VisualSpec(
        Icons.Rounded.WbSunny, Color(0xFFD97706), Color(0xFFFEF9C3), Color(0xFFFDE68A), Color(0xFFF59E0B)
    )
    ProductVisualType.BODY_LOTION -> VisualSpec(
        Icons.Rounded.Spa, Color(0xFF9333EA), Color(0xFFFAE8FF), Color(0xFFF3E8FF), Color(0xFFC084FC)
    )
    ProductVisualType.TOOTHPASTE -> VisualSpec(
        Icons.Rounded.WaterDrop, Color(0xFF0F766E), Color(0xFFCCFBF1), Color(0xFFBAE6FD), Color(0xFF14B8A6)
    )
    ProductVisualType.DETERGENT -> VisualSpec(
        Icons.Rounded.CleaningServices, Color(0xFF0369A1), Color(0xFFE0F2FE), Color(0xFFDBEAFE), Color(0xFF3B82F6)
    )
    ProductVisualType.DISH_GEL -> VisualSpec(
        Icons.Rounded.Sanitizer, Color(0xFF15803D), Color(0xFFDCFCE7), Color(0xFFCCFBF1), Color(0xFF22C55E)
    )
    ProductVisualType.PAPER_TOWEL -> VisualSpec(
        Icons.Rounded.CleaningServices, Color(0xFF0F766E), Color(0xFFF0FDFA), Color(0xFFCCFBF1), Color(0xFF2DD4BF)
    )
    ProductVisualType.SURFACE_SPRAY -> VisualSpec(
        Icons.Rounded.Sanitizer, Color(0xFF047857), Color(0xFFD1FAE5), Color(0xFFA7F3D0), Color(0xFF10B981)
    )
}

@Composable
fun ProductVisualArtwork(
    visualType: ProductVisualType,
    modifier: Modifier = Modifier,
    iconSize: Dp = 44.dp,
    cornerRadius: Dp = 14.dp
) {
    val spec = productVisualSpec(visualType)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(spec.bgStart, spec.bgEnd),
                    start = Offset(0f, 0f),
                    end = Offset(300f, 300f)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (spec.photoRes != null) {
            Image(
                painter = painterResource(id = spec.photoRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.88f),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp)
                    .size(26.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = spec.icon,
                        contentDescription = null,
                        tint = spec.primaryTint,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = size.minDimension * 0.34f,
                    center = Offset(size.width * 0.5f, size.height * 0.5f)
                )
                drawCircle(
                    color = spec.accentDot.copy(alpha = 0.16f),
                    radius = size.minDimension * 0.16f,
                    center = Offset(size.width * 0.82f, size.height * 0.2f)
                )
                drawCircle(
                    color = spec.accentDot.copy(alpha = 0.12f),
                    radius = size.minDimension * 0.11f,
                    center = Offset(size.width * 0.18f, size.height * 0.82f)
                )
            }
            Box(
                modifier = Modifier
                    .size(iconSize + 18.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = null,
                    tint = spec.primaryTint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}
