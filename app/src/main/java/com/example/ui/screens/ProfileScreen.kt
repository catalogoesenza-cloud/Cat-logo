package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.auth.onGoogleSignInClicked
import com.example.data.model.CurrencyFormatter
import com.example.data.model.OrderRecord
import com.example.data.model.UserAccountDetails
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.WidaxCommunityBanner
import com.example.ui.components.WidaxCrestMedallion
import com.example.ui.components.WidaxGroupLogoBadge
import com.example.ui.components.esenzaFieldColors
import com.example.ui.state.EsenzaUiState
import com.example.ui.state.EsenzaViewModel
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

@Composable
fun ProfileScreen(
    state: EsenzaUiState,
    viewModel: EsenzaViewModel,
    currentUser: FirebaseUser?,
    onSignOut: () -> Unit,
    onExploreCatalog: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    ProfileContent(
        state = state,
        isAuthenticated = currentUser != null,
        accountDisplayName = currentUser?.displayName.orEmpty(),
        accountEmail = currentUser?.email.orEmpty(),
        accountPhotoUri = currentUser?.photoUrl,
        isSigningIn = isSigningIn,
        authError = authError,
        onSignInClick = {
            authError = null
            isSigningIn = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isSigningIn = false
                    viewModel.showToast("✓ Sesión iniciada con Google")
                },
                onAuthError = { message ->
                    isSigningIn = false
                    authError = message
                },
                scope = scope,
                onAuthCancelled = {
                    isSigningIn = false
                },
            )
        },
        onSaveAccountDetails = { details ->
            viewModel.saveUserAccountDetails(details, currentUser)
        },
        onReorder = { order -> viewModel.reorder(order) },
        onSignOut = onSignOut,
        onExploreCatalog = onExploreCatalog,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun ProfileContent(
    state: EsenzaUiState,
    isAuthenticated: Boolean,
    accountDisplayName: String,
    accountEmail: String,
    accountPhotoUri: Uri?,
    isSigningIn: Boolean,
    authError: String?,
    onSignInClick: () -> Unit,
    onSaveAccountDetails: (UserAccountDetails) -> Unit,
    onReorder: (OrderRecord) -> Unit,
    onSignOut: () -> Unit,
    onExploreCatalog: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    val accentLight = LocalEsenzaAccent.current.accentLight
    val borderSubtle = LocalEsenzaAccent.current.borderSubtle
    val context = LocalContext.current

    val resolvedName = remember(state.userAccountDetails.fullName, accountDisplayName) {
        state.userAccountDetails.fullName
            .ifBlank { accountDisplayName }
            .ifBlank { "Cliente ESENZA" }
    }
    val initials = remember(resolvedName) {
        resolvedName
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "ES" }
    }
    val totalSpentCop = remember(state.orders) { state.orders.sumOf { it.totalCop } }
    val favoritesCount = remember(state.products) { state.products.count { it.isFavorite } }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen"),
    ) {
        val isExpanded = maxWidth >= 720.dp

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1120.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                ) {
                    ProfileTopHeaderRow(
                        accent = accent,
                        onBack = onBack,
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("profile_scroll_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {

                if (!isAuthenticated) {
                    item {
                        GuestProfileCard(
                            accent = accent,
                            accentLight = accentLight,
                            borderSubtle = borderSubtle,
                            isSigningIn = isSigningIn,
                            authError = authError,
                            onSignInClick = onSignInClick,
                            onExploreCatalog = onExploreCatalog,
                        )
                    }
                    item {
                        WidaxCommunityBanner(
                            communityUrl = state.storeConfig.communityWhatsappUrl,
                            compact = true,
                        )
                    }
                } else {
                    item {
                        AuthenticatedProfileHeaderCard(
                            resolvedName = resolvedName,
                            email = accountEmail.ifBlank { "Cuenta verificada con Google" },
                            initials = initials,
                            photoUri = accountPhotoUri,
                            accent = accent,
                            accentLight = accentLight,
                            borderSubtle = borderSubtle,
                            onSignOut = onSignOut,
                        )
                    }

                    item {
                        ProfileKpiRow(
                            ordersCount = state.orders.size,
                            totalSpentCop = totalSpentCop,
                            favoritesCount = favoritesCount,
                            accent = accent,
                        )
                    }

                    if (isExpanded) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(18.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                AccountDetailsCard(
                                    savedDetails = state.userAccountDetails,
                                    fallbackName = accountDisplayName,
                                    verifiedEmail = accountEmail,
                                    accent = accent,
                                    borderSubtle = borderSubtle,
                                    onSave = onSaveAccountDetails,
                                    modifier = Modifier.weight(1f),
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    OrderHistoryHeaderRow(
                                        ordersCount = state.orders.size,
                                        accent = accent,
                                    )
                                    if (state.orders.isEmpty()) {
                                        EmptyOrderHistoryCard(
                                            accent = accent,
                                            onExploreCatalog = onExploreCatalog,
                                        )
                                    } else {
                                        state.orders.forEach { order ->
                                            OrderHistoryCard(
                                                order = order,
                                                accent = accent,
                                                onReorder = { onReorder(order) },
                                            )
                                        }
                                    }
                                    WhatsAppConciergeProfileCard(
                                        brandName = state.storeConfig.brandName,
                                        phone = state.storeConfig.phone,
                                        city = state.storeConfig.city,
                                        accent = accent,
                                        onOpenWhatsApp = { url ->
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                            }
                                        },
                                    )
                                    WidaxCommunityBanner(
                                        communityUrl = state.storeConfig.communityWhatsappUrl,
                                        compact = true,
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            AccountDetailsCard(
                                savedDetails = state.userAccountDetails,
                                fallbackName = accountDisplayName,
                                verifiedEmail = accountEmail,
                                accent = accent,
                                borderSubtle = borderSubtle,
                                onSave = onSaveAccountDetails,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        item {
                            OrderHistoryHeaderRow(
                                ordersCount = state.orders.size,
                                accent = accent,
                            )
                        }

                        if (state.orders.isEmpty()) {
                            item {
                                EmptyOrderHistoryCard(
                                    accent = accent,
                                    onExploreCatalog = onExploreCatalog,
                                )
                            }
                        } else {
                            items(state.orders, key = { it.id }) { order ->
                                OrderHistoryCard(
                                    order = order,
                                    accent = accent,
                                    onReorder = { onReorder(order) },
                                )
                            }
                        }

                        item {
                            WhatsAppConciergeProfileCard(
                                brandName = state.storeConfig.brandName,
                                phone = state.storeConfig.phone,
                                city = state.storeConfig.city,
                                accent = accent,
                                onOpenWhatsApp = { url ->
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                },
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
        }
    }
}
}

@Composable
private fun ProfileTopHeaderRow(
    accent: Color,
    onBack: () -> Unit,
) {
    val headline = remember(accent) {
        buildAnnotatedString {
            append("Tu cuenta ")
            withStyle(SpanStyle(color = accent, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Normal)) {
                append("ESENZA")
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(CardSurface)
                .border(1.dp, accent.copy(alpha = 0.28f), CircleShape)
                .minimumInteractiveComponentSize()
                .testTag("profile_back_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
                tint = OffWhite,
            )
        }
        WidaxGroupLogoBadge(width = 58.dp, height = 38.dp, cornerRadius = 9.dp)
        Column {
            Text(
                text = "PERFIL DE CLIENTE",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
            Text(
                text = headline,
                style = MaterialTheme.typography.headlineLarge,
                color = OffWhite,
            )
        }
    }
}

@Composable
private fun GuestProfileCard(
    accent: Color,
    accentLight: Color,
    borderSubtle: Color,
    isSigningIn: Boolean,
    authError: String?,
    onSignInClick: () -> Unit,
    onExploreCatalog: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, borderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_guest_card"),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            WidaxCrestMedallion(width = 116.dp, height = 74.dp)

            Text(
                text = "Inicia sesión para ver tu perfil",
                style = MaterialTheme.typography.headlineMedium,
                color = OffWhite,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Accede con tu cuenta de Google para gestionar tus datos de envío, método de pago favorito e historial completo de pedidos.",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftWhite,
                textAlign = TextAlign.Center,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ElevatedSurface.copy(alpha = 0.7f))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GuestBenefitRow(
                    icon = Icons.Default.LocalShipping,
                    text = "Dirección y ciudad pre-cargadas al confirmar compras",
                    accent = accent,
                )
                GuestBenefitRow(
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    text = "Historial de pedidos con repetición en un toque",
                    accent = accent,
                )
                GuestBenefitRow(
                    icon = Icons.Default.VerifiedUser,
                    text = "Protección de cuenta con Google Credential Manager",
                    accent = accent,
                )
            }

            if (!authError.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DangerCoral.copy(alpha = 0.14f))
                        .border(1.dp, DangerCoral.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                ) {
                    Text(
                        text = authError,
                        style = MaterialTheme.typography.bodySmall,
                        color = DangerCoral,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            val buttonShape = RoundedCornerShape(99.dp)
            Button(
                onClick = onSignInClick,
                enabled = !isSigningIn,
                shape = buttonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = ObsidianBg,
                    disabledContainerColor = accent.copy(alpha = 0.35f),
                    disabledContentColor = ObsidianBg,
                ),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(buttonShape)
                    .background(Brush.linearGradient(listOf(accent, accentLight)))
                    .testTag("profile_google_sign_in_button"),
            ) {
                if (isSigningIn) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = ObsidianBg,
                        strokeWidth = 2.4.dp,
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = ObsidianBg,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "CONTINUAR CON GOOGLE",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp,
                            ),
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onExploreCatalog,
                border = BorderStroke(1.dp, borderSubtle),
                shape = RoundedCornerShape(99.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("profile_explore_catalog_button"),
            ) {
                Text("Seguir explorando el catálogo", color = accent)
            }
        }
    }
}

@Composable
private fun GuestBenefitRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    accent: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = SoftWhite,
        )
    }
}

@Composable
private fun AuthenticatedProfileHeaderCard(
    resolvedName: String,
    email: String,
    initials: String,
    photoUri: Uri?,
    accent: Color,
    accentLight: Color,
    borderSubtle: Color,
    onSignOut: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_header_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (photoUri != null) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = "Foto de perfil de $resolvedName",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(2.dp, accent, CircleShape),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(accent, accentLight)))
                            .border(1.dp, borderSubtle, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initials,
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = ObsidianBg,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(SuccessEmerald.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = SuccessEmerald,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "MIEMBRO VERIFICADO",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = SuccessEmerald,
                        )
                    }
                    Text(
                        text = resolvedName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = OffWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tus datos permanecen listos para futuros pedidos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftWhite,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(10.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.dp, DangerCoral.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerCoral),
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("profile_sign_out_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cerrar sesión")
                }
            }
        }
    }
}

