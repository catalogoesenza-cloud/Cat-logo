package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrencyFormatter
import com.example.data.model.EcosystemCompany
import com.example.data.model.OrderRecord
import com.example.data.model.ProductUniverse
import com.example.data.model.TrainingGoal
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.ProductCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TopBusinessBackdrop
import com.example.ui.components.WidaxCommunityBanner
import com.example.ui.components.WidaxGroupLogoBadge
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Refresh
import com.google.firebase.auth.FirebaseUser

@Composable
fun TrainingScreen(
    state: EsenzaUiState,
    viewModel: EsenzaViewModel,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    val goal = state.selectedTrainingGoal
    val trainingPlans = state.products.filter { it.universe == ProductUniverse.TRAINING }

    val recPlan = state.products.find { it.id == goal.recommendedPlanId }
    val recSup = state.products.find { it.id == goal.recommendedSupplementId }
    val recFrag = state.products.find { it.id == goal.recommendedFragranceId }

    Box(modifier = modifier.fillMaxSize()) {
        TopBusinessBackdrop(
            company = EcosystemCompany.WIDAX_PERFORMANCE,
            modifier = Modifier.align(Alignment.TopCenter),
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
        item {
            SectionHeader(
                titleLeading = "Entrenamiento",
                titleAccent = "personalizado",
                subtitle = "El tercer universo ESENZA: disciplina física, nutrición inteligente y presencia.",
            )
        }

        // Goal Advisor Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        WidaxGroupLogoBadge(width = 56.dp, height = 36.dp, cornerRadius = 9.dp)
                        Text(
                            text = "ASISTENTE DE TRANSFORMACIÓN WIDAX",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                        )
                    }
                    Text(
                        text = "¿Cuál es tu objetivo principal?",
                        style = MaterialTheme.typography.titleLarge,
                        color = OffWhite,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TrainingGoal.entries.forEach { option ->
                            val selected = option == goal
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) accent else ElevatedSurface)
                                    .border(
                                        1.dp,
                                        if (selected) accent else Color.White.copy(alpha = 0.1f),
                                        RoundedCornerShape(10.dp),
                                    )
                                    .clickable { viewModel.selectTrainingGoal(option) }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = option.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) ObsidianBg else SoftWhite,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    Text(
                        text = goal.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftWhite,
                    )

                    // Weekly split preview
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "ESTRUCTURA SEMANAL SUGERIDA",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedGray,
                        )
                        goal.weeklySplit.forEach { dayLine ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(text = dayLine, style = MaterialTheme.typography.bodySmall, color = OffWhite)
                            }
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    Text(
                        text = "TU STACK DE LOS TRES UNIVERSOS",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                    val recFragOpt = recFrag?.let { it.sizes.getOrNull(1) ?: it.sizes.firstOrNull() }
                    val stackTotalCop = (recPlan?.basePriceCop ?: 0L) +
                        (recSup?.basePriceCop ?: 0L) +
                        (recFragOpt?.priceCop ?: recFrag?.basePriceCop ?: 0L)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        recPlan?.let {
                            StackSummaryLine(
                                label = "Programa",
                                name = it.name,
                                price = CurrencyFormatter.formatCop(it.basePriceCop),
                                accent = accent,
                                onClick = { viewModel.openProductDetail(it) },
                            )
                        }
                        recSup?.let {
                            StackSummaryLine(
                                label = "Suplemento",
                                name = it.name,
                                price = CurrencyFormatter.formatCop(it.basePriceCop),
                                accent = accent,
                                onClick = { viewModel.openProductDetail(it) },
                            )
                        }
                        recFrag?.let {
                            StackSummaryLine(
                                label = "Fragancia",
                                name = "${it.name} (${recFragOpt?.label ?: "30 ml"})",
                                price = CurrencyFormatter.formatCop(recFragOpt?.priceCop ?: it.basePriceCop),
                                accent = accent,
                                onClick = { viewModel.openProductDetail(it) },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElevatedSurface.copy(alpha = 0.7f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Total del stack", style = MaterialTheme.typography.labelSmall, color = MutedGray)
                            Text("Incluye envío gratis", style = MaterialTheme.typography.bodySmall, color = SuccessEmerald)
                        }
                        Text(
                            text = CurrencyFormatter.formatCop(stackTotalCop),
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = accent,
                        )
                    }

                    GoldGradientButton(
                        text = "Añadir stack completo",
                        onClick = { viewModel.addRecommendedStack(goal) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_recommended_stack_button"),
                    )
                }
            }
        }

        item {
            Text(
                text = "PROGRAMAS DISPONIBLES",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
        }

        items(trainingPlans) { plan ->
            ProductCard(
                product = plan,
                isCompared = plan.id in state.compareProductIds,
                onOpenDetail = { viewModel.openProductDetail(plan) },
                onToggleFavorite = { viewModel.toggleFavorite(plan.id) },
                onToggleCompare = { viewModel.toggleCompareProduct(plan.id) },
                onAddToCart = { variant, price -> viewModel.addToCart(plan, variant, price) },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            WidaxCommunityBanner(
                communityUrl = state.storeConfig.communityWhatsappUrl,
                compact = true,
            )
        }
    }
    }
}

