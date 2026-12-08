package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LocalShop
import com.example.model.LocationState
import com.example.model.OrderRecord
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.SortOption
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.ProductQuickCard
import com.example.ui.components.StickyCartBar
import com.example.ui.components.TintedLiquidGlassSurface
import com.example.ui.components.categoryIcon
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.ZapAmberContainer
import com.example.ui.theme.ZapAmberFlash
import com.example.ui.theme.ZapEmeraldDark
import com.example.ui.theme.ZapGoldStar
import com.example.ui.theme.ZapVoltDark
import com.example.ui.theme.ZapVoltLime
import com.example.viewmodel.ZapCartUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeDiscoveryScreen(
    state: ZapCartUiState,
    onOpenLocationSheet: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenWhatsApp: () -> Unit,
    onOpenTracking: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onClearSearch: () -> Unit,
    onClearRecentSearches: () -> Unit,
    onSelectShop: (String?) -> Unit,
    onSelectCategory: (ProductCategory) -> Unit,
    onSelectSortOption: (SortOption) -> Unit,
    onToggleFlashDeals: () -> Unit,
    onToggleSavedFavorites: () -> Unit,
    onToggleUnder100Tk: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onResetFilters: () -> Unit,
    onProductClick: (Product) -> Unit,
    onAddProduct: (String) -> Unit,
    onRemoveProduct: (String) -> Unit,
    onSelectWeight: (String, String) -> Unit,
    onRefreshCatalog: () -> Unit,
    onViewCart: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var isSearchFocused by remember { mutableStateOf(false) }
    var isSortMenuExpanded by remember { mutableStateOf(false) }

    val flashDealProducts = remember(state.products) {
        state.products.filter { it.isFlashDeal }
    }
    val filteredProducts = state.filteredProducts
    val productRows = remember(filteredProducts) { filteredProducts.chunked(2) }
    val showHomeHighlights = state.selectedShopId == null &&
        state.selectedCategory == ProductCategory.ALL &&
        state.searchQuery.isBlank() &&
        !state.onlyFlashDeals &&
        !state.onlySavedFavorites &&
        !state.onlyUnder100Tk &&
        state.sortOption == SortOption.RELEVANCE

    LiquidGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Location & Serviceability Header
            LocationHeader(
                customerName = state.selectedAddress?.recipientName ?: "Thui May Marma",
                locationState = state.locationState,
                hasActiveOrder = state.activeOrder != null,
                onOpenLocationSheet = onOpenLocationSheet,
                onOpenOrders = onOpenOrders,
                onOpenWhatsApp = onOpenWhatsApp,
                onRefreshCatalog = onRefreshCatalog
            )

            if (state.isRefreshingCatalog || state.isCheckingLocation) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = ZapVoltLime,
                    trackColor = ZapEmeraldDark
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    bottom = if (state.pricing.itemCount > 0) 108.dp else 28.dp
                )
            ) {
                // Out of Delivery Zone warning banner
                if (state.locationState is LocationState.OutOfZone) {
                    item(key = "out_of_zone_banner") {
                        OutOfZoneBanner(
                            pinCode = state.locationState.pinCode,
                            message = state.locationState.message,
                            onChangeLocation = onOpenLocationSheet
                        )
                    }
                }

                // Active Order Live Tracking Pill
                if (state.activeOrder != null) {
                    item(key = "active_order_pill") {
                        ActiveOrderBanner(
                            order = state.activeOrder!!,
                            onClick = { onOpenTracking(state.activeOrder!!.orderId) }
                        )
                    }
                }

                // 2. Search Bar + Instant Suggestions & Recent Searches
                item(key = "search_bar") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        LiquidGlassCard(
                            shape = RoundedCornerShape(28.dp),
                            elevation = 5.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = state.searchQuery,
                                onValueChange = onSearchQueryChange,
                                placeholder = {
                                    Text(
                                        text = "Search \"tomato\", \"garlic\", \"oil\", \"masala\"...",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Search products",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                trailingIcon = {
                                    if (state.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = {
                                            onClearSearch()
                                            focusManager.clearFocus()
                                        }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Clear,
                                                contentDescription = "Clear search"
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        onSubmitSearch(state.searchQuery)
                                        focusManager.clearFocus()
                                        isSearchFocused = false
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { isSearchFocused = it.isFocused }
                                    .testTag("search_input")
                            )
                        }

                        AnimatedVisibility(
                            visible = isSearchFocused || state.searchQuery.isNotEmpty()
                        ) {
                            LiquidGlassCard(
                                shape = RoundedCornerShape(20.dp),
                                elevation = 8.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    if (state.recentSearches.isNotEmpty() && state.searchQuery.isBlank()) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "RECENT SEARCHES",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            TextButton(
                                                onClick = onClearRecentSearches,
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                            ) {
                                                Text("Clear", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            state.recentSearches.forEach { term ->
                                                AssistChip(
                                                    onClick = {
                                                        onSubmitSearch(term)
                                                        focusManager.clearFocus()
                                                        isSearchFocused = false
                                                    },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Rounded.History,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                    },
                                                    label = { Text(term, style = MaterialTheme.typography.bodySmall) }
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }

                                    Text(
                                        text = if (state.searchQuery.isBlank()) "TRENDING NOW" else "INSTANT SUGGESTIONS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        state.searchSuggestions.forEach { suggestion ->
                                            AssistChip(
                                                onClick = {
                                                    onSubmitSearch(suggestion)
                                                    focusManager.clearFocus()
                                                    isSearchFocused = false
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = suggestion,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Horizontal Category Pills/Tiles
                item(key = "categories") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        items(ProductCategory.entries, key = { it.id }) { category ->
                            CategoryTilePill(
                                category = category,
                                isSelected = state.selectedCategory == category,
                                onClick = { onSelectCategory(category) }
                            )
                        }
                    }
                }

                // 3b. Local Shops Strip (Milon Shop, Joynal Shop, Chittmorom Hub)
                item(key = "local_shops") {
                    Column(modifier = Modifier.padding(bottom = 14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Nearby Shops in Chittmorom",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (state.selectedShopId != null) {
                                TextButton(
                                    onClick = { onSelectShop(null) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text("All Shops", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.shops, key = { it.id }) { shop ->
                                LocalShopCard(
                                    shop = shop,
                                    isSelected = state.selectedShopId == shop.id,
                                    onClick = { onSelectShop(shop.id) }
                                )
                            }
                        }
                    }
                }

                // 4. Promotional Banners (only on default home view)
                if (showHomeHighlights) {
                    item(key = "promo_banners") {
                        PromoBannersRow(
                            onShopProduce = { onSelectCategory(ProductCategory.FRESH_PRODUCE) },
                            onShopSnacks = { onSelectCategory(ProductCategory.MUNCHIES_BEVERAGES) }
                        )
                    }

                    // Flash Deals Carousel
                    item(key = "flash_deals") {
                        Column(modifier = Modifier.padding(top = 18.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = ZapVoltLime
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = ZapVoltDark,
                                            modifier = Modifier
                                                .padding(5.dp)
                                                .size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Flash Deals",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = "Up to 30% off • Dark-store exclusives",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                val mins = state.flashDealSecondsRemaining / 60
                                val secs = state.flashDealSecondsRemaining % 60
                                val countdownLabel = "Ends in %02d:%02d".format(mins, secs)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ZapAmberContainer
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = ZapAmberFlash,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = countdownLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ZapAmberFlash
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(flashDealProducts, key = { "flash_${it.id}" }) { product ->
                                    ProductQuickCard(
                                        product = product,
                                        cartQuantity = state.cartQuantities[product.id] ?: 0,
                                        isFavorite = state.favoriteProductIds.contains(product.id),
                                        onToggleFavorite = { onToggleFavorite(product.id) },
                                        onCardClick = { onProductClick(product) },
                                        onAdd = { onAddProduct(product.id) },
                                        onRemove = { onRemoveProduct(product.id) },
                                        onSelectWeight = { weight -> onSelectWeight(product.id, weight) },
                                        modifier = Modifier.width(172.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Sort & Quick Filter Bar
                item(key = "sort_and_filters") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 14.dp)
                    ) {
                        item {
                            Box {
                                FilterChip(
                                    selected = state.sortOption != SortOption.RELEVANCE,
                                    onClick = { isSortMenuExpanded = true },
                                    shape = CircleShape,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.ExpandMore,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color.White.copy(alpha = 0.72f)
                                    ),
                                    label = { Text(state.sortOption.label) },
                                    modifier = Modifier.testTag("sort_chip")
                                )
                                DropdownMenu(
                                    expanded = isSortMenuExpanded,
                                    onDismissRequest = { isSortMenuExpanded = false }
                                ) {
                                    SortOption.entries.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option.label) },
                                            onClick = {
                                                onSelectSortOption(option)
                                                isSortMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            FilterChip(
                                selected = state.onlyUnder100Tk,
                                onClick = onToggleUnder100Tk,
                                shape = CircleShape,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalOffer,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color.White.copy(alpha = 0.72f)
                                ),
                                label = { Text("Under ৳100") },
                                modifier = Modifier.testTag("filter_under_100_chip")
                            )
                        }
                        item {
                            FilterChip(
                                selected = state.onlyFlashDeals,
                                onClick = onToggleFlashDeals,
                                shape = CircleShape,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color.White.copy(alpha = 0.72f)
                                ),
                                label = { Text("Flash Deals") },
                                modifier = Modifier.testTag("filter_flash_chip")
                            )
                        }
                        item {
                            FilterChip(
                                selected = state.onlySavedFavorites,
                                onClick = onToggleSavedFavorites,
                                shape = CircleShape,
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (state.onlySavedFavorites) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = null,
                                        tint = if (state.onlySavedFavorites) MaterialTheme.colorScheme.primary else Color(0xFFE11D48),
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Saved (${state.favoriteProductIds.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color.White.copy(alpha = 0.72f)
                                ),
                                modifier = Modifier.testTag("filter_saved_chip")
                            )
                        }
                    }
                }

                // Section Header for Catalog Grid
                item(key = "catalog_header") {
                    val hasActiveFilters = state.selectedShopId != null ||
                        state.selectedCategory != ProductCategory.ALL ||
                        state.searchQuery.isNotBlank() ||
                        state.onlyFlashDeals ||
                        state.onlySavedFavorites ||
                        state.onlyUnder100Tk ||
                        state.sortOption != SortOption.RELEVANCE
                    val selectedShop = state.shops.find { it.id == state.selectedShopId }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp)
                    ) {
                        Column {
                            Text(
                                text = when {
                                    state.searchQuery.isNotBlank() -> "Results for \"${state.searchQuery}\""
                                    selectedShop != null -> selectedShop.name
                                    state.onlyUnder100Tk -> "Budget Picks (৳10 – ৳99)"
                                    state.onlySavedFavorites -> "Saved Essentials"
                                    state.onlyFlashDeals -> "Flash Deals"
                                    else -> state.selectedCategory.label
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${filteredProducts.size} items ready to dispatch",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (hasActiveFilters) {
                            TextButton(onClick = onResetFilters) {
                                Text("Reset")
                            }
                        }
                    }
                }

                // Empty Search / Filter State
                if (productRows.isEmpty()) {
                    item(key = "empty_catalog") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp, vertical = 36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No matching items in stock",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Try another keyword or reset filters to explore all fresh groceries and essentials.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onResetFilters,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Browse All Essentials")
                            }
                        }
                    }
                } else {
                    items(productRows, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            rowItems.forEach { product ->
                                ProductQuickCard(
                                    product = product,
                                    cartQuantity = state.cartQuantities[product.id] ?: 0,
                                    isFavorite = state.favoriteProductIds.contains(product.id),
                                    onToggleFavorite = { onToggleFavorite(product.id) },
                                    onCardClick = { onProductClick(product) },
                                    onAdd = { onAddProduct(product.id) },
                                    onRemove = { onRemoveProduct(product.id) },
                                    onSelectWeight = { weight -> onSelectWeight(product.id, weight) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 3. Sticky Bottom Floating Cart Bar
        StickyCartBar(
            itemCount = state.pricing.itemCount,
            grandTotal = state.pricing.grandTotal,
            amountToFreeDelivery = state.pricing.amountToFreeDelivery,
            onViewCart = onViewCart,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun LocationHeader(
    customerName: String,
    locationState: LocationState,
    hasActiveOrder: Boolean,
    onOpenLocationSheet: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenWhatsApp: () -> Unit,
    onRefreshCatalog: () -> Unit
) {
    TintedLiquidGlassSurface(
        baseColor = ZapEmeraldDark,
        shape = RoundedCornerShape(26.dp),
        elevation = 12.dp,
        alphaTop = 0.88f,
        alphaBottom = 0.76f,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenLocationSheet)
                    .padding(end = 8.dp)
                    .testTag("location_header_button")
            ) {
                when (locationState) {
                    is LocationState.Serviceable -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ZapVoltLime
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = ZapVoltDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${locationState.zone.etaMinutes} MINS",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ZapVoltDark,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Hi, $customerName",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = ZapVoltLime,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${locationState.zone.areaName}, ${locationState.zone.pinCode}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = "Change delivery PIN",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${locationState.zone.darkStoreName} • ${locationState.zone.activeRidersNearby} riders nearby",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    is LocationState.OutOfZone -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ZapAmberFlash
                            ) {
                                Text(
                                    text = "UNAVAILABLE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PIN ${locationState.pinCode}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = "Change PIN",
                                tint = Color.White
                            )
                        }
                        Text(
                            text = "Tap to select a serviceable dark store",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalIconButton(
                    onClick = onOpenWhatsApp,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color(0xFF25D366).copy(alpha = 0.92f),
                        contentColor = Color(0xFF052E16)
                    ),
                    modifier = Modifier
                        .size(44.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                        .testTag("whatsapp_support_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneInTalk,
                        contentDescription = "Customer WhatsApp Calling System",
                        modifier = Modifier.size(20.dp)
                    )
                }

                FilledTonalIconButton(
                    onClick = onRefreshCatalog,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color.White.copy(alpha = 0.22f),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .size(44.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Sync dark-store stock",
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box {
                    FilledTonalIconButton(
                        onClick = onOpenOrders,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .size(44.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                            .testTag("orders_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = "Orders & Tracking",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (hasActiveOrder) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(ZapVoltLime)
                                .border(1.5.dp, ZapEmeraldDark, CircleShape)
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun OutOfZoneBanner(
    pinCode: String,
    message: String,
    onChangeLocation: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("out_of_zone_banner")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocationOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Outside Delivery Zone ($pinCode)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(top = 6.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onChangeLocation,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Switch Serviceable PIN")
            }
        }
    }
}

@Composable
private fun ActiveOrderBanner(
    order: OrderRecord,
    onClick: () -> Unit
) {
    val mins = order.riderSecondsLeft / 60
    val secs = order.riderSecondsLeft % 60
    val timerText = if (order.riderSecondsLeft > 0) "%02d:%02d".format(mins, secs) else "${order.etaMinutes}m"

    TintedLiquidGlassSurface(
        baseColor = ZapVoltLime,
        shape = RoundedCornerShape(22.dp),
        elevation = 8.dp,
        alphaTop = 0.90f,
        alphaBottom = 0.78f,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("active_order_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Rounded.DeliveryDining,
                    contentDescription = null,
                    tint = ZapVoltDark,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "${order.status.title} • ${order.riderName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = ZapVoltDark
                    )
                    Text(
                        text = "${order.riderLocationText} • On Time",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZapVoltDark.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = ZapVoltDark
            ) {
                Text(
                    text = "LIVE $timerText",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZapVoltLime,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun LocalShopCard(
    shop: LocalShop,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val accent = Color(shop.accentHex)
    Box(
        modifier = Modifier
            .width(184.dp)
            .liquidGlassSurface(
                shape = RoundedCornerShape(20.dp),
                isSelected = isSelected,
                accentColor = accent
            )
            .clickable(onClick = onClick)
            .testTag("shop_card_${shop.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White.copy(alpha = 0.25f) else accent.copy(alpha = 0.14f))
                    .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = shop.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = shop.specialty,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (isSelected) ZapVoltLime else ZapGoldStar,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${shop.rating} • ${shop.etaMinutes}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTilePill(
    category: ProductCategory,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgTint = Color(category.bgHex)
    val accent = Color(category.accentHex)

    Box(
        modifier = Modifier
            .liquidGlassSurface(
                shape = CircleShape,
                isSelected = isSelected,
                accentColor = MaterialTheme.colorScheme.primary
            )
            .clickable(onClick = onClick)
            .testTag("category_pill_${category.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 7.dp, end = 14.dp, top = 7.dp, bottom = 7.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White.copy(alpha = 0.24f) else bgTint)
            ) {
                Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else accent,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = category.shortLabel,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PromoBannersRow(
    onShopProduce: () -> Unit,
    onShopSnacks: () -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .width(304.dp)
                    .height(146.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                    .clickable(onClick = onShopProduce)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_banner_fresh_produce),
                    contentDescription = "Farm fresh produce banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF0A3D22).copy(alpha = 0.88f),
                                    Color(0xFF0A3D22).copy(alpha = 0.45f),
                                    Color.Transparent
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
                    Surface(
                        shape = CircleShape,
                        color = ZapVoltLime.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = "FARM TO DOOR IN 10M",
                            style = MaterialTheme.typography.labelSmall,
                            color = ZapVoltDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Fresh Harvest\nProduce",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Use code FRESH15 • Shop now →",
                            style = MaterialTheme.typography.bodySmall,
                            color = ZapVoltLime,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .width(304.dp)
                    .height(146.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
                    .clickable(onClick = onShopSnacks)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_banner_flash_deals),
                    contentDescription = "Snacks and chilled beverages banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFFFF0D9).copy(alpha = 0.92f),
                                    Color(0xFFFFF0D9).copy(alpha = 0.60f),
                                    Color.Transparent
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
                    Surface(
                        shape = CircleShape,
                        color = ZapAmberFlash.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = "CHILLED & CRISPY",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Snack & Sip\nFlash Deals",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF2C1800)
                        )
                        Text(
                            text = "Up to 30% OFF • Explore →",
                            style = MaterialTheme.typography.bodySmall,
                            color = ZapAmberFlash,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