@Composable
private fun ProfileKpiRow(
    ordersCount: Int,
    totalSpentCop: Long,
    favoritesCount: Int,
    accent: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_kpi_row"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ProfileKpiTile(
            label = "PEDIDOS",
            value = ordersCount.toString(),
            valueColor = OffWhite,
            accent = accent,
            modifier = Modifier.weight(1f),
        )
        ProfileKpiTile(
            label = "INVERTIDO",
            value = CurrencyFormatter.formatCop(totalSpentCop),
            valueColor = accent,
            accent = accent,
            modifier = Modifier.weight(1.35f),
        )
        ProfileKpiTile(
            label = "FAVORITOS",
            value = favoritesCount.toString(),
            valueColor = OffWhite,
            accent = accent,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ProfileKpiTile(
    label: String,
    value: String,
    valueColor: Color,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = MutedGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AccountDetailsCard(
    savedDetails: UserAccountDetails,
    fallbackName: String,
    verifiedEmail: String,
    accent: Color,
    borderSubtle: Color,
    onSave: (UserAccountDetails) -> Unit,
    modifier: Modifier = Modifier,
) {
    var fullName by remember(savedDetails.fullName, fallbackName) {
        mutableStateOf(savedDetails.fullName.ifBlank { fallbackName })
    }
    var phone by remember(savedDetails.phone) {
        mutableStateOf(savedDetails.phone)
    }
    var city by remember(savedDetails.city) {
        mutableStateOf(savedDetails.city.ifBlank { "Medellín" })
    }
    var address by remember(savedDetails.address) {
        mutableStateOf(savedDetails.address)
    }
    var paymentMethod by remember(savedDetails.preferredPaymentMethod) {
        mutableStateOf(savedDetails.preferredPaymentMethod.ifBlank { "Pago contra entrega" })
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val paymentOptions = remember {
        listOf("Pago contra entrega", "Nequi / Bancolombia", "Tarjeta crédito/débito")
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, borderSubtle),
        modifier = modifier.testTag("profile_account_form"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.ManageAccounts,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
                Column {
                    Text(
                        text = "GESTIÓN DE CUENTA",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                    Text(
                        text = "Datos personales y envío",
                        style = MaterialTheme.typography.titleLarge,
                        color = OffWhite,
                    )
                }
            }

            if (verifiedEmail.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElevatedSurface.copy(alpha = 0.7f))
                        .border(1.dp, borderSubtle, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CORREO VERIFICADO GOOGLE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = MutedGray,
                        )
                        Text(
                            text = verifiedEmail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SuccessEmerald,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; validationError = null },
                label = { Text("Nombre completo") },
                singleLine = true,
                colors = esenzaFieldColors(accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input"),
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; validationError = null },
                label = { Text("WhatsApp / Teléfono") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                colors = esenzaFieldColors(accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_phone_input"),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Ciudad") },
                    singleLine = true,
                    colors = esenzaFieldColors(accent),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_city_input"),
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Dirección de entrega") },
                    singleLine = true,
                    colors = esenzaFieldColors(accent),
                    modifier = Modifier
                        .weight(1.35f)
                        .testTag("profile_address_input"),
                )
            }

            Text(
                text = "MÉTODO DE PAGO PREFERIDO",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                paymentOptions.forEachIndexed { idx, method ->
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
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("profile_payment_option_$idx"),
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

            if (!validationError.isNullOrBlank()) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = DangerCoral,
                )
            }

            GoldGradientButton(
                text = "Guardar cambios",
                onClick = {
                    if (fullName.isBlank()) {
                        validationError = "Por favor ingresa tu nombre completo."
                    } else {
                        onSave(
                            UserAccountDetails(
                                fullName = fullName.trim(),
                                phone = phone.trim(),
                                city = city.trim().ifBlank { "Medellín" },
                                address = address.trim(),
                                preferredPaymentMethod = paymentMethod,
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_save_button"),
            )
        }
    }
}

@Composable
private fun OrderHistoryHeaderRow(
    ordersCount: Int,
    accent: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_orders_section"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = "HISTORIAL DE PEDIDOS",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
            Text(
                text = "Tus compras recientes",
                style = MaterialTheme.typography.titleLarge,
                color = OffWhite,
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(99.dp))
                .background(accent.copy(alpha = 0.16f))
                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(99.dp))
                .padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
            Text(
                text = "$ordersCount ${if (ordersCount == 1) "pedido" else "pedidos"}",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
        }
    }
}

@Composable
private fun EmptyOrderHistoryCard(
    accent: Color,
    onExploreCatalog: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_orders_empty"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                contentDescription = null,
                tint = MutedGray,
                modifier = Modifier.size(40.dp),
            )
            Text(
                text = "Aún no has realizado pedidos",
                style = MaterialTheme.typography.titleMedium,
                color = OffWhite,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Cuando confirmes tu primera compra, verás el detalle, método de pago y opción para repetir pedido aquí.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGray,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            GoldGradientButton(
                text = "Explorar catálogo",
                onClick = onExploreCatalog,
                modifier = Modifier.testTag("profile_empty_explore_button"),
            )
        }
    }
}

@Composable
private fun WhatsAppConciergeProfileCard(
    brandName: String,
    phone: String,
    city: String,
    accent: Color,
    onOpenWhatsApp: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Default.SupportAgent,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(30.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Atención personalizada",
                    style = MaterialTheme.typography.titleMedium,
                    color = OffWhite,
                )
                Text(
                    text = "$phone · $city",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                )
            }
            GoldGradientButton(
                text = "WhatsApp",
                compact = true,
                onClick = {
                    val clean = phone.replace(Regex("[^0-9]"), "")
                    val url = "https://wa.me/$clean?text=${Uri.encode("Hola $brandName, necesito ayuda con mi cuenta o pedidos.")}"
                    onOpenWhatsApp(url)
                },
            )
        }
    }
}
