package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.LocalEsenzaAccent
import com.example.ui.theme.MutedGray
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SuccessEmerald

@Composable
fun CompareProductsModal(
    left: Product,
    right: Product,
    onDismiss: () -> Unit,
    onSwap: () -> Unit,
    onClearAll: () -> Unit,
    onRemoveProduct: (String) -> Unit,
    onOpenDetail: (Product) -> Unit,
    onAddToCart: (Product, String, Long) -> Unit,
) {
    val accent = LocalEsenzaAccent.current.accent
    val borderSubtle = LocalEsenzaAccent.current.borderSubtle

    val leftMin = left.minPriceCop
    val rightMin = right.minPriceCop
    val leftBestPrice = leftMin <= rightMin && leftMin != rightMin
    val rightBestPrice = rightMin < leftMin

    val leftBestRating = left.rating > right.rating || (left.rating == right.rating && left.reviewCount > right.reviewCount)
    val rightBestRating = right.rating > left.rating || (right.rating == left.rating && right.reviewCount > left.reviewCount)

    val showOlfactory = listOf(left, right).any {
        it.olfactoryTop.isNotBlank() || it.olfactoryHeart.isNotBlank() || it.olfactoryBase.isNotBlank()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ObsidianBg,
            contentColor = OffWhite,
            border = BorderStroke(1.dp, borderSubtle),
            shadowElevation = 16.dp,
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .testTag("compare_modal"),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val horizontalPad = if (maxWidth >= 600.dp) 24.dp else 14.dp

                Column(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPad, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            WidaxGroupLogoBadge(width = 56.dp, height = 36.dp, cornerRadius = 9.dp)
                            Column {
                                Text(
                                    text = "COMPARATIVA TÉCNICA",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                                    color = accent,
                                )
                                Text(
                                    text = "Especificaciones lado a lado",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = OffWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = onSwap,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ElevatedSurface)
                                    .border(1.dp, borderSubtle, CircleShape)
                                    .minimumInteractiveComponentSize()
                                    .testTag("compare_swap_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = "Intercambiar orden",
                                    tint = accent,
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ElevatedSurface)
                                    .border(1.dp, borderSubtle, CircleShape)
                                    .minimumInteractiveComponentSize()
                                    .testTag("compare_close_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cerrar comparativa",
                                    tint = OffWhite,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = borderSubtle.copy(alpha = 0.45f))

                    // Scrollable Side-by-Side Body
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = horizontalPad, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // Two Product Visual Header Cards Side-by-Side
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CompareProductHeaderColumn(
                                product = left,
                                isBestPrice = leftBestPrice,
                                accent = accent,
                                borderSubtle = borderSubtle,
                                colTag = "compare_col_0",
                                onRemove = { onRemoveProduct(left.id) },
                                onOpenDetail = { onOpenDetail(left) },
                                modifier = Modifier.weight(1f),
                            )
                            CompareProductHeaderColumn(
                                product = right,
                                isBestPrice = rightBestPrice,
                                accent = accent,
                                borderSubtle = borderSubtle,
                                colTag = "compare_col_1",
                                onRemove = { onRemoveProduct(right.id) },
                                onOpenDetail = { onOpenDetail(right) },
                                modifier = Modifier.weight(1f),
                            )
                        }

                        // Side-by-Side Price & Presentations
                        CompareSpecCard(
                            title = "PRECIO Y PRESENTACIONES",
                            accent = accent,
                            borderSubtle = borderSubtle,
                            leftContent = {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = (if (left.sizes.isNotEmpty()) "Desde " else "") + CurrencyFormatter.formatCop(leftMin),
                                            fontFamily = PlayfairDisplayFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = accent,
                                        )
                                        if (leftBestPrice) {
                                            BestTag(label = "Menor precio", color = SuccessEmerald)
                                        }
                                    }
                                    if (left.sizes.isNotEmpty()) {
                                        left.sizes.forEach { opt ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(opt.label, style = MaterialTheme.typography.bodySmall, color = SoftWhite)
                                                Text(CurrencyFormatter.formatCop(opt.priceCop), style = MaterialTheme.typography.labelSmall, color = accent)
                                            }
                                        }
                                    } else {
                                        Text("Presentación única", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                                    }
                                }
                            },
                            rightContent = {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = (if (right.sizes.isNotEmpty()) "Desde " else "") + CurrencyFormatter.formatCop(rightMin),
                                            fontFamily = PlayfairDisplayFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = accent,
                                        )
                                        if (rightBestPrice) {
                                            BestTag(label = "Menor precio", color = SuccessEmerald)
                                        }
                                    }
                                    if (right.sizes.isNotEmpty()) {
                                        right.sizes.forEach { opt ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(opt.label, style = MaterialTheme.typography.bodySmall, color = SoftWhite)
                                                Text(CurrencyFormatter.formatCop(opt.priceCop), style = MaterialTheme.typography.labelSmall, color = accent)
                                            }
                                        }
                                    } else {
                                        Text("Presentación única", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                                    }
                                }
                            },
                        )

                        // Technical Specs Matrix
                        CompareSpecCard(
                            title = "FICHA TÉCNICA Y RENDIMIENTO",
                            accent = accent,
                            borderSubtle = borderSubtle,
                            leftContent = {
                                TechnicalSpecsColumn(
                                    product = left,
                                    isTopRated = leftBestRating,
                                    accent = accent,
                                )
                            },
                            rightContent = {
                                TechnicalSpecsColumn(
                                    product = right,
                                    isTopRated = rightBestRating,
                                    accent = accent,
                                )
                            },
                        )

                        if (showOlfactory) {
                            CompareSpecCard(
                                title = "PIRÁMIDE OLFATIVA Y ESTELA",
                                accent = accent,
                                borderSubtle = borderSubtle,
                                leftContent = { OlfactoryColumn(product = left, accent = accent) },
                                rightContent = { OlfactoryColumn(product = right, accent = accent) },
                            )
                        }

                        // Key Benefits / Highlights
                        CompareSpecCard(
                            title = "BENEFICIOS Y DESCRIPCIÓN",
                            accent = accent,
                            borderSubtle = borderSubtle,
                            leftContent = { BenefitsColumn(product = left, accent = accent) },
                            rightContent = { BenefitsColumn(product = right, accent = accent) },
                        )

                        // Direct Action Buttons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CompareColumnActions(
                                product = left,
                                accent = accent,
                                onOpenDetail = { onOpenDetail(left) },
                                onAddToCart = { variant, price -> onAddToCart(left, variant, price) },
                                modifier = Modifier.weight(1f),
                            )
                            CompareColumnActions(
                                product = right,
                                accent = accent,
                                onOpenDetail = { onOpenDetail(right) },
                                onAddToCart = { variant, price -> onAddToCart(right, variant, price) },
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            OutlinedButton(
                                onClick = onClearAll,
                                border = BorderStroke(1.dp, borderSubtle),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Limpiar comparativa", color = SoftWhite)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareProductHeaderColumn(
    product: Product,
    isBestPrice: Boolean,
    accent: Color,
    borderSubtle: Color,
    colTag: String,
    onRemove: () -> Unit,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onOpenDetail,
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, if (isBestPrice) accent.copy(alpha = 0.75f) else borderSubtle),
        modifier = modifier.testTag(colTag),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.22f),
            ) {
                ProductArtwork(
                    product = product,
                    overrideImageUri = product.imageUri.ifBlank {
                        product.sizes.firstOrNull { it.imageUri.isNotBlank() }?.imageUri.orEmpty()
                    },
                    modifier = Modifier.matchParentSize(),
                )
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.78f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Quitar ${product.name}",
                        tint = SoftWhite,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = product.universe.labelEs.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.2.sp),
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = OffWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (product.inspiredBy.isNotBlank()) {
                    Text(
                        text = product.inspiredBy,
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = MutedGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CompareSpecCard(
    title: String,
    accent: Color,
    borderSubtle: Color,
    leftContent: @Composable () -> Unit,
    rightContent: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, borderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                color = accent,
            )
            HorizontalDivider(color = borderSubtle.copy(alpha = 0.35f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) { leftContent() }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .heightIn(min = 60.dp)
                        .background(borderSubtle.copy(alpha = 0.35f)),
                )
                Box(modifier = Modifier.weight(1f)) { rightContent() }
            }
        }
    }
}

