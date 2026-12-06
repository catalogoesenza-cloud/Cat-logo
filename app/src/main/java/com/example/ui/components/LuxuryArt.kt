package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.CurrencyFormatter
import com.example.data.model.DailyFinancePoint
import com.example.data.model.Product
import com.example.data.model.ProductUniverse
import com.example.data.model.SkuMonthlyTrendSeries
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.ExpenseCrimson
import com.example.ui.theme.LocalEsenzaAccent
import com.example.ui.theme.MutedGray
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SuccessEmerald
import java.io.File
import kotlin.math.max

@Composable
fun ProductArtwork(
    product: Product,
    modifier: Modifier = Modifier,
    overrideImageUri: String = "",
) {
    val accent = LocalEsenzaAccent.current.accent
    val accentLight = LocalEsenzaAccent.current.accentLight
    val tintColor = remember(product.accentTintHex) { Color(product.accentTintHex) }
    val activeUri = overrideImageUri.ifBlank { product.imageUri }

    if (activeUri.isNotBlank()) {
        val bundledResId = when (activeUri) {
            "drawable://creatina_healthy_sports" -> R.drawable.creatina_healthy_sports
            "drawable://mass_evolution" -> R.drawable.mass_evolution
            "drawable://drako_banner" -> R.drawable.drako_banner
            else -> null
        }
        val context = LocalContext.current
        val coilData: Any = remember(activeUri) {
            if (activeUri.startsWith("file://")) {
                File(Uri.parse(activeUri).path ?: activeUri.removePrefix("file://"))
            } else {
                activeUri
            }
        }
        Box(
            modifier = modifier.background(Color(0xFF0C0C0C)),
        ) {
            if (bundledResId != null) {
                Image(
                    painter = painterResource(id = bundledResId),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(coilData)
                        .crossfade(true)
                        .build(),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            // Subtle luxury vignette so badges & heart icon stay legible
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.32f),
                                Color.Transparent,
                                ObsidianBg.copy(alpha = 0.45f),
                            )
                        )
                    ),
            )
        }
        return
    }

    Box(
        modifier = modifier
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        tintColor.copy(alpha = 0.22f),
                        Color(0xFF171410),
                        Color(0xFF0C0C0C),
                    )
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.widax_group_logo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize(0.76f)
                .alpha(0.16f),
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Subtle architectural frame lines
            drawCircle(
                color = accent.copy(alpha = 0.14f),
                radius = minOf(w, h) * 0.40f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.2f),
            )

            when (product.universe) {
                ProductUniverse.FRAGRANCE -> {
                    // Perfume flacon silhouette
                    val bottleW = w * 0.34f
                    val bottleH = h * 0.44f
                    val bottleLeft = cx - bottleW / 2f
                    val bottleTop = cy - bottleH * 0.28f

                    // Cap
                    val capW = bottleW * 0.46f
                    val capH = bottleH * 0.22f
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(accentLight, accent, Color(0xFF6B5320))),
                        topLeft = Offset(cx - capW / 2f, bottleTop - capH - h * 0.04f),
                        size = Size(capW, capH),
                        cornerRadius = CornerRadius(4f, 4f),
                    )
                    // Neck collar
                    drawRect(
                        color = accent.copy(alpha = 0.85f),
                        topLeft = Offset(cx - capW * 0.35f, bottleTop - h * 0.045f),
                        size = Size(capW * 0.70f, h * 0.05f),
                    )
                    // Glass outer body
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF28241E), Color(0xFF13110E))
                        ),
                        topLeft = Offset(bottleLeft, bottleTop),
                        size = Size(bottleW, bottleH),
                        cornerRadius = CornerRadius(14f, 14f),
                    )
                    drawRoundRect(
                        color = accent.copy(alpha = 0.65f),
                        topLeft = Offset(bottleLeft, bottleTop),
                        size = Size(bottleW, bottleH),
                        cornerRadius = CornerRadius(14f, 14f),
                        style = Stroke(width = 2f),
                    )
                    // Golden liquid fill inside glass
                    val pad = bottleW * 0.10f
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(tintColor.copy(alpha = 0.55f), tintColor.copy(alpha = 0.25f))
                        ),
                        topLeft = Offset(bottleLeft + pad, bottleTop + bottleH * 0.25f),
                        size = Size(bottleW - pad * 2f, bottleH * 0.67f),
                        cornerRadius = CornerRadius(8f, 8f),
                    )
                    // Specular vertical glint
                    drawLine(
                        color = Color.White.copy(alpha = 0.22f),
                        start = Offset(bottleLeft + bottleW * 0.18f, bottleTop + bottleH * 0.12f),
                        end = Offset(bottleLeft + bottleW * 0.18f, bottleTop + bottleH * 0.84f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round,
                    )
                }

                ProductUniverse.SUPPLEMENT -> {
                    // Luxury matte supplement canister
                    val jarW = w * 0.38f
                    val jarH = h * 0.48f
                    val jarLeft = cx - jarW / 2f
                    val jarTop = cy - jarH * 0.34f

                    // Metallic lid
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(accentLight, accent, Color(0xFF6B5320))),
                        topLeft = Offset(jarLeft + jarW * 0.06f, jarTop - h * 0.09f),
                        size = Size(jarW * 0.88f, h * 0.10f),
                        cornerRadius = CornerRadius(8f, 8f),
                    )
                    // Canister body
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFF141414), Color(0xFF262420), Color(0xFF101010))
                        ),
                        topLeft = Offset(jarLeft, jarTop),
                        size = Size(jarW, jarH),
                        cornerRadius = CornerRadius(14f, 14f),
                    )
                    drawRoundRect(
                        color = accent.copy(alpha = 0.55f),
                        topLeft = Offset(jarLeft, jarTop),
                        size = Size(jarW, jarH),
                        cornerRadius = CornerRadius(14f, 14f),
                        style = Stroke(width = 1.8f),
                    )
                    // Gold label band
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(
                                accent.copy(alpha = 0.2f),
                                tintColor.copy(alpha = 0.42f),
                                accent.copy(alpha = 0.2f),
                            )
                        ),
                        topLeft = Offset(jarLeft + 2f, jarTop + jarH * 0.26f),
                        size = Size(jarW - 4f, jarH * 0.48f),
                    )
                }

                ProductUniverse.TRAINING -> {
                    // Architectural crest + barbell silhouette
                    val diamond = Path().apply {
                        val r = minOf(w, h) * 0.28f
                        moveTo(cx, cy - r)
                        lineTo(cx + r, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r, cy)
                        close()
                    }
                    drawPath(
                        path = diamond,
                        brush = Brush.linearGradient(
                            listOf(accent.copy(alpha = 0.24f), Color(0xFF12100B))
                        ),
                    )
                    drawPath(
                        path = diamond,
                        color = accent.copy(alpha = 0.8f),
                        style = Stroke(width = 2.4f),
                    )
                    // Stylized barbell bar & plates
                    val barHalf = w * 0.22f
                    drawLine(
                        color = accentLight,
                        start = Offset(cx - barHalf, cy),
                        end = Offset(cx + barHalf, cy),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round,
                    )
                    val plateH = h * 0.20f
                    val plateW = w * 0.045f
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(cx - barHalf + w * 0.02f, cy - plateH / 2f),
                        size = Size(plateW, plateH),
                        cornerRadius = CornerRadius(4f, 4f),
                    )
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(cx + barHalf - w * 0.02f - plateW, cy - plateH / 2f),
                        size = Size(plateW, plateH),
                        cornerRadius = CornerRadius(4f, 4f),
                    )
                }
            }
        }

        // Embossed monogram over bottle/jar
        Text(
            text = product.initials,
            fontFamily = PlayfairDisplayFamily,
            fontWeight = FontWeight.Black,
            fontSize = 18.sp,
            letterSpacing = 2.sp,
            color = accentLight.copy(alpha = 0.92f),
            modifier = Modifier.padding(top = if (product.universe == ProductUniverse.FRAGRANCE) 18.dp else 6.dp),
        )
    }
}

