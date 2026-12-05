package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CartItem
import com.example.data.model.CurrencyFormatter
import com.example.data.model.OrderRecord
import com.example.ui.state.EsenzaUiState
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

import com.google.firebase.auth.FirebaseUser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartBottomSheet(
    state: EsenzaUiState,
    isAuthenticated: Boolean,
    onDismiss: () -> Unit,
    onUpdateQuantity: (Long, Int) -> Unit,
    onRemoveItem: (Long) -> Unit,
    onClearCart: () -> Unit,
    onApplyPromo: (String) -> Unit,
    onCheckout: () -> Unit,
) {
    val accent = LocalEsenzaAccent.current.accent
    val accentLight = LocalEsenzaAccent.current.accentLight
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var promoInput by remember(state.promoCode) { mutableStateOf(state.promoCode) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF111111),
        contentColor = OffWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WidaxGroupLogoBadge(width = 54.dp, height = 36.dp, cornerRadius = 9.dp)
                    Column {
                        Text(
                            text = "Tu carrito",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OffWhite,
                        )
                        Text(
                            text = "${state.cartCount} ${if (state.cartCount == 1) "artículo" else "artículos"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                        )
                    }
                }
                if (state.cartItems.isNotEmpty()) {
                    TextButton(onClick = onClearCart) {
                        Text("Vaciar", color = DangerCoral, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Free shipping progress bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardSurface)
                    .border(1.dp, accent.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val shipMsg = remember(state.hasFreeShipping, state.amountToFreeShippingCop, accent) {
                    buildAnnotatedString {
                        if (state.hasFreeShipping) {
                            append("¡Tu pedido tiene ")
                            withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold)) {
                                append("envío gratis")
                            }
                            append("!")
                        } else {
                            append("Te faltan ")
                            withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold)) {
                                append(CurrencyFormatter.formatCop(state.amountToFreeShippingCop))
                            }
                            append(" para envío gratis")
                        }
                    }
                }
                Text(text = shipMsg, style = MaterialTheme.typography.bodySmall, color = SoftWhite)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(ElevatedSurface),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(state.shippingProgress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brush.horizontalGradient(listOf(accent, accentLight)))
                    )
                }
            }

            if (state.cartItems.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = null,
                        tint = MutedGray,
                        modifier = Modifier.size(44.dp),
                    )
                    Text(
                        text = "Tu carrito está vacío",
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite,
                    )
                    Text(
                        text = "Explora fragancias exclusivas, suplementos y planes de transformación.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                state.cartItems.forEach { item ->
                    CartItemRow(
                        item = item,
                        accent = accent,
                        onDecrease = { onUpdateQuantity(item.id, item.quantity - 1) },
                        onIncrease = { onUpdateQuantity(item.id, item.quantity + 1) },
                        onRemove = { onRemoveItem(item.id) },
                    )
                }

                // Promo code row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = promoInput,
                        onValueChange = { promoInput = it },
                        placeholder = { Text("Código (ej. ESENZA10)", style = MaterialTheme.typography.bodySmall) },
                        leadingIcon = {
                            Icon(Icons.Default.LocalOffer, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        },
                        singleLine = true,
                        colors = esenzaFieldColors(accent),
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        onClick = { onApplyPromo(promoInput) },
                        shape = RoundedCornerShape(10.dp),
                        color = accent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier.height(54.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp),
                        ) {
                            Text("APLICAR", style = MaterialTheme.typography.labelMedium, color = accent)
                        }
                    }
                }

                // Quick-apply promo chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("ESENZA10" to "-10% Bienvenida", "ESENZA20" to "-${state.storeConfig.discountPercent}% VIP").forEach { (code, label) ->
                        val active = state.promoCode.equals(code, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (active) accent.copy(alpha = 0.2f) else ElevatedSurface)
                                .border(1.dp, if (active) accent else Color.White.copy(alpha = 0.1f), RoundedCornerShape(99.dp))
                                .clickable {
                                    promoInput = code
                                    onApplyPromo(code)
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "$code · $label",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) accent else SoftWhite,
                            )
                        }
                    }
                }

                if (!state.promoFeedback.isNullOrBlank()) {
                    Text(
                        text = state.promoFeedback,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.promoDiscountPercent > 0) SuccessEmerald else DangerCoral,
                    )
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                // Totals summary
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SummaryRow("Subtotal", CurrencyFormatter.formatCop(state.cartSubtotalCop), SoftWhite)
                    if (state.cartDiscountCop > 0L) {
                        SummaryRow(
                            "Descuento (${state.promoDiscountPercent}%)",
                            "-${CurrencyFormatter.formatCop(state.cartDiscountCop)}",
                            SuccessEmerald,
                        )
                    }
                    SummaryRow(
                        "Envío",
                        if (state.cartShippingCop == 0L) "Gratis" else CurrencyFormatter.formatCop(state.cartShippingCop),
                        if (state.cartShippingCop == 0L) accent else SoftWhite,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Total", style = MaterialTheme.typography.titleMedium, color = OffWhite)
                        Text(
                            text = CurrencyFormatter.formatCop(state.cartFinalTotalCop),
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = accent,
                        )
                    }
                }

                if (!isAuthenticated) {
                    Text(
                        text = "Al continuar te pediremos iniciar sesión con Google para confirmar tu pedido.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                GoldGradientButton(
                    text = if (isAuthenticated) "Finalizar compra" else "Iniciar sesión y pedir",
                    onClick = onCheckout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_button"),
                )
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    accent: Color,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardSurface)
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = item.productName, style = MaterialTheme.typography.titleMedium, color = OffWhite)
            Text(
                text = "${item.variantLabel} · ${CurrencyFormatter.formatCop(item.unitPriceCop)} c/u",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGray,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                SmallRoundButton(icon = Icons.Default.Remove, contentDesc = "Restar", onClick = onDecrease)
                Text(
                    text = item.quantity.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = OffWhite,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                SmallRoundButton(icon = Icons.Default.Add, contentDesc = "Sumar", onClick = onIncrease, tint = accent)
            }
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = CurrencyFormatter.formatCop(item.lineTotalCop),
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = accent,
            )
            IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Eliminar del carrito",
                    tint = DangerCoral,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun SmallRoundButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    onClick: () -> Unit,
    tint: Color = OffWhite,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(ElevatedSurface),
    ) {
        Icon(imageVector = icon, contentDescription = contentDesc, tint = tint, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MutedGray)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = valueColor, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutBottomSheet(
    state: EsenzaUiState,
    user: FirebaseUser,
    onDismiss: () -> Unit,
    onSubmitOrder: (name: String, phone: String, city: String, address: String, payment: String) -> Unit,
) {
    val accent = LocalEsenzaAccent.current.accent
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val saved = state.userAccountDetails
    var name by remember(user.uid, saved.fullName) {
        mutableStateOf(saved.fullName.ifBlank { user.displayName.orEmpty() })
    }
    var phone by remember(saved.phone) { mutableStateOf(saved.phone) }
    var city by remember(saved.city) { mutableStateOf(saved.city.ifBlank { "Medellín" }) }
    var address by remember(saved.address) { mutableStateOf(saved.address) }
    var paymentMethod by remember(saved.preferredPaymentMethod) {
        mutableStateOf(saved.preferredPaymentMethod.ifBlank { "Pago contra entrega" })
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    val paymentOptions = remember {
        listOf("Pago contra entrega", "Nequi / Bancolombia", "Tarjeta crédito/débito")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF111111),
        contentColor = OffWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val confirmed: OrderRecord? = state.lastPlacedOrder
            if (confirmed != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    WidaxCrestMedallion(width = 112.dp, height = 72.dp)
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SuccessEmerald,
                        modifier = Modifier.size(44.dp),
                    )
                    Text(
                        text = "¡Pedido #${confirmed.id} confirmado!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OffWhite,
                    )
                    Text(
                        text = "Gracias, ${confirmed.customerName}. Total: ${CurrencyFormatter.formatCop(confirmed.totalCop)} (${confirmed.paymentMethod}).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftWhite,
                        textAlign = TextAlign.Center,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardSurface)
                            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(14.dp),
                    ) {
                        Text(
                            text = confirmed.itemsSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                        )
                    }

                    GoldGradientButton(
                        text = "Enviar por WhatsApp",
                        onClick = {
                            val cleanPhone = state.storeConfig.phone.replace(Regex("[^0-9]"), "")
                            val message = buildString {
                                append("Hola ${state.storeConfig.brandName}, acabo de confirmar mi pedido #${confirmed.id}:\n")
                                append("Cliente: ${confirmed.customerName}\n")
                                append("Ciudad: ${confirmed.city} - ${confirmed.address}\n")
                                append("Pago: ${confirmed.paymentMethod}\n")
                                append("Artículos: ${confirmed.itemsSummary}\n")
                                append("Total: ${CurrencyFormatter.formatCop(confirmed.totalCop)}")
                            }
                            val url = "https://wa.me/$cleanPhone?text=${Uri.encode(message)}"
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    TextButton(onClick = onDismiss) {
                        Text("Volver a la tienda", color = accent)
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WidaxGroupLogoBadge(width = 54.dp, height = 36.dp, cornerRadius = 9.dp)
                    Text(
                        text = "Finalizar compra",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OffWhite,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardSurface)
                        .border(1.dp, SuccessEmerald.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = user.email ?: (user.displayName ?: "Cuenta verificada"),
                        style = MaterialTheme.typography.bodySmall,
                        color = SuccessEmerald,
                    )
                    Text(
                        text = CurrencyFormatter.formatCop(state.cartFinalTotalCop),
                        style = MaterialTheme.typography.titleMedium,
                        color = accent,
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorText = null },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    colors = esenzaFieldColors(accent),
                    modifier = Modifier.fillMaxWidth().testTag("checkout_name_input"),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; errorText = null },
                    label = { Text("WhatsApp / Teléfono") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = esenzaFieldColors(accent),
                    modifier = Modifier.fillMaxWidth().testTag("checkout_phone_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it; errorText = null },
                        label = { Text("Ciudad") },
                        singleLine = true,
                        colors = esenzaFieldColors(accent),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it; errorText = null },
                        label = { Text("Dirección") },
                        singleLine = true,
                        colors = esenzaFieldColors(accent),
                        modifier = Modifier.weight(1.3f),
                    )
                }

                Text("MÉTODO DE PAGO", style = MaterialTheme.typography.labelSmall, color = accent)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    paymentOptions.forEach { method ->
                        val selected = method == paymentMethod
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) accent.copy(alpha = 0.2f) else ElevatedSurface)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) accent else Color.White.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .clickable { paymentMethod = method }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = method,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) accent else SoftWhite,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                    }
                }

                if (!errorText.isNullOrBlank()) {
                    Text(text = errorText!!, style = MaterialTheme.typography.bodySmall, color = DangerCoral)
                }

                Spacer(modifier = Modifier.height(4.dp))

                GoldGradientButton(
                    text = "Confirmar pedido",
                    onClick = {
                        if (name.isBlank() || phone.isBlank() || address.isBlank()) {
                            errorText = "Por favor completa nombre, WhatsApp y dirección."
                        } else {
                            onSubmitOrder(name, phone, city, address, paymentMethod)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_order_button"),
                )
            }
        }
    }
}

@Composable
fun esenzaFieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent,
    unfocusedBorderColor = accent.copy(alpha = 0.28f),
    focusedLabelColor = accent,
    unfocusedLabelColor = MutedGray,
    focusedTextColor = OffWhite,
    unfocusedTextColor = OffWhite,
    cursorColor = accent,
    focusedContainerColor = ElevatedSurface.copy(alpha = 0.55f),
    unfocusedContainerColor = ElevatedSurface.copy(alpha = 0.35f),
)