@Composable
private fun TechnicalSpecsColumn(
    product: Product,
    isTopRated: Boolean,
    accent: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        SpecLine(
            label = "Línea",
            value = product.universe.labelEs,
            valueColor = accent,
        )
        SpecLine(
            label = "Estado",
            value = if (product.isAvailable) "En stock" else "Agotado",
            valueColor = if (product.isAvailable) SuccessEmerald else DangerCoral,
        )
        SpecLine(
            label = "Categoría",
            value = product.categoryLabel,
            valueColor = SoftWhite,
        )
        if (product.exactMeasures.isNotBlank()) {
            SpecLine(
                label = "Medidas exactas",
                value = product.exactMeasures,
                valueColor = accent,
            )
        }
        SpecLine(
            label = "Calificación",
            value = "★ ${product.rating} (${product.reviewCount})",
            valueColor = if (isTopRated) SuccessEmerald else accent,
        )
        SpecLine(
            label = "Opciones",
            value = if (product.sizes.isNotEmpty()) "${product.sizes.size} presentaciones" else "Estándar",
            valueColor = SoftWhite,
        )
        SpecLine(
            label = "Intensidad / Nivel",
            value = "${product.intensityLevel}/5",
            valueColor = accent,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(5) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (idx < product.intensityLevel) accent else ElevatedSurface),
                )
            }
        }
        if (product.longevityText.isNotBlank()) {
            SpecLine(
                label = "Duración / Rendimiento",
                value = product.longevityText,
                valueColor = SoftWhite,
            )
        }
        if (product.universe == ProductUniverse.FRAGRANCE) {
            SpecLine(
                label = "Género",
                value = product.gender.labelEs,
                valueColor = SoftWhite,
            )
        }
    }
}