@Composable
fun FinanceDualBarChart(
    points: List<DailyFinancePoint>,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    var selectedIdx by remember(points.size) { mutableIntStateOf((points.size - 1).coerceAtLeast(0)) }
    val maxVal = remember(points) {
        max(1L, points.maxOfOrNull { max(it.incomeCop, it.expenseCop) } ?: 1L)
    }

    Column(modifier = modifier) {
        val selected = points.getOrNull(selectedIdx)
        if (selected != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF161410))
                    .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = selected.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                )
                Text(
                    text = "Ing: ${CurrencyFormatter.formatCop(selected.incomeCop)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Egr: ${CurrencyFormatter.formatCop(selected.expenseCop)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ExpenseCrimson,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianBg.copy(alpha = 0.7f))
                .border(1.dp, accent.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            points.forEachIndexed { index, point ->
                val incFrac = (point.incomeCop.toFloat() / maxVal.toFloat()).coerceIn(0.03f, 1f)
                val expFrac = (point.expenseCop.toFloat() / maxVal.toFloat()).coerceIn(0.03f, 1f)
                val isSelected = index == selectedIdx

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isSelected) accent.copy(alpha = 0.12f) else Color.Transparent)
                        .clickable { selectedIdx = index }
                        .padding(horizontal = 1.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(incFrac)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(if (isSelected) accent else accent.copy(alpha = 0.78f))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(expFrac)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(if (isSelected) ExpenseCrimson else ExpenseCrimson.copy(alpha = 0.75f))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ingresos", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                Spacer(modifier = Modifier.width(14.dp))
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(ExpenseCrimson)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Egresos", style = MaterialTheme.typography.bodySmall, color = MutedGray)
            }
            Text(
                text = "Toca una barra",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGray,
            )
        }
    }
}

