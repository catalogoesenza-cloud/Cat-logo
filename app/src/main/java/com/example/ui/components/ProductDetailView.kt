package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrencyFormatter
import com.example.data.model.Product
import com.example.data.model.ProductUniverse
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
fun ProductDetailView(
    product: Product,
    freeShippingThresholdCop: Long,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: (variantLabel: String, priceCop: Long, quantity: Int) -> Unit,
    onBuyNow: (variantLabel: String, priceCop: Long, quantity: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    val accentLight = LocalEsenzaAccent.current.accentLight
    val borderSubtle = LocalEsenzaAccent.current.borderSubtle
    val context = LocalContext.current

    var selectedSizeIdx by remember(product.id) { mutableIntStateOf(0) }
    var quantity by remember(product.id) { mutableIntStateOf(1) }

    val selectedOption = product.sizes.getOrNull(selectedSizeIdx)
    val unitPrice = selectedOption?.priceCop ?: product.basePriceCop
    val variantLabel = selectedOption?.label ?: when (product.universe) {
        ProductUniverse.SUPPLEMENT -> product.categoryLabel.substringBefore(" ·")
        ProductUniverse.TRAINING -> "Programa"
        ProductUniverse.FRAGRANCE -> "Estándar"
    }

    val shareProduct: () -> Unit = {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Descubre ${product.name} ($variantLabel) en ESENZA desde ${CurrencyFormatter.formatCop(unitPrice)}. ${product.description}",
            )
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, "Compartir ${product.name}"))
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("product_detail_view"),
        color = ObsidianBg,
        contentColor = OffWhite,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            val isWide = maxWidth >= 720.dp

            if (isWide) {
                // Two-pane luxury showcase on tablets & wide screens
                Column(
                    modifier = Modifier
                        .widthIn(max = 1160.dp)
                        .fillMaxSize()
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    DetailTopBar(
                        product = product,
                        accent = accent,
                        borderSubtle = borderSubtle,
                        onDismiss = onDismiss,
                        onShare = shareProduct,
                        onToggleFavorite = onToggleFavorite,
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.92f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            LargeHeroArtworkCard(
                                product = product,
                                overrideImageUri = selectedOption?.imageUri.orEmpty(),
                                accent = accent,
                                borderSubtle = borderSubtle,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.95f),
                            )
                            DetailGuaranteeRow(accent = accent, borderSubtle = borderSubtle)
                        }

                        Column(
                            modifier = Modifier
                                .weight(1.08f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            DetailInformationSection(
                                product = product,
                                unitPrice = unitPrice,
                                variantLabel = variantLabel,
                                selectedSizeIdx = selectedSizeIdx,
                                quantity = quantity,
                                freeShippingThresholdCop = freeShippingThresholdCop,
                                accent = accent,
                                accentLight = accentLight,
                                borderSubtle = borderSubtle,
                                onSelectSize = { selectedSizeIdx = it },
                                onDecreaseQty = { if (quantity > 1) quantity-- },
                                onIncreaseQty = { quantity++ },
                                onAddToCart = {
                                    onAddToCart(variantLabel, unitPrice, quantity)
                                    onDismiss()
                                },
                                onBuyNow = { onBuyNow(variantLabel, unitPrice, quantity) },
                            )
                        }
                    }
                }
            } else {
                // Single-column full-scroll mobile layout with larger hero image
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        LargeHeroArtworkCard(
                            product = product,
                            overrideImageUri = selectedOption?.imageUri.orEmpty(),
                            accent = accent,
                            borderSubtle = borderSubtle,
                            isFullBleed = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(310.dp),
                        )

                        // Floating top action controls over hero artwork
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianBg.copy(alpha = 0.72f))
                                    .border(1.dp, borderSubtle, CircleShape)
                                    .minimumInteractiveComponentSize()
                                    .testTag("detail_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver",
                                    tint = OffWhite,
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = shareProduct,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(ObsidianBg.copy(alpha = 0.72f))
                                        .border(1.dp, borderSubtle, CircleShape)
                                        .minimumInteractiveComponentSize()
                                        .testTag("detail_share_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Compartir producto",
                                        tint = OffWhite,
                                    )
                                }
                                IconButton(
                                    onClick = onToggleFavorite,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(ObsidianBg.copy(alpha = 0.72f))
                                        .border(1.dp, borderSubtle, CircleShape)
                                        .minimumInteractiveComponentSize()
                                        .testTag("detail_fav_button"),
                                ) {
                                    Icon(
                                        imageVector = if (product.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = if (product.isFavorite) "Quitar de favoritos" else "Guardar en favoritos",
                                        tint = if (product.isFavorite) accent else OffWhite,
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        DetailInformationSection(
                            product = product,
                            unitPrice = unitPrice,
                            variantLabel = variantLabel,
                            selectedSizeIdx = selectedSizeIdx,
                            quantity = quantity,
                            freeShippingThresholdCop = freeShippingThresholdCop,
                            accent = accent,
                            accentLight = accentLight,
                            borderSubtle = borderSubtle,
                            onSelectSize = { selectedSizeIdx = it },
                            onDecreaseQty = { if (quantity > 1) quantity-- },
                            onIncreaseQty = { quantity++ },
                            onAddToCart = {
                                onAddToCart(variantLabel, unitPrice, quantity)
                                onDismiss()
                            },
                            onBuyNow = { onBuyNow(variantLabel, unitPrice, quantity) },
                        )
                        DetailGuaranteeRow(accent = accent, borderSubtle = borderSubtle)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailTopBar(
    product: Product,
    accent: Color,
    borderSubtle: Color,
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CardSurface)
                    .border(1.dp, borderSubtle, CircleShape)
                    .minimumInteractiveComponentSize()
                    .testTag("detail_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = OffWhite,
                )
            }
            WidaxGroupLogoBadge(width = 50.dp, height = 32.dp, cornerRadius = 8.dp)
            Column {
                Text(
                    text = "${product.companyName.uppercase()} · ${product.universe.labelEs.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = accent,
                )
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = OffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(
                onClick = onShare,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CardSurface)
                    .border(1.dp, borderSubtle, CircleShape)
                    .minimumInteractiveComponentSize()
                    .testTag("detail_share_button"),
            ) {
                Icon(Icons.Default.Share, contentDescription = "Compartir producto", tint = OffWhite)
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CardSurface)
                    .border(1.dp, borderSubtle, CircleShape)
                    .minimumInteractiveComponentSize()
                    .testTag("detail_fav_button"),
            ) {
                Icon(
                    imageVector = if (product.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (product.isFavorite) "Quitar de favoritos" else "Guardar en favoritos",
                    tint = if (product.isFavorite) accent else OffWhite,
                )
            }
        }
    }
}