@Composable
private fun StackSummaryLine(
    label: String,
    name: String,
    price: String,
    accent: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MutedGray)
            Text(text = name, style = MaterialTheme.typography.bodyMedium, color = OffWhite, fontWeight = FontWeight.SemiBold)
        }
        Text(text = price, style = MaterialTheme.typography.titleMedium, color = accent)
    }
}

@Composable
fun OrdersScreen(
    state: EsenzaUiState,
    viewModel: EsenzaViewModel,
    currentUser: FirebaseUser? = null,
    onExploreCatalog: () -> Unit = { viewModel.openCatalogForUniverse(null) },
    onOpenProfile: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("orders_lazy_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                WidaxGroupLogoBadge(width = 76.dp, height = 48.dp, cornerRadius = 11.dp)
                SectionHeader(
                    titleLeading = "Tus",
                    titleAccent = "pedidos",
                    subtitle = "Historial guardado en tu dispositivo y soporte directo por WhatsApp.",
                )
            }
        }

        if (currentUser == null) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(28.dp),
                            )
                            Column {
                                Text("Acceso requerido al pedir", style = MaterialTheme.typography.titleMedium, color = OffWhite)
                                Text(
                                    text = "Explora libremente e inicia sesión cuando quieras confirmar tu orden.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedGray,
                                )
                            }
                        }
                        GoldGradientButton(
                            text = "Iniciar sesión con Google",
                            compact = true,
                            onClick = {
                                viewModel.openAuthPrompt(
                                    "Inicia sesión con Google para realizar pedidos y consultar tu historial."
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("orders_sign_in_button"),
                        )
                    }
                }
            }
        } else {
            item {
                Surface(
                    onClick = onOpenProfile,
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("orders_open_profile_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(28.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentUser.displayName?.takeIf { it.isNotBlank() } ?: "Mi perfil ESENZA",
                                style = MaterialTheme.typography.titleMedium,
                                color = OffWhite,
                            )
                            Text(
                                text = "Gestionar mis datos de cuenta, dirección y historial completo",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGray,
                            )
                        }
                        Text(
                            text = "Ver perfil →",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        if (state.orders.isNotEmpty()) {
            item {
                val totalSpent = state.orders.sumOf { it.totalCop }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("PEDIDOS", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MutedGray)
                            Text(
                                text = state.orders.size.toString(),
                                fontFamily = PlayfairDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = OffWhite,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("TOTAL INVERTIDO", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MutedGray)
                            Text(
                                text = CurrencyFormatter.formatCop(totalSpent),
                                fontFamily = PlayfairDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = accent,
                            )
                        }
                    }
                }
            }
        }

        // Concierge WhatsApp card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.SupportAgent,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(32.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Asesoría VIP WhatsApp", style = MaterialTheme.typography.titleMedium, color = OffWhite)
                        Text(
                            text = "${state.storeConfig.phone} · ${state.storeConfig.city}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                        )
                    }
                    GoldGradientButton(
                        text = "Escribir",
                        compact = true,
                        onClick = {
                            val clean = state.storeConfig.phone.replace(Regex("[^0-9]"), "")
                            val url = "https://wa.me/$clean?text=${Uri.encode("Hola ${state.storeConfig.brandName}, necesito asesoría personalizada.")}"
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        },
                    )
                }
            }
        }

        // WIDAX GROUP Official WhatsApp Community Card
        item {
            WidaxCommunityBanner(
                communityUrl = state.storeConfig.communityWhatsappUrl,
                compact = true,
            )
        }

        if (state.orders.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                        contentDescription = null,
                        tint = MutedGray,
                        modifier = Modifier.size(46.dp),
                    )
                    Text("Aún no tienes pedidos", style = MaterialTheme.typography.titleLarge, color = OffWhite)
                    Text(
                        text = "Cuando confirmes tu compra desde el carrito, aparecerá aquí con su estado y resumen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGray,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    GoldGradientButton(
                        text = "Explorar catálogo",
                        onClick = onExploreCatalog,
                    )
                }
            }
        } else {
            items(state.orders, key = { it.id }) { order ->
                OrderHistoryCard(
                    order = order,
                    accent = accent,
                    onReorder = { viewModel.reorder(order) },
                )
            }
        }
    }
}

@Composable
fun OrderHistoryCard(
    order: OrderRecord,
    accent: Color,
    onReorder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dateLabel = remember(order.createdAtMillis) {
        SimpleDateFormat("dd MMM yyyy · HH:mm", Locale.forLanguageTag("es-CO"))
            .format(Date(order.createdAtMillis))
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("order_history_card_${order.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Pedido #${order.id}",
                    style = MaterialTheme.typography.titleMedium,
                    color = OffWhite,
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(SuccessEmerald.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = order.status.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = SuccessEmerald,
                    )
                }
            }
            Text(text = "$dateLabel · ${order.city}", style = MaterialTheme.typography.bodySmall, color = MutedGray)
            Text(text = order.itemsSummary, style = MaterialTheme.typography.bodySmall, color = SoftWhite)
            HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(text = order.paymentMethod, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                    Text(
                        text = CurrencyFormatter.formatCop(order.totalCop),
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = accent,
                    )
                }
                Surface(
                    onClick = onReorder,
                    shape = RoundedCornerShape(99.dp),
                    color = accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                        Text("Repetir", style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
