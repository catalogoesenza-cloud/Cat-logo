package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.R
import com.example.data.model.CatalogSortOption
import com.example.data.model.CurrencyFormatter
import com.example.data.model.GenderCategory
import com.example.data.model.Product
import com.example.data.model.ProductUniverse
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.HeroSection
import com.example.ui.components.OfferCountdownBanner
import com.example.ui.components.ProductArtwork
import com.example.ui.components.ProductCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TrustStrip
import com.example.ui.components.WidaxCommunityBanner
import com.example.ui.components.WidaxGroupLogoBadge
import com.example.ui.components.WidaxMetaCompaniesHub
import com.example.ui.components.esenzaFieldColors
import com.example.ui.state.EsenzaUiState
import com.example.ui.state.EsenzaViewModel
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.LocalEsenzaAccent
import com.example.ui.theme.MutedGray
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SuccessEmerald

@Composable
fun HomeScreen(
    state: EsenzaUiState,
    viewModel: EsenzaViewModel,
    isAuthenticated: Boolean = false,
    onExploreCatalog: (ProductUniverse?) -> Unit = { viewModel.openCatalogForUniverse(it) },
    onOpenTraining: () -> Unit = { viewModel.selectTab(com.example.ui.state.AppTab.TRAINING) },
    onOpenAdmin: () -> Unit = { viewModel.openAdmin() },
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    val context = LocalContext.current
    val fragAll = state.products.filter { it.universe == ProductUniverse.FRAGRANCE }
    val supAll = state.products.filter { it.universe == ProductUniverse.SUPPLEMENT }
    val trnAll = state.products.filter { it.universe == ProductUniverse.TRAINING }
    val fragrances = fragAll.take(4)
    val supplements = supAll.take(4)
    val spotlight = state.products.filter { it.isAvailable && (it.isDiscounted || it.badgeTag.isNotBlank()) }.take(6)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 700.dp) 3 else 2

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_lazy_list"),
            contentPadding = PaddingValues(bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                HeroSection(
                    config = state.storeConfig,
                    onExploreFragrances = { onExploreCatalog(ProductUniverse.FRAGRANCE) },
                    onExploreTraining = onOpenTraining,
                )
            }

            item {
                TrustStrip(
                    onOpenCommunity = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(state.storeConfig.communityWhatsappUrl))
                            )
                        }
                    },
                )
            }

            item {
                WidaxMetaCompaniesHub(
                    products = state.products,
                    contactPhone = state.storeConfig.phone,
                    ecosystemProfiles = state.ecosystemProfiles,
                    onSelectUniverse = onExploreCatalog,
                    onOpenTraining = onOpenTraining,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            item {
                Surface(
                    onClick = { onExploreCatalog(ProductUniverse.SUPPLEMENT) },
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF060606),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_drako_promo_banner"),
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.drako_banner),
                            contentDescription = "DRAKO Suplementos — Creatina 50 y 100 servicios y Mass Evolution 2, 4 y 10 libras",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF100E0A))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SUPLEMENTA TU POTENCIAL · DRAKO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                )
                                Text(
                                    text = "Creatina 50/100 serv · Proteína 2, 4 y 10 lb",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = OffWhite,
                                )
                            }
                            Text(
                                text = "Ver →",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            item {
                OfferCountdownBanner(
                    config = state.storeConfig,
                    countdown = state.countdown,
                    onShopOffer = { onExploreCatalog(ProductUniverse.FRAGRANCE) },
                )
            }

            // Three Universes quick selector
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "ACCESO DIRECTO POR EMPRESA",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        UniversePortalTile(
                            icon = Icons.Default.Spa,
                            title = "ESENZA",
                            sub = "${fragAll.size} esencias",
                            accent = accent,
                            onClick = { onExploreCatalog(ProductUniverse.FRAGRANCE) },
                            modifier = Modifier.weight(1f),
                        )
                        UniversePortalTile(
                            icon = Icons.Default.AutoAwesome,
                            title = "DRAKO",
                            sub = "${supAll.size} fórmulas",
                            accent = accent,
                            onClick = { onExploreCatalog(ProductUniverse.SUPPLEMENT) },
                            modifier = Modifier.weight(1f),
                        )
                        UniversePortalTile(
                            icon = Icons.Default.FitnessCenter,
                            title = "WIDAX Fit",
                            sub = "${trnAll.size} planes 1:1",
                            accent = accent,
                            onClick = onOpenTraining,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Featured Spotlight Carousel
            if (spotlight.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "SELECCIÓN DESTACADA",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                            )
                            Text(
                                text = "Ver todo →",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftWhite,
                                modifier = Modifier.clickable { onExploreCatalog(null) },
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(spotlight, key = { "spot_${it.id}" }) { prod ->
                                SpotlightMiniCard(
                                    product = prod,
                                    accent = accent,
                                    onClick = { viewModel.openProductDetail(prod) },
                                )
                            }
                        }
                    }
                }
            }

            if (!isAuthenticated) {
                item {
                    Surface(
                        onClick = {
                            viewModel.openAuthPrompt("Inicia sesión con Google para agilizar tus pedidos y consultar tu historial.")
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("home_guest_banner"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "EXPLORA LIBREMENTE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                )
                                Text(
                                    text = "Inicia sesión únicamente cuando quieras confirmar tu pedido.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftWhite,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Entrar →",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Fragrances Section
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    SectionHeader(
                        titleLeading = "Perfumes &",
                        titleAccent = "colonias",
                        subtitle = "Precio “Desde” visible y selector de mililitros en cada fragancia.",
                    )
                }
            }

            val fragRows = fragrances.chunked(columns)
            items(fragRows) { rowProducts ->
                ProductGridRow(
                    products = rowProducts,
                    columns = columns,
                    compareProductIds = state.compareProductIds,
                    onOpenDetail = { viewModel.openProductDetail(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it.id) },
                    onToggleCompare = { viewModel.toggleCompareProduct(it.id) },
                    onAddToCart = { prod, variant, price -> viewModel.addToCart(prod, variant, price) },
                )
            }

            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextButton(onClick = { onExploreCatalog(ProductUniverse.FRAGRANCE) }) {
                        Text("Ver todas las fragancias →", color = accent, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Supplements Section
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(
                        titleLeading = "Suplementos",
                        titleAccent = "deportivos",
                        subtitle = "Pureza certificada para fuerza, energía y recuperación.",
                    )
                }
            }

            val supRows = supplements.chunked(columns)
            items(supRows) { rowProducts ->
                ProductGridRow(
                    products = rowProducts,
                    columns = columns,
                    compareProductIds = state.compareProductIds,
                    onOpenDetail = { viewModel.openProductDetail(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it.id) },
                    onToggleCompare = { viewModel.toggleCompareProduct(it.id) },
                    onAddToCart = { prod, variant, price -> viewModel.addToCart(prod, variant, price) },
                )
            }

            // Coaching CTA Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "COACHING PERSONALIZADO",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                        )
                        Text(
                            text = "Diseña tu stack ideal",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OffWhite,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Elige tu objetivo físico y recibe una recomendación completa de entrenamiento, suplemento y fragancia insignia.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftWhite,
                            textAlign = TextAlign.Center,
                        )
                        GoldGradientButton(
                            text = "Ir a mi plan",
                            onClick = onOpenTraining,
                        )
                    }
                }
            }

            // WIDAX Group Official WhatsApp Community
            item {
                WidaxCommunityBanner(
                    communityUrl = state.storeConfig.communityWhatsappUrl,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            // Luxury Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HorizontalDivider(color = accent.copy(alpha = 0.25f))
                    Spacer(modifier = Modifier.height(6.dp))
                    WidaxGroupLogoBadge(width = 88.dp, height = 56.dp, cornerRadius = 12.dp)
                    Text(
                        text = "WIDAX GROUP · DRAKO × ESENZA",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "INNOVACIÓN. RENDIMIENTO. ESTILO. · MÁS FUERTE. MÁS LEJOS.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = SoftWhite,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "© 2026 ${state.storeConfig.brandName} · ${state.storeConfig.phone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "${state.storeConfig.email} · ${state.storeConfig.city}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray,
                        textAlign = TextAlign.Center,
                    )
                    TextButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier.testTag("footer_admin_button"),
                    ) {
                        Text(
                            text = "ACCESO ADMIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedGray.copy(alpha = 0.7f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UniversePortalTile(
    icon: ImageVector,
    title: String,
    sub: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = OffWhite, maxLines = 1)
            Text(text = sub, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = MutedGray, maxLines = 1)
        }
    }
}

@Composable
private fun SpotlightMiniCard(
    product: Product,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = Modifier.width(176.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
            ) {
                ProductArtwork(product = product, modifier = Modifier.matchParentSize())
                if (product.badgeTag.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(accent)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = product.badgeTag.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                            color = ObsidianBg,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = OffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = CurrencyFormatter.formatCop(product.minPriceCop),
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = accent,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = accent, modifier = Modifier.size(11.dp))
                        Text("${product.rating}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MutedGray)
                    }
                }
            }
        }
    }
}

