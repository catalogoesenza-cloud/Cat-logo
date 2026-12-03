package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.model.CurrencyFormatter
import com.example.data.model.ProductUniverse
import com.example.data.repository.EsenzaRepository
import com.example.ui.components.CartBottomSheet
import com.example.ui.components.CheckoutBottomSheet
import com.example.ui.components.EsenzaBrandLogo
import com.example.ui.components.ProductDetailView
import com.example.ui.navigation.EsenzaNavHost
import com.example.ui.navigation.EsenzaRoutes
import com.example.ui.navigation.navigateToAdminPanel
import com.example.ui.navigation.navigateToFragranceCatalog
import com.example.ui.navigation.navigateTopLevel
import com.example.ui.navigation.toRoute
import com.example.ui.navigation.toggleCatalogAndAdmin
import com.example.ui.screens.SignInBottomSheet
import com.example.ui.state.AppTab
import com.example.ui.state.EsenzaViewModel
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.EsenzaTheme
import com.example.ui.theme.LocalEsenzaAccent
import com.example.ui.theme.MutedGray
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianElev
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SuccessEmerald
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

@Composable
fun EsenzaApp(repository: EsenzaRepository) {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val viewModel: EsenzaViewModel = viewModel(
        factory = EsenzaViewModel.Factory(repository),
    )

    EsenzaStorefrontContent(
        user = currentUser,
        viewModel = viewModel,
    )
}