@Composable
private fun LargeHeroArtworkCard(
    product: Product,
    overrideImageUri: String = "",
    accent: Color,
    borderSubtle: Color,
    modifier: Modifier = Modifier,
    isFullBleed: Boolean = false,
) {
    val shape = if (isFullBleed) {
        RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
    } else {
        RoundedCornerShape(20.dp)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, borderSubtle, shape)
            .testTag("detail_hero_image"),
    ) {
        ProductArtwork(
            product = product,
            overrideImageUri = overrideImageUri,
            modifier = Modifier.matchParentSize(),
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.28f),
                            Color.Transparent,
                            ObsidianBg.copy(alpha = 0.84f),
                        ),
                    ),
                ),
        )

        WidaxGroupLogoBadge(
            width = 48.dp,
            height = 30.dp,
            cornerRadius = 7.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 54.dp),
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (product.badgeTag.isNotBlank() || !product.isAvailable) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (product.isAvailable) accent else MutedGray)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = if (product.isAvailable) product.badgeTag.uppercase() else "AGOTADO",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            color = ObsidianBg,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                if (product.isDiscounted && product.isAvailable) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianBg.copy(alpha = 0.78f))
                            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "OFERTA ESPECIAL",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                            color = accent,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(ObsidianBg.copy(alpha = 0.8f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = "${product.rating}",
                    style = MaterialTheme.typography.labelMedium,
                    color = OffWhite,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "(${product.reviewCount})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                )
            }
        }
    }
}