@Composable
fun CatalogScreen(
    state: EsenzaUiState,
    viewModel: EsenzaViewModel,
    onOpenAdmin: () -> Unit = { viewModel.openAdmin() },
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    val borderSubtle = LocalEsenzaAccent.current.borderSubtle
    val gridState = rememberLazyGridState()
    val hasActiveFilters = state.searchQuery.isNotBlank() ||
        state.selectedUniverse != null ||
        state.favoritesOnly ||
        state.availableOnly ||
        state.selectedGender != GenderCategory.ALL

    val (eyebrow, title) = when {
        state.favoritesOnly -> "SELECCIÓN PERSONAL" to "Tu Wishlist"
        state.selectedUniverse == ProductUniverse.FRAGRANCE -> "COLECCIÓN PRIVADA" to "Catálogo de Fragancias"
        state.selectedUniverse == ProductUniverse.SUPPLEMENT -> "ALTA NUTRICIÓN" to "Suplementos Premium"
        state.selectedUniverse == ProductUniverse.TRAINING -> "PROGRAMAS 1:1" to "Entrenamiento Élite"
        else -> "BOUTIQUE ESENZA" to "Catálogo Exclusivo"
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }
        val horizontalPadding = if (maxWidth >= 600.dp) 24.dp else 16.dp
        val gridSpacing = if (maxWidth >= 600.dp) 16.dp else 12.dp

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            state = gridState,
            modifier = Modifier
                .widthIn(max = 1200.dp)
                .fillMaxSize()
                .align(Alignment.TopCenter)
                .testTag("catalog_lazy_grid"),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = 12.dp,
                bottom = 92.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(gridSpacing),
            verticalArrangement = Arrangement.spacedBy(gridSpacing),
        ) {
            // Editorial Boutique Header
            item(
                key = "catalog_header",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "header",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WidaxGroupLogoBadge(width = 58.dp, height = 38.dp, cornerRadius = 9.dp)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = eyebrow,
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                                color = accent,
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = OffWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(CardSurface)
                                .border(1.dp, SuccessEmerald.copy(alpha = 0.3f), RoundedCornerShape(99.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.OfflinePin,
                                contentDescription = null,
                                tint = SuccessEmerald,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "${state.filteredProducts.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OffWhite,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Surface(
                            onClick = onOpenAdmin,
                            shape = RoundedCornerShape(99.dp),
                            color = accent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
                            modifier = Modifier.testTag("catalog_admin_pill"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "Ir a administración",
                                    tint = accent,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Admin",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            // Search & Responsive Filter Controls
            item(
                key = "catalog_filters",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "filters",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = { Text("Buscar fragancias, suplementos o planes...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = accent) },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda", tint = MutedGray)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = esenzaFieldColors(accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("catalog_search_input"),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterPill(
                            label = "Todo",
                            selected = state.selectedUniverse == null && !state.favoritesOnly,
                            accent = accent,
                            onClick = { viewModel.selectUniverseFilter(null, favoritesOnly = false) },
                        )
                        ProductUniverse.entries.forEach { u ->
                            val pillLabel = when (u) {
                                ProductUniverse.FRAGRANCE -> "ESENZA · Fragancias"
                                ProductUniverse.SUPPLEMENT -> "DRAKO · Suplementos"
                                ProductUniverse.TRAINING -> "WIDAX · Entreno"
                            }
                            FilterPill(
                                label = pillLabel,
                                selected = state.selectedUniverse == u && !state.favoritesOnly,
                                accent = accent,
                                onClick = { viewModel.selectUniverseFilter(u, favoritesOnly = false) },
                            )
                        }
                        FilterPill(
                            label = if (state.wishlistCount > 0) "Wishlist (${state.wishlistCount})" else "Wishlist",
                            selected = state.favoritesOnly,
                            accent = accent,
                            icon = Icons.Default.Favorite,
                            modifier = Modifier.testTag("filter_wishlist_pill"),
                            onClick = { viewModel.selectUniverseFilter(null, favoritesOnly = true) },
                        )
                        FilterPill(
                            label = "En stock",
                            selected = state.availableOnly,
                            accent = accent,
                            icon = Icons.Default.CheckCircle,
                            onClick = { viewModel.toggleAvailableOnly() },
                        )
                    }

                    AnimatedVisibility(visible = state.selectedUniverse == ProductUniverse.FRAGRANCE) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            GenderCategory.entries.forEach { g ->
                                FilterPill(
                                    label = g.labelEs,
                                    selected = state.selectedGender == g,
                                    accent = accent,
                                    onClick = { viewModel.selectGenderFilter(g) },
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CatalogSortOption.entries.forEach { sortOpt ->
                            FilterPill(
                                label = sortOpt.labelEs,
                                selected = state.sortOption == sortOpt,
                                accent = accent,
                                icon = if (sortOpt == CatalogSortOption.FEATURED) Icons.AutoMirrored.Filled.Sort else null,
                                onClick = { viewModel.selectSortOption(sortOpt) },
                            )
                        }
                        if (hasActiveFilters) {
                            FilterPill(
                                label = "Limpiar",
                                selected = false,
                                accent = accent,
                                icon = Icons.Default.Refresh,
                                onClick = {
                                    viewModel.updateSearchQuery("")
                                    viewModel.selectUniverseFilter(null, favoritesOnly = false)
                                    viewModel.selectGenderFilter(GenderCategory.ALL)
                                    if (state.availableOnly) viewModel.toggleAvailableOnly()
                                },
                            )
                        }
                    }

                    HorizontalDivider(
                        color = borderSubtle.copy(alpha = 0.4f),
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }

            if (state.filteredProducts.isEmpty()) {
                item(
                    key = "catalog_empty",
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "empty",
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, borderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (state.favoritesOnly) Icons.Default.Favorite else Icons.Default.Search,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(44.dp),
                            )
                            Text(
                                text = if (state.favoritesOnly) "Tu wishlist está vacía" else "Sin resultados",
                                style = MaterialTheme.typography.titleLarge,
                                color = OffWhite,
                            )
                            Text(
                                text = if (state.favoritesOnly) {
                                    "Toca el corazón en cualquier producto del catálogo para guardarlo en tu wishlist."
                                } else {
                                    "Prueba con otro término o restablece los filtros activos."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedGray,
                                textAlign = TextAlign.Center,
                            )
                            if (hasActiveFilters) {
                                Spacer(modifier = Modifier.height(4.dp))
                                GoldGradientButton(
                                    text = "Ver todo el catálogo",
                                    compact = true,
                                    onClick = {
                                        viewModel.updateSearchQuery("")
                                        viewModel.selectUniverseFilter(null, favoritesOnly = false)
                                        viewModel.selectGenderFilter(GenderCategory.ALL)
                                        if (state.availableOnly) viewModel.toggleAvailableOnly()
                                    },
                                )
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = state.filteredProducts,
                    key = { _, product -> product.id },
                    contentType = { _, _ -> "product_card" },
                ) { index, product ->
                    ProductCard(
                        product = product,
                        isCompared = product.id in state.compareProductIds,
                        onOpenDetail = { viewModel.openProductDetail(product) },
                        onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                        onToggleCompare = { viewModel.toggleCompareProduct(product.id) },
                        onAddToCart = { variant, price -> viewModel.addToCart(product, variant, price) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .boutiqueItemEntrance(staggerIndex = index % columns),
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(99.dp),
        color = if (selected) accent else ElevatedSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) accent else Color.White.copy(alpha = 0.12f),
        ),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) Color(0xFF080808) else accent,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color(0xFF080808) else SoftWhite,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@Composable
fun ProductGridRow(
    products: List<Product>,
    columns: Int,
    compareProductIds: List<String> = emptyList(),
    onOpenDetail: (Product) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onToggleCompare: (Product) -> Unit = {},
    onAddToCart: (Product, String, Long) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        products.forEachIndexed { idx, product ->
            ProductCard(
                product = product,
                isCompared = product.id in compareProductIds,
                onOpenDetail = { onOpenDetail(product) },
                onToggleFavorite = { onToggleFavorite(product) },
                onToggleCompare = { onToggleCompare(product) },
                onAddToCart = { variant, price -> onAddToCart(product, variant, price) },
                modifier = Modifier
                    .weight(1f)
                    .boutiqueItemEntrance(staggerIndex = idx),
            )
        }
        repeat(columns - products.size) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

private fun Modifier.boutiqueItemEntrance(staggerIndex: Int): Modifier = composed {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        val delayMs = staggerIndex.coerceIn(0, 3) * 45L
        if (delayMs > 0L) delay(delayMs)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 320,
                easing = FastOutSlowInEasing,
            ),
        )
    }
    val slideOffsetPx = with(LocalDensity.current) { 22.dp.toPx() }
    graphicsLayer {
        val t = progress.value
        alpha = t
        translationY = (1f - t) * slideOffsetPx
        scaleX = 0.97f + 0.03f * t
        scaleY = 0.97f + 0.03f * t
    }
}