@Composable
private fun EsenzaStorefrontContent(
    user: FirebaseUser?,
    viewModel: EsenzaViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var showAccountDialog by remember { mutableStateOf(false) }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: EsenzaRoutes.HOME
    val isAdminRoute = currentRoute == EsenzaRoutes.ADMIN_PANEL
    val isFragranceCatalogRoute = currentRoute == EsenzaRoutes.FRAGRANCE_CATALOG

    // Silently recognize an already-authorized Google session without blocking guest browsing
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { },
            onUnauthenticated = { },
            scope = scope,
        )
    }

    // If the user logs in while waiting to check out, automatically open checkout
    LaunchedEffect(user?.uid) {
        if (user != null && state.pendingCheckoutAfterAuth) {
            viewModel.onAuthSuccessCompleted()
        }
    }

    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2200L)
            viewModel.clearToast()
        }
    }

    // Intercept system Back button for modal sheets; NavHost handles screen backstack
    BackHandler(
        enabled = showAccountDialog ||
            state.isAuthPromptOpen ||
            state.isCheckoutOpen ||
            state.isCartOpen ||
            state.selectedProduct != null,
    ) {
        when {
            showAccountDialog -> showAccountDialog = false
            state.isAuthPromptOpen -> viewModel.dismissAuthPrompt()
            state.isCheckoutOpen -> viewModel.setCheckoutOpen(false)
            state.isCartOpen -> viewModel.setCartOpen(false)
            state.selectedProduct != null -> viewModel.closeProductDetail()
        }
    }

    EsenzaTheme(accentHex = state.storeConfig.accentHex) {
        val accent = LocalEsenzaAccent.current.accent
        val borderSubtle = LocalEsenzaAccent.current.borderSubtle
        val hasOpenModal = state.isCartOpen ||
            state.isCheckoutOpen ||
            state.isAuthPromptOpen ||
            state.selectedProduct != null

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg),
        ) {
            val isWide = maxWidth >= 600.dp

            Scaffold(
                containerColor = ObsidianBg,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ObsidianBg.copy(alpha = 0.96f))
                            .statusBarsPadding(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            EsenzaBrandLogo(brandName = state.storeConfig.brandName)

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(
                                    onClick = {
                                        if (user != null) {
                                            showAccountDialog = true
                                        } else {
                                            viewModel.openAuthPrompt(
                                                reason = "Inicia sesión para guardar tus pedidos y agilizar tu compra."
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .border(
                                            1.dp,
                                            if (user != null) SuccessEmerald.copy(alpha = 0.7f) else borderSubtle,
                                            CircleShape,
                                        )
                                        .minimumInteractiveComponentSize()
                                        .testTag("top_account_button"),
                                ) {
                                    Box {
                                        Icon(
                                            imageVector = if (user != null) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle,
                                            contentDescription = if (user != null) "Cuenta activa" else "Iniciar sesión",
                                            tint = if (user != null) accent else SoftWhite,
                                            modifier = Modifier.size(21.dp),
                                        )
                                        if (user != null) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .align(Alignment.TopEnd)
                                                    .clip(CircleShape)
                                                    .background(SuccessEmerald)
                                                    .border(1.dp, ObsidianBg, CircleShape),
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = { navController.toggleCatalogAndAdmin(currentRoute, viewModel) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(if (isAdminRoute) accent.copy(alpha = 0.16f) else Color.Transparent)
                                        .border(
                                            1.dp,
                                            if (isAdminRoute) accent else borderSubtle,
                                            CircleShape,
                                        )
                                        .minimumInteractiveComponentSize()
                                        .testTag("top_admin_button"),
                                ) {
                                    Icon(
                                        imageVector = if (isAdminRoute) Icons.Default.Storefront else Icons.Default.AdminPanelSettings,
                                        contentDescription = if (isAdminRoute) "Ir al catálogo de fragancias" else "Panel de administración",
                                        tint = accent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.setCartOpen(true) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, borderSubtle, CircleShape)
                                        .minimumInteractiveComponentSize()
                                        .testTag("top_cart_button"),
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (state.cartCount > 0) {
                                                Badge(
                                                    containerColor = accent,
                                                    contentColor = ObsidianBg,
                                                ) {
                                                    Text(
                                                        text = state.cartCount.toString(),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ShoppingBag,
                                            contentDescription = "Abrir carrito",
                                            tint = accent,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                        // Segmented quick-switcher between Fragrance Catalog & Admin Panel
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                onClick = {
                                    navController.navigateToFragranceCatalog(viewModel, ProductUniverse.FRAGRANCE)
                                },
                                shape = RoundedCornerShape(99.dp),
                                color = if (isFragranceCatalogRoute) accent else ElevatedSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isFragranceCatalogRoute) accent else borderSubtle,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("switcher_fragrance_catalog"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Storefront,
                                        contentDescription = null,
                                        tint = if (isFragranceCatalogRoute) ObsidianBg else accent,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Fragancias",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isFragranceCatalogRoute) ObsidianBg else SoftWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            Surface(
                                onClick = { navController.navigateToAdminPanel() },
                                shape = RoundedCornerShape(99.dp),
                                color = if (isAdminRoute) accent else ElevatedSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isAdminRoute) accent else borderSubtle,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("switcher_admin_panel"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = if (isAdminRoute) ObsidianBg else accent,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Panel Admin",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isAdminRoute) ObsidianBg else SoftWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = borderSubtle.copy(alpha = 0.45f))
                    }
                },
                bottomBar = {
                    if (!isWide) {
                        Column(modifier = Modifier.background(ObsidianElev)) {
                            HorizontalDivider(color = borderSubtle.copy(alpha = 0.4f))
                            NavigationBar(
                                containerColor = ObsidianElev,
                                contentColor = OffWhite,
                                windowInsets = WindowInsets.navigationBars,
                            ) {
                                AppTab.entries.forEach { tab ->
                                    val tabRoute = tab.toRoute()
                                    val selected = currentRoute == tabRoute
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (tab == AppTab.CATALOG) {
                                                navController.navigateToFragranceCatalog(viewModel, null)
                                            } else {
                                                navController.navigateTopLevel(tabRoute)
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = tab.label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    letterSpacing = 0.5.sp,
                                                ),
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ObsidianBg,
                                            selectedTextColor = accent,
                                            indicatorColor = accent,
                                            unselectedIconColor = MutedGray,
                                            unselectedTextColor = MutedGray,
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isWide) {
                        NavigationRail(
                            containerColor = ObsidianElev,
                            contentColor = OffWhite,
                            modifier = Modifier
                                .fillMaxHeight()
                                .navigationBarsPadding(),
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            AppTab.entries.forEach { tab ->
                                val tabRoute = tab.toRoute()
                                val selected = currentRoute == tabRoute
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (tab == AppTab.CATALOG) {
                                            navController.navigateToFragranceCatalog(viewModel, null)
                                        } else {
                                            navController.navigateTopLevel(tabRoute)
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ObsidianBg,
                                        selectedTextColor = accent,
                                        indicatorColor = accent,
                                        unselectedIconColor = MutedGray,
                                        unselectedTextColor = MutedGray,
                                    ),
                                    modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(borderSubtle.copy(alpha = 0.35f)),
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        EsenzaNavHost(
                            navController = navController,
                            state = state,
                            viewModel = viewModel,
                            currentUser = user,
                            modifier = Modifier.fillMaxSize(),
                        )

                        // Sticky floating mini-cart bar when cart has items on storefront destinations
                        androidx.compose.animation.AnimatedVisibility(
                            visible = state.cartCount > 0 && !hasOpenModal && !isAdminRoute && state.toastMessage == null,
                            enter = fadeIn() + slideInVertically { it / 2 },
                            exit = fadeOut() + slideOutVertically { it / 2 },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Surface(
                                onClick = { viewModel.setCartOpen(true) },
                                shape = RoundedCornerShape(99.dp),
                                color = CardSurface,
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
                                shadowElevation = 8.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("floating_cart_bar"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(accent),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = state.cartCount.toString(),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = ObsidianBg,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = if (user != null) "Ver carrito y confirmar" else "Ver carrito · Inicia sesión al pagar",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = OffWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = CurrencyFormatter.formatCop(state.cartFinalTotalCop),
                                                fontFamily = PlayfairDisplayFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = accent,
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Ir al carrito",
                                        tint = accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }

                        // Floating Gold Toast
                        androidx.compose.animation.AnimatedVisibility(
                            visible = state.toastMessage != null,
                            enter = fadeIn() + slideInVertically { it / 2 },
                            exit = fadeOut() + slideOutVertically { it / 2 },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(accent)
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                            ) {
                                Text(
                                    text = state.toastMessage.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ObsidianBg,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            if (showAccountDialog && user != null) {
                AlertDialog(
                    onDismissRequest = { showAccountDialog = false },
                    containerColor = CardSurface,
                    titleContentColor = OffWhite,
                    textContentColor = SoftWhite,
                    title = { Text("Sesión activa", style = MaterialTheme.typography.headlineSmall) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = user.displayName?.takeIf { it.isNotBlank() } ?: "Cliente ESENZA",
                                style = MaterialTheme.typography.titleMedium,
                                color = accent,
                            )
                            Text(
                                text = user.email ?: "UID: ${user.uid.take(10)}...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGray,
                            )
                            Text(
                                text = "${state.orders.size} ${if (state.orders.size == 1) "pedido registrado" else "pedidos registrados"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftWhite,
                            )
                        }
                    },
                    confirmButton = {
                        OutlinedButton(
                            onClick = {
                                showAccountDialog = false
                                signOut(credentialManager = credentialManager, scope = scope)
                            },
                            border = BorderStroke(1.dp, DangerCoral.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerCoral),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cerrar sesión")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAccountDialog = false }) {
                            Text("Cerrar", color = accent)
                        }
                    },
                )
            }

            // Full Product Detail View when a catalog/grid product is clicked
            state.selectedProduct?.let { product ->
                ProductDetailView(
                    product = product,
                    freeShippingThresholdCop = state.storeConfig.freeShippingThresholdCop,
                    onDismiss = { viewModel.closeProductDetail() },
                    onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                    onAddToCart = { variant, price, qty ->
                        viewModel.addToCart(product, variant, price, qty)
                    },
                    onBuyNow = { variant, price, qty ->
                        viewModel.buyNow(
                            product = product,
                            variantLabel = variant,
                            unitPriceCop = price,
                            quantity = qty,
                            isAuthenticated = user != null,
                        )
                    },
                )
            }

            if (state.isCartOpen) {
                CartBottomSheet(
                    state = state,
                    isAuthenticated = user != null,
                    onDismiss = { viewModel.setCartOpen(false) },
                    onUpdateQuantity = { id, qty -> viewModel.updateCartQuantity(id, qty) },
                    onRemoveItem = { id -> viewModel.removeCartItem(id) },
                    onClearCart = { viewModel.clearCart() },
                    onApplyPromo = { code -> viewModel.applyPromoCode(code) },
                    onCheckout = { viewModel.requestCheckout(isAuthenticated = user != null) },
                )
            }

            // Checkout is strictly gated behind an authenticated user
            if (state.isCheckoutOpen) {
                if (user != null) {
                    CheckoutBottomSheet(
                        state = state,
                        user = user,
                        onDismiss = { viewModel.setCheckoutOpen(false) },
                        onSubmitOrder = { name, phone, city, addr, pay ->
                            viewModel.submitOrder(name, phone, city, addr, pay)
                        },
                    )
                } else {
                    SignInBottomSheet(
                        brandName = state.storeConfig.brandName,
                        reasonText = "Inicia sesión con Google para confirmar tu pedido.",
                        pendingCheckout = true,
                        cartCount = state.cartCount,
                        cartTotalCop = state.cartFinalTotalCop,
                        onDismiss = { viewModel.setCheckoutOpen(false) },
                        onAuthSuccess = { viewModel.onAuthSuccessCompleted() },
                    )
                }
            }

            if (state.isAuthPromptOpen) {
                SignInBottomSheet(
                    brandName = state.storeConfig.brandName,
                    reasonText = state.authPromptReason,
                    pendingCheckout = state.pendingCheckoutAfterAuth,
                    cartCount = state.cartCount,
                    cartTotalCop = state.cartFinalTotalCop,
                    onDismiss = { viewModel.dismissAuthPrompt() },
                    onAuthSuccess = { viewModel.onAuthSuccessCompleted() },
                )
            }
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector {
    return when (tab) {
        AppTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        AppTab.CATALOG -> if (selected) Icons.Filled.Storefront else Icons.Outlined.Storefront
        AppTab.TRAINING -> if (selected) Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter
        AppTab.ORDERS -> if (selected) Icons.AutoMirrored.Filled.ReceiptLong else Icons.AutoMirrored.Outlined.ReceiptLong
    }
}