@Composable
private fun DetailInformationSection(
    product: Product,
    unitPrice: Long,
    variantLabel: String,
    selectedSizeIdx: Int,
    quantity: Int,
    freeShippingThresholdCop: Long,
    accent: Color,
    accentLight: Color,
    borderSubtle: Color,
    onSelectSize: (Int) -> Unit,
    onDecreaseQty: () -> Unit,
    onIncreaseQty: () -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${product.companyName.uppercase()} · ${product.categoryLabel}",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp),
                color = accent,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (product.isAvailable) "Disponible" else "Agotado",
                style = MaterialTheme.typography.labelSmall,
                color = if (product.isAvailable) SuccessEmerald else MutedGray,
                fontWeight = FontWeight.Bold,
            )
        }

        Text(
            text = product.name,
            style = MaterialTheme.typography.displayMedium.copy(fontSize = 30.sp, lineHeight = 36.sp),
            color = OffWhite,
        )

        if (product.inspiredBy.isNotBlank()) {
            Text(
                text = product.inspiredBy,
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = MutedGray,
            )
        }

        Text(
            text = CurrencyFormatter.formatCop(unitPrice),
            fontFamily = PlayfairDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = accent,
            modifier = Modifier.padding(top = 4.dp),
        )
    }

    if (product.exactMeasures.isNotBlank()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ElevatedSurface)
                .border(1.dp, accent.copy(alpha = 0.34f), RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = "MEDIDAS EXACTAS Y ESPECIFICACIONES",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                color = accent,
            )
            Text(
                text = product.exactMeasures,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = OffWhite,
                modifier = Modifier.testTag("detail_exact_measures"),
            )
        }
    }

    // Full Product Description Card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurface)
            .border(1.dp, borderSubtle, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "DESCRIPCIÓN COMPLETA",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
            color = accent,
        )
        Text(
            text = product.description,
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
            color = SoftWhite,
            modifier = Modifier.testTag("detail_description"),
        )
    }

    if (product.highlights.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            product.highlights.forEach { hl ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(accent.copy(alpha = 0.12f))
                        .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(99.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(text = hl, style = MaterialTheme.typography.bodySmall, color = OffWhite)
                }
            }
        }
    }

    if (product.universe == ProductUniverse.FRAGRANCE && product.olfactoryTop.isNotBlank()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CardSurface)
                .border(1.dp, accent.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "PIRÁMIDE OLFATIVA",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                color = accent,
            )
            DetailOlfactoryRow(label = "Salida", notes = product.olfactoryTop)
            DetailOlfactoryRow(label = "Corazón", notes = product.olfactoryHeart)
            DetailOlfactoryRow(label = "Fondo", notes = product.olfactoryBase)
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Duración: ${product.longevityText}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftWhite,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Estela",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGray,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    repeat(5) { idx ->
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (idx < product.intensityLevel) accent else ElevatedSurface),
                        )
                    }
                }
            }
        }
    }

    if (product.sizes.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "PRESENTACIÓN",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                color = accent,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                product.sizes.forEachIndexed { idx, opt ->
                    val selected = idx == selectedSizeIdx
                    Surface(
                        onClick = { onSelectSize(idx) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) accent.copy(alpha = 0.2f) else ElevatedSurface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) accent else Color.White.copy(alpha = 0.1f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("detail_size_${opt.value}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = opt.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) accent else OffWhite,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = CurrencyFormatter.formatCop(opt.priceCop),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = SoftWhite,
                            )
                        }
                    }
                }
            }
        }
    }

    // Quantity & Total Bar
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurface)
            .border(1.dp, borderSubtle, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = onDecreaseQty,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ElevatedSurface)
                    .testTag("detail_qty_minus"),
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Disminuir cantidad", tint = OffWhite)
            }
            Text(
                text = quantity.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = OffWhite,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
            IconButton(
                onClick = onIncreaseQty,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ElevatedSurface)
                    .testTag("detail_qty_plus"),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Aumentar cantidad", tint = accent)
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text("Total ($variantLabel)", style = MaterialTheme.typography.bodySmall, color = MutedGray)
            Text(
                text = CurrencyFormatter.formatCop(unitPrice * quantity),
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = accent,
            )
        }
    }

    val lineTotal = unitPrice * quantity
    val qualifiesFreeShipping = lineTotal >= freeShippingThresholdCop && freeShippingThresholdCop > 0L

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Default.LocalShipping,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = if (qualifiesFreeShipping) {
                    "Envío gratis incluido en este producto"
                } else {
                    "Envío gratis desde ${CurrencyFormatter.formatCop(freeShippingThresholdCop)}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (qualifiesFreeShipping) SuccessEmerald else SoftWhite,
            )
        }
    }

    // Primary Add to Cart Button + Buy Now Secondary Button
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val addShape = RoundedCornerShape(99.dp)
        Button(
            onClick = onAddToCart,
            enabled = product.isAvailable,
            shape = addShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = ObsidianBg,
                disabledContainerColor = ElevatedSurface,
                disabledContentColor = MutedGray,
            ),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(addShape)
                .background(
                    if (product.isAvailable) {
                        Brush.linearGradient(listOf(accent, accentLight))
                    } else {
                        Brush.linearGradient(listOf(ElevatedSurface, ElevatedSurface))
                    }
                )
                .testTag("detail_add_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.AddShoppingCart,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (product.isAvailable) {
                        "AGREGAR AL CARRITO · ${CurrencyFormatter.formatCop(lineTotal)}"
                    } else {
                        "PRODUCTO AGOTADO"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Surface(
            onClick = onBuyNow,
            enabled = product.isAvailable,
            shape = RoundedCornerShape(99.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, if (product.isAvailable) accent.copy(alpha = 0.65f) else borderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("detail_buy_now_button"),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = "PEDIR AHORA",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                    color = if (product.isAvailable) accent else MutedGray,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        val detailContext = LocalContext.current
        Surface(
            onClick = {
                val msg = Uri.encode("Hola ${product.companyName}, me interesa ${product.name} ($variantLabel) de ${CurrencyFormatter.formatCop(unitPrice)}.")
                runCatching {
                    detailContext.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/573216555106?text=$msg"))
                    )
                }
            },
            shape = RoundedCornerShape(99.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, borderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("detail_whatsapp_button"),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = "CONSULTAR POR WHATSAPP",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                    color = SoftWhite,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun DetailGuaranteeRow(
    accent: Color,
    borderSubtle: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, borderSubtle),
            modifier = Modifier.weight(1f),
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Default.Verified, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Text("Originalidad garantizada", style = MaterialTheme.typography.bodySmall, color = SoftWhite)
            }
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, borderSubtle),
            modifier = Modifier.weight(1f),
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Text("Pago seguro / contra entrega", style = MaterialTheme.typography.bodySmall, color = SoftWhite)
            }
        }
    }
}

@Composable
private fun DetailOlfactoryRow(label: String, notes: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelMedium,
            color = SoftWhite,
            modifier = Modifier.width(68.dp),
        )
        Text(
            text = notes,
            style = MaterialTheme.typography.bodySmall,
            color = MutedGray,
            modifier = Modifier.weight(1f),
        )
    }
}