@Composable
private fun OlfactoryColumn(product: Product, accent: Color) {
    if (product.olfactoryTop.isBlank() && product.olfactoryHeart.isBlank() && product.olfactoryBase.isBlank()) {
        Text(
            text = "Fórmula nutricional / programa sin perfil olfativo.",
            style = MaterialTheme.typography.bodySmall,
            color = MutedGray,
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (product.olfactoryTop.isNotBlank()) SpecLine("Salida", product.olfactoryTop, SoftWhite, accent)
        if (product.olfactoryHeart.isNotBlank()) SpecLine("Corazón", product.olfactoryHeart, SoftWhite, accent)
        if (product.olfactoryBase.isNotBlank()) SpecLine("Fondo", product.olfactoryBase, SoftWhite, accent)
    }
}

@Composable
private fun BenefitsColumn(product: Product, accent: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (product.highlights.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                product.highlights.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ElevatedSurface)
                            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                    ) {
                        Text("✓ $tag", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = SoftWhite)
                    }
                }
            }
        }
        Text(
            text = product.description,
            style = MaterialTheme.typography.bodySmall,
            color = SoftWhite,
        )
    }
}

@Composable
private fun SpecLine(
    label: String,
    value: String,
    valueColor: Color,
    labelColor: Color = MutedGray,
) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
            color = labelColor,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = valueColor,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun BestTag(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = color,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun CompareColumnActions(
    product: Product,
    accent: Color,
    onOpenDetail: () -> Unit,
    onAddToCart: (String, Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstOpt = product.sizes.firstOrNull()
    val variantLabel = firstOpt?.label ?: when (product.universe) {
        ProductUniverse.SUPPLEMENT -> product.categoryLabel.substringBefore(" ·")
        ProductUniverse.TRAINING -> "Programa"
        ProductUniverse.FRAGRANCE -> "Estándar"
    }
    val priceCop = firstOpt?.priceCop ?: product.basePriceCop

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GoldGradientButton(
            text = if (product.isAvailable) "Añadir ($variantLabel)" else "Agotado",
            enabled = product.isAvailable,
            compact = true,
            onClick = { onAddToCart(variantLabel, priceCop) },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedButton(
            onClick = onOpenDetail,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text("Ver ficha", color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun FloatingCompareDock(
    selectedProducts: List<Product>,
    onOpenCompare: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    val ready = selectedProducts.size >= 2

    Surface(
        onClick = { if (ready) onOpenCompare() },
        shape = RoundedCornerShape(99.dp),
        color = ElevatedSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.72f)),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("floating_compare_dock"),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f))
                        .border(1.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (ready) "Comparar (${selectedProducts.size}/2)" else "Comparando (${selectedProducts.size}/2) · Elige otro",
                        style = MaterialTheme.typography.labelMedium,
                        color = OffWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = selectedProducts.joinToString(" vs ") { it.name },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (ready) {
                    Surface(
                        onClick = onOpenCompare,
                        shape = RoundedCornerShape(99.dp),
                        color = accent,
                        modifier = Modifier.testTag("compare_dock_open_button"),
                    ) {
                        Text(
                            text = "Ver",
                            style = MaterialTheme.typography.labelMedium,
                            color = ObsidianBg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                IconButton(
                    onClick = onClear,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("compare_dock_clear_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Limpiar comparativa",
                        tint = MutedGray,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