@Composable
fun SalesBySkuMonthlyChart(
    trends: List<SkuMonthlyTrendSeries>,
    modifier: Modifier = Modifier,
) {
    if (trends.isEmpty()) return
    val accent = LocalEsenzaAccent.current.accent
    var showUnits by remember { mutableIntStateOf(0) }
    var focusedSku by remember(trends) { androidx.compose.runtime.mutableStateOf<String?>(null) }
    val monthLabels = remember(trends) {
        trends.firstOrNull()?.points?.map { it.monthLabel }.orEmpty()
    }
    var selectedMonthIdx by remember(monthLabels.size) {
        mutableIntStateOf((monthLabels.size - 1).coerceAtLeast(0))
    }

    val maxVal = remember(trends, showUnits) {
        val rawMax = trends.maxOfOrNull { s ->
            s.points.maxOfOrNull { pt ->
                if (showUnits == 1) pt.units.toFloat() else pt.revenueCop.toFloat()
            } ?: 1f
        } ?: 1f
        maxOf(1f, rawMax * 1.15f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurface)
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(12.dp)
            .testTag("admin_sales_by_sku_chart"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ventas por SKU · Tendencia Mensual",
                    style = MaterialTheme.typography.titleSmall,
                    color = OffWhite,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Top ${trends.size} SKUs (últimos ${monthLabels.size} meses)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("COP" to 0, "Unid." to 1).forEach { (lbl, mode) ->
                    val active = showUnits == mode
                    Surface(
                        onClick = { showUnits = mode },
                        shape = RoundedCornerShape(99.dp),
                        color = if (active) accent.copy(alpha = 0.2f) else ElevatedSurface,
                        border = BorderStroke(1.dp, if (active) accent else Color.White.copy(alpha = 0.1f)),
                    ) {
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) accent else SoftWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            trends.forEach { series ->
                val seriesColor = Color(series.colorHex)
                val isSelected = focusedSku == null || focusedSku == series.sku
                Surface(
                    onClick = { focusedSku = if (focusedSku == series.sku) null else series.sku },
                    shape = RoundedCornerShape(99.dp),
                    color = if (focusedSku == series.sku) seriesColor.copy(alpha = 0.2f) else ElevatedSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) seriesColor.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.08f),
                    ),
                    modifier = Modifier.alpha(if (isSelected) 1f else 0.45f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(seriesColor),
                        )
                        Text(
                            text = series.sku,
                            style = MaterialTheme.typography.labelSmall,
                            color = OffWhite,
                            fontWeight = FontWeight.Bold,
                        )
                        val sign = if (series.growthPercent >= 0) "+${series.growthPercent}%" else "${series.growthPercent}%"
                        Text(
                            text = sign,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (series.growthPercent >= 0) SuccessEmerald else DangerCoral,
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianBg.copy(alpha = 0.78f))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 14.dp),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val count = max(2, monthLabels.size)
                val stepX = w / (count - 1).toFloat()

                // Horizontal grid lines
                for (i in 0..3) {
                    val y = h * (i / 3f)
                    drawLine(
                        color = Color.White.copy(alpha = 0.08f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f,
                    )
                }

                // Selected month vertical guide
                val selX = selectedMonthIdx * stepX
                drawLine(
                    color = accent.copy(alpha = 0.45f),
                    start = Offset(selX, 0f),
                    end = Offset(selX, h),
                    strokeWidth = 2f,
                )

                // Multi-line SKU trend curves
                trends.forEach { series ->
                    val sColor = Color(series.colorHex)
                    val isFocused = focusedSku == null || focusedSku == series.sku
                    val lineAlpha = if (isFocused) 0.95f else 0.22f
                    val path = Path()
                    series.points.forEachIndexed { idx, pt ->
                        val x = idx * stepX
                        val raw = if (showUnits == 1) pt.units.toFloat() else pt.revenueCop.toFloat()
                        val y = h - (raw / maxVal).coerceIn(0f, 1f) * h
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = sColor.copy(alpha = lineAlpha),
                        style = Stroke(width = if (focusedSku == series.sku) 6f else 4f, cap = StrokeCap.Round),
                    )
                    series.points.forEachIndexed { idx, pt ->
                        val x = idx * stepX
                        val raw = if (showUnits == 1) pt.units.toFloat() else pt.revenueCop.toFloat()
                        val y = h - (raw / maxVal).coerceIn(0f, 1f) * h
                        drawCircle(
                            color = sColor.copy(alpha = lineAlpha),
                            radius = if (idx == selectedMonthIdx) 8f else 5f,
                            center = Offset(x, y),
                        )
                    }
                }
            }
        }

        // Interactive month selector pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            monthLabels.forEachIndexed { idx, label ->
                val active = idx == selectedMonthIdx
                Surface(
                    onClick = { selectedMonthIdx = idx },
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) accent.copy(alpha = 0.22f) else ElevatedSurface,
                    border = BorderStroke(1.dp, if (active) accent else Color.White.copy(alpha = 0.08f)),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) accent else MutedGray,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(vertical = 5.dp).fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }

        // Month snapshot ranking for top SKUs
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            trends.forEachIndexed { idx, series ->
                val pt = series.points.getOrNull(selectedMonthIdx)
                val seriesColor = Color(series.colorHex)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElevatedSurface)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(seriesColor),
                        )
                        Text(
                            text = "#${idx + 1} ${series.sku} · ${series.productName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OffWhite,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = if (showUnits == 1) "${pt?.units ?: 0} u" else CurrencyFormatter.formatCop(pt?.revenueCop ?: 0L),
                        style = MaterialTheme.typography.labelMedium,
                        color = seriesColor,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
