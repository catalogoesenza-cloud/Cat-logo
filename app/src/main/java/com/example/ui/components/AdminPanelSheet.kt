package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HideImage
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.local.ProductPhotoStorage
import com.example.data.model.AdminAlertCategory
import com.example.data.model.CompanyAdminProfile
import com.example.data.model.CurrencyFormatter
import com.example.data.model.EcosystemCompany
import com.example.data.model.EcosystemCompanyMetrics
import com.example.data.model.Product
import com.example.data.model.ProductSizeOption
import com.example.data.model.ProductUniverse
import com.example.notifications.AdminNotificationHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch
import com.example.ui.state.AdminTab
import com.example.ui.state.EsenzaUiState
import com.example.ui.state.EsenzaViewModel
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.LocalEsenzaAccent
import com.example.ui.theme.LuxuryAccentPresets
import com.example.ui.theme.MutedGray
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.parseHexColor

@Composable
fun AdminScreen(
    state: EsenzaUiState,
    viewModel: EsenzaViewModel,
    onGoToFragranceCatalog: () -> Unit,
    onLockAndExit: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenEcosystemPublicView: (EcosystemCompany) -> Unit = {},
) {
    val accent = LocalEsenzaAccent.current.accent
    var isCompactSidebarOpen by remember { mutableStateOf(false) }

    if (!state.isAdminUnlocked) {
        Box(modifier = modifier.fillMaxWidth()) {
            TopBusinessBackdrop(
                company = state.adminSelectedCompany,
                modifier = Modifier.align(Alignment.TopCenter),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp)
                    .padding(bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AdminPersistingBrandHeader(
                    state = state,
                    accent = accent,
                    showSidebarToggle = false,
                    isSidebarOpen = false,
                    onToggleSidebar = {},
                    onGoToFragranceCatalog = onGoToFragranceCatalog,
                    onLockAndExit = onLockAndExit,
                )
                AdminPinLockSection(
                    errorMessage = state.adminPinError,
                    accent = accent,
                    onSubmitPin = { viewModel.verifyAdminPin(it) },
                )
            }
        }
        return
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 600.dp
        TopBusinessBackdrop(
            company = state.adminSelectedCompany,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isWide) 14.dp else 0.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (isWide) {
                UnifiedAdminNavigationSidebar(
                    state = state,
                    accent = accent,
                    onSelectBrandCatalog = { company -> viewModel.selectAdminCompanyCatalog(company) },
                    onSelectTab = { tab -> viewModel.selectAdminTab(tab) },
                    onOpenPublicView = { onOpenEcosystemPublicView(state.adminSelectedCompany) },
                    onLockAndExit = onLockAndExit,
                    modifier = Modifier
                        .width(248.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isWide) 6.dp else 18.dp, vertical = 16.dp)
                    .padding(bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AdminPersistingBrandHeader(
                    state = state,
                    accent = accent,
                    showSidebarToggle = !isWide,
                    isSidebarOpen = isCompactSidebarOpen,
                    onToggleSidebar = { isCompactSidebarOpen = !isCompactSidebarOpen },
                    onGoToFragranceCatalog = onGoToFragranceCatalog,
                    onLockAndExit = onLockAndExit,
                    onOpenPushCenter = {
                        viewModel.selectAdminTab(AdminTab.STORE)
                        viewModel.markAllAdminAlertsRead()
                    },
                )

                if (!isWide) {
                    AnimatedVisibility(
                        visible = isCompactSidebarOpen,
                        enter = fadeIn(tween(200)) + expandVertically(tween(240, easing = FastOutSlowInEasing)),
                        exit = fadeOut(tween(150)) + shrinkVertically(tween(200, easing = FastOutSlowInEasing)),
                    ) {
                        UnifiedAdminNavigationSidebar(
                            state = state,
                            accent = accent,
                            onSelectBrandCatalog = { company ->
                                viewModel.selectAdminCompanyCatalog(company)
                                isCompactSidebarOpen = false
                            },
                            onSelectTab = { tab ->
                                viewModel.selectAdminTab(tab)
                                isCompactSidebarOpen = false
                            },
                            onOpenPublicView = {
                                isCompactSidebarOpen = false
                                onOpenEcosystemPublicView(state.adminSelectedCompany)
                            },
                            onLockAndExit = onLockAndExit,
                            onCloseDrawer = { isCompactSidebarOpen = false },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                AdminEcosystemSelectorCard(
                    state = state,
                    accent = accent,
                    onSelectCompany = { viewModel.selectAdminCompany(it) },
                    onOpenPublicView = onOpenEcosystemPublicView,
                )

                // Segmented admin tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AdminTab.entries.forEach { tab ->
                        val selected = state.adminTab == tab
                        Surface(
                            onClick = { viewModel.selectAdminTab(tab) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) accent else Color.Transparent,
                            border = BorderStroke(1.dp, if (selected) accent else accent.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("admin_tab_${tab.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) ObsidianBg else SoftWhite,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                AnimatedContent(
                    targetState = state.adminSelectedCompany to state.adminTab,
                    transitionSpec = {
                        val companyChanged = initialState.first != targetState.first
                        val forward = if (companyChanged) {
                            targetState.first.ordinal >= initialState.first.ordinal
                        } else {
                            targetState.second.ordinal >= initialState.second.ordinal
                        }
                        val dir = if (forward) 1 else -1
                        val enterSpec = tween<androidx.compose.ui.unit.IntOffset>(
                            durationMillis = 240,
                            easing = FastOutSlowInEasing,
                        )
                        val exitSpec = tween<androidx.compose.ui.unit.IntOffset>(
                            durationMillis = 170,
                            easing = FastOutSlowInEasing,
                        )
                        val enter = fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                            slideInHorizontally(enterSpec) { fullWidth -> dir * (fullWidth / 14) } +
                            slideInVertically(enterSpec) { fullHeight -> fullHeight / 28 }
                        val exit = fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                            slideOutHorizontally(exitSpec) { fullWidth -> -dir * (fullWidth / 18) } +
                            slideOutVertically(exitSpec) { fullHeight -> -fullHeight / 36 }
                        enter.togetherWith(exit).using(SizeTransform(clip = false))
                    },
                    label = "adminEcosystemContentTransition",
                ) { (_, currentTab) ->
                    when (currentTab) {
                        AdminTab.STORE -> AdminStoreTab(state = state, viewModel = viewModel, accent = accent)
                        AdminTab.CATALOG -> AdminCatalogTab(state = state, viewModel = viewModel, accent = accent)
                        AdminTab.FINANCE -> AdminFinanceTab(state = state, viewModel = viewModel, accent = accent)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPersistingBrandHeader(
    state: EsenzaUiState,
    accent: Color,
    showSidebarToggle: Boolean,
    isSidebarOpen: Boolean,
    onToggleSidebar: () -> Unit,
    onGoToFragranceCatalog: () -> Unit,
    onLockAndExit: () -> Unit,
    onOpenPushCenter: () -> Unit = {},
) {
    val activeCompany = state.adminSelectedCompany
    val activeProfile = state.activeAdminCompanyProfile
    val headerColor by animateColorAsState(
        targetValue = parseHexColor(state.effectiveHeaderAccentHex),
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "adminPersistingHeaderAccent",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        headerColor.copy(alpha = 0.16f),
                        CardSurface,
                    )
                )
            )
            .border(1.dp, headerColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("admin_persisting_header"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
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
                if (showSidebarToggle) {
                    IconButton(
                        onClick = onToggleSidebar,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSidebarOpen) headerColor.copy(alpha = 0.22f) else ElevatedSurface)
                            .border(1.dp, headerColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .minimumInteractiveComponentSize()
                            .testTag("admin_sidebar_toggle"),
                    ) {
                        Icon(
                            imageVector = if (isSidebarOpen) Icons.Default.Close else Icons.Default.Menu,
                            contentDescription = if (isSidebarOpen) "Cerrar menú lateral" else "Abrir menú de marcas",
                            tint = headerColor,
                        )
                    }
                }
                if (activeCompany == EcosystemCompany.DRAKO) {
                    DrakoLogoBadge(size = 42.dp, cornerRadius = 10.dp)
                } else {
                    WidaxGroupLogoBadge(width = 56.dp, height = 38.dp, cornerRadius = 9.dp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (state.isAdminUnlocked) "${activeProfile.division.uppercase()} · ACTIVO" else "MODO ADMINISTRACIÓN",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp),
                        color = headerColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (state.isAdminUnlocked) activeProfile.publicName else "Panel de control",
                        style = MaterialTheme.typography.titleLarge,
                        color = OffWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("admin_persisting_header_title"),
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.isAdminUnlocked && state.unreadAdminAlertsCount > 0) {
                    Surface(
                        onClick = onOpenPushCenter,
                        shape = RoundedCornerShape(99.dp),
                        color = accent.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, accent),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("admin_unread_alerts_badge"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Alertas push sin leer",
                                tint = accent,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${state.unreadAdminAlertsCount}",
                                style = MaterialTheme.typography.labelMedium,
                                color = OffWhite,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Surface(
                    onClick = onGoToFragranceCatalog,
                    shape = RoundedCornerShape(99.dp),
                    color = accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_to_catalog_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Catálogo",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
                if (state.isAdminUnlocked) {
                    IconButton(
                        onClick = onLockAndExit,
                        modifier = Modifier
                            .size(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("admin_close_button"),
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = "Bloquear y salir", tint = MutedGray)
                    }
                }
            }
        }
    }
}

@Composable
private fun UnifiedAdminNavigationSidebar(
    state: EsenzaUiState,
    accent: Color,
    onSelectBrandCatalog: (EcosystemCompany) -> Unit,
    onSelectTab: (AdminTab) -> Unit,
    onOpenPublicView: () -> Unit,
    onLockAndExit: () -> Unit,
    modifier: Modifier = Modifier,
    onCloseDrawer: (() -> Unit)? = null,
) {
    val activeCompany = state.adminSelectedCompany
    val sidebarBrands = remember {
        listOf(
            EcosystemCompany.DRAKO,
            EcosystemCompany.ESENZA,
            EcosystemCompany.WIDAX_PERFORMANCE,
            EcosystemCompany.ALL,
        )
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(accent.copy(alpha = 0.1f), CardSurface, CardSurface)
                )
            )
            .border(1.dp, accent.copy(alpha = 0.38f), RoundedCornerShape(18.dp))
            .padding(14.dp)
            .testTag("admin_unified_sidebar"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WidaxGroupLogoBadge(width = 44.dp, height = 30.dp, cornerRadius = 8.dp)
                Column {
                    Text(
                        text = "SIDEBAR ADMIN",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.4.sp),
                        color = accent,
                    )
                    Text(
                        text = "WIDAX Control",
                        style = MaterialTheme.typography.titleSmall,
                        color = OffWhite,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            if (onCloseDrawer != null) {
                IconButton(
                    onClick = onCloseDrawer,
                    modifier = Modifier.size(48.dp).minimumInteractiveComponentSize(),
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar barra lateral", tint = MutedGray)
                }
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

        Text(
            text = "CATÁLOGOS POR MARCA",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.4.sp),
            color = MutedGray,
        )

        sidebarBrands.forEach { company ->
            val selected = company == activeCompany
            val profile = state.ecosystemProfiles[company] ?: CompanyAdminProfile(company)
            val compColor = parseHexColor(profile.accentHex)
            val count = state.adminCompanyMetrics[company]?.totalProducts
                ?: if (company.targetUniverse == null) state.products.size
                else state.products.count { it.universe == company.targetUniverse }
            val displayLabel = when (company) {
                EcosystemCompany.ALL -> "Todas las marcas"
                EcosystemCompany.WIDAX_PERFORMANCE -> "WIDAX"
                else -> company.shortLabel
            }

            Surface(
                onClick = { onSelectBrandCatalog(company) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) compColor.copy(alpha = 0.18f) else ElevatedSurface,
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) compColor else Color.White.copy(alpha = 0.1f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("admin_sidebar_brand_${company.name.lowercase()}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(compColor),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = OffWhite,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = profile.division,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                color = MutedGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (selected) compColor.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (selected) compColor else MutedGray,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

        Text(
            text = "MÓDULOS DE GESTIÓN",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.4.sp),
            color = MutedGray,
        )

        AdminTab.entries.forEach { tab ->
            val selected = state.adminTab == tab
            val tabIcon = when (tab) {
                AdminTab.CATALOG -> Icons.Default.Inventory2
                AdminTab.STORE -> Icons.Default.Palette
                AdminTab.FINANCE -> Icons.Default.QueryStats
            }
            Surface(
                onClick = { onSelectTab(tab) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) accent.copy(alpha = 0.18f) else Color.Transparent,
                border = BorderStroke(1.dp, if (selected) accent else Color.White.copy(alpha = 0.08f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("admin_sidebar_tab_${tab.name.lowercase()}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = tabIcon,
                        contentDescription = tab.label,
                        tint = if (selected) accent else SoftWhite,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) accent else OffWhite,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

        Surface(
            onClick = onOpenPublicView,
            shape = RoundedCornerShape(10.dp),
            color = accent.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                Text(
                    text = "Vista pública de marca",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun AdminEcosystemSelectorCard(
    state: EsenzaUiState,
    accent: Color,
    onSelectCompany: (EcosystemCompany) -> Unit,
    onOpenPublicView: (EcosystemCompany) -> Unit,
) {
    val activeCompany = state.adminSelectedCompany
    val activeProfile = state.activeAdminCompanyProfile
    val targetColor = parseHexColor(activeProfile.accentHex)
    val activeColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "ecoActiveColor",
    )
    val metrics = state.adminCompanyMetrics[activeCompany] ?: EcosystemCompanyMetrics(
        company = activeCompany,
        totalProducts = state.adminScopedProducts.size,
        availableProducts = state.adminScopedProducts.count { it.isAvailable },
        netProfitCop = state.financeSummary.netProfitCop,
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .border(1.dp, activeColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(14.dp)
            .testTag("admin_ecosystem_selector"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Business,
                    contentDescription = null,
                    tint = activeColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "ECOSISTEMA MULTI-EMPRESA",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                    color = activeColor,
                )
            }
            Text(
                text = "Uso exclusivo admin",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = MutedGray,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EcosystemCompany.entries.forEach { company ->
                val selected = company == activeCompany
                val profile = state.ecosystemProfiles[company]
                val companyColor = parseHexColor(profile?.accentHex ?: company.accentHex)
                val compCount = state.adminCompanyMetrics[company]?.totalProducts
                    ?: if (company.targetUniverse == null) state.products.size
                    else state.products.count { it.universe == company.targetUniverse }

                Surface(
                    onClick = { onSelectCompany(company) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) companyColor.copy(alpha = 0.22f) else ElevatedSurface,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) companyColor else Color.White.copy(alpha = 0.12f),
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_eco_${company.name.lowercase()}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(companyColor)
                        )
                        Text(
                            text = company.shortLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) OffWhite else SoftWhite,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(
                                    if (selected) companyColor.copy(alpha = 0.3f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = compCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (selected) companyColor else MutedGray,
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ElevatedSurface)
                .border(1.dp, activeColor.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedContent(
                targetState = activeCompany,
                transitionSpec = {
                    val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                    val enter = fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(tween(250, easing = FastOutSlowInEasing)) { width -> dir * (width / 5) } +
                        slideInVertically(tween(250, easing = FastOutSlowInEasing)) { height -> height / 6 }
                    val exit = fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                        slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { width -> -dir * (width / 6) }
                    enter.togetherWith(exit).using(SizeTransform(clip = false))
                },
                modifier = Modifier.weight(1f),
                label = "ecoSummaryTransition",
            ) { animatedCompany ->
                val animatedProfile = state.ecosystemProfiles[animatedCompany] ?: CompanyAdminProfile(animatedCompany)
                val animatedMetrics = state.adminCompanyMetrics[animatedCompany] ?: metrics
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = animatedProfile.publicName,
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${animatedProfile.division} · ${animatedMetrics.availableProducts}/${animatedMetrics.totalProducts} en stock · Utilidad ${CurrencyFormatter.formatCop(animatedMetrics.netProfitCop)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                onClick = { onOpenPublicView(activeCompany) },
                shape = RoundedCornerShape(99.dp),
                color = accent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_eco_open_public"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "Vista pública",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Abrir vista pública",
                        tint = accent,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }

        if (activeCompany == EcosystemCompany.ALL) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_multicompany_overview"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "EMPRESAS DEL GRUPO WIDAX",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 1.sp),
                    color = MutedGray,
                )
                EcosystemCompany.entries.filter { it != EcosystemCompany.ALL }.forEach { comp ->
                    val compProfile = state.ecosystemProfiles[comp] ?: CompanyAdminProfile(comp)
                    val compColor = parseHexColor(compProfile.accentHex)
                    val compMetrics = state.adminCompanyMetrics[comp] ?: EcosystemCompanyMetrics(company = comp)
                    Surface(
                        onClick = { onSelectCompany(comp) },
                        shape = RoundedCornerShape(12.dp),
                        color = ElevatedSurface,
                        border = BorderStroke(1.dp, compColor.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_overview_${comp.name.lowercase()}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = compProfile.publicName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = OffWhite,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "${compProfile.division} · ${compMetrics.availableProducts}/${compMetrics.totalProducts} stock · ${CurrencyFormatter.formatCop(compMetrics.netProfitCop)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "Gestionar →",
                                style = MaterialTheme.typography.labelSmall,
                                color = compColor,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPinLockSection(
    errorMessage: String?,
    accent: Color,
    onSubmitPin: (String) -> Unit,
) {
    var pinInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            WidaxGroupLogoBadge(width = 58.dp, height = 38.dp, cornerRadius = 9.dp)
            Text("Acceso restringido", style = MaterialTheme.typography.titleLarge, color = OffWhite)
        }
        Text(
            text = "Acceso privado exclusivo para administración. Ingresa tu clave para gestionar empresas, catálogo y finanzas.",
            style = MaterialTheme.typography.bodySmall,
            color = MutedGray,
            textAlign = TextAlign.Center,
        )
        OutlinedTextField(
            value = pinInput,
            onValueChange = { if (it.length <= 8) pinInput = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            colors = esenzaFieldColors(accent),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_pin_input"),
        )
        if (!errorMessage.isNullOrBlank()) {
            Text(text = errorMessage, style = MaterialTheme.typography.bodySmall, color = DangerCoral)
        }
        GoldGradientButton(
            text = "Ingresar",
            onClick = { onSubmitPin(pinInput) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_pin_submit"),
        )
    }
}

@Composable
private fun AdminStoreTab(
    state: EsenzaUiState,
    viewModel: EsenzaViewModel,
    accent: Color,
) {
    val selectedCompany = state.adminSelectedCompany
    if (selectedCompany != EcosystemCompany.ALL) {
        val profile = state.activeAdminCompanyProfile
        val companyAccent = parseHexColor(profile.accentHex)
        var publicName by remember(selectedCompany, profile.publicName) { mutableStateOf(profile.publicName) }
        var division by remember(selectedCompany, profile.division) { mutableStateOf(profile.division) }
        var slogan by remember(selectedCompany, profile.slogan) { mutableStateOf(profile.slogan) }
        var spotlight by remember(selectedCompany, profile.spotlightLabel) { mutableStateOf(profile.spotlightLabel) }
        var contactPhone by remember(selectedCompany, profile.contactPhone) { mutableStateOf(profile.contactPhone) }
        var contactEmail by remember(selectedCompany, profile.contactEmail) { mutableStateOf(profile.contactEmail) }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Perfil activo de ${profile.publicName}. Los cambios se sincronizan en tiempo real con el hub WIDAX Meta.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGray,
            )

            AdminSectionTitle("Identidad de empresa (${selectedCompany.shortLabel})", companyAccent)
            OutlinedTextField(
                value = publicName,
                onValueChange = {
                    publicName = it
                    viewModel.updateCompanyProfile(selectedCompany) { p -> p.copy(publicName = it) }
                },
                label = { Text("Nombre público de la empresa") },
                singleLine = true,
                colors = esenzaFieldColors(companyAccent),
                modifier = Modifier.fillMaxWidth().testTag("admin_company_name_input"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = division,
                    onValueChange = {
                        division = it
                        viewModel.updateCompanyProfile(selectedCompany) { p -> p.copy(division = it) }
                    },
                    label = { Text("División") },
                    singleLine = true,
                    colors = esenzaFieldColors(companyAccent),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = spotlight,
                    onValueChange = {
                        spotlight = it
                        viewModel.updateCompanyProfile(selectedCompany) { p -> p.copy(spotlightLabel = it) }
                    },
                    label = { Text("Distintivo") },
                    singleLine = true,
                    colors = esenzaFieldColors(companyAccent),
                    modifier = Modifier.weight(1f),
                )
            }
            OutlinedTextField(
                value = slogan,
                onValueChange = {
                    slogan = it
                    viewModel.updateCompanyProfile(selectedCompany) { p -> p.copy(slogan = it) }
                },
                label = { Text("Propuesta de valor / Eslogan") },
                colors = esenzaFieldColors(companyAccent),
                modifier = Modifier.fillMaxWidth(),
            )

            Text("COLOR DE DIVISIÓN", style = MaterialTheme.typography.labelSmall, color = companyAccent)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LuxuryAccentPresets.forEach { preset ->
                    val swatchColor = parseHexColor(preset.hex)
                    val selected = profile.accentHex.equals(preset.hex, ignoreCase = true)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                viewModel.updateCompanyProfile(selectedCompany) { p -> p.copy(accentHex = preset.hex) }
                            },
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) OffWhite else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape,
                                )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = preset.name.substringBefore(" "),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = if (selected) companyAccent else MutedGray,
                        )
                    }
                }
            }

            AdminSectionTitle("Canales de atención", companyAccent)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = contactPhone,
                    onValueChange = {
                        contactPhone = it
                        viewModel.updateCompanyProfile(selectedCompany) { p -> p.copy(contactPhone = it) }
                    },
                    label = { Text("WhatsApp división") },
                    singleLine = true,
                    colors = esenzaFieldColors(companyAccent),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = contactEmail,
                    onValueChange = {
                        contactEmail = it
                        viewModel.updateCompanyProfile(selectedCompany) { p -> p.copy(contactEmail = it) }
                    },
                    label = { Text("Correo") },
                    singleLine = true,
                    colors = esenzaFieldColors(companyAccent),
                    modifier = Modifier.weight(1f),
                )
            }

            GoldGradientButton(
                text = "Aplicar estilo en tienda",
                onClick = { viewModel.applyCompanyThemeToStore(selectedCompany) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_apply_company_theme"),
            )

            Surface(
                onClick = { viewModel.selectAdminCompany(EcosystemCompany.ALL) },
                shape = RoundedCornerShape(99.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Configuración global WIDAX Group",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftWhite,
                    )
                }
            }

            AdminFcmNotificationCenterCard(
                state = state,
                viewModel = viewModel,
                accent = companyAccent,
            )
        }
        return
    }

    val cfg = state.storeConfig
    var brandName by remember(cfg.brandName) { mutableStateOf(cfg.brandName) }
    var slogan by remember(cfg.slogan) { mutableStateOf(cfg.slogan) }
    var heroText by remember(cfg.heroText) { mutableStateOf(cfg.heroText) }
    var phone by remember(cfg.phone) { mutableStateOf(cfg.phone) }
    var email by remember(cfg.email) { mutableStateOf(cfg.email) }
    var city by remember(cfg.city) { mutableStateOf(cfg.city) }
    var freeShip by remember(cfg.freeShippingThresholdCop) { mutableStateOf(cfg.freeShippingThresholdCop.toString()) }
    var discount by remember(cfg.discountPercent) { mutableStateOf(cfg.discountPercent.toString()) }
    var days by remember(cfg.offerDurationDays) { mutableStateOf(cfg.offerDurationDays.toString()) }
    var communityUrl by remember(cfg.communityWhatsappUrl) { mutableStateOf(cfg.communityWhatsappUrl) }
    var newPin by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Configuración global del ecosistema WIDAX. Edita los campos y mira cómo cambia la tienda en tiempo real.",
            style = MaterialTheme.typography.bodySmall,
            color = MutedGray,
        )

        AdminSectionTitle("Marca y Estilo", accent)
        OutlinedTextField(
            value = brandName,
            onValueChange = {
                brandName = it
                viewModel.updateStoreConfig { c -> c.copy(brandName = it) }
            },
            label = { Text("Nombre de la empresa") },
            singleLine = true,
            colors = esenzaFieldColors(accent),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = slogan,
            onValueChange = {
                slogan = it
                viewModel.updateStoreConfig { c -> c.copy(slogan = it) }
            },
            label = { Text("Eslogan") },
            singleLine = true,
            colors = esenzaFieldColors(accent),
            modifier = Modifier.fillMaxWidth(),
        )

        Text("COLOR PRINCIPAL", style = MaterialTheme.typography.labelSmall, color = accent)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LuxuryAccentPresets.forEach { preset ->
                val swatchColor = parseHexColor(preset.hex)
                val selected = cfg.accentHex.equals(preset.hex, ignoreCase = true)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            viewModel.updateStoreConfig { c -> c.copy(accentHex = preset.hex) }
                        },
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) OffWhite else Color.White.copy(alpha = 0.25f),
                                shape = CircleShape,
                            )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = preset.name.substringBefore(" "),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = if (selected) accent else MutedGray,
                    )
                }
            }
        }

        AdminSectionTitle("Contacto y Textos", accent)
        OutlinedTextField(
            value = heroText,
            onValueChange = {
                heroText = it
                viewModel.updateStoreConfig { c -> c.copy(heroText = it) }
            },
            label = { Text("Texto del inicio") },
            colors = esenzaFieldColors(accent),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = it
                    viewModel.updateStoreConfig { c -> c.copy(phone = it) }
                },
                label = { Text("Teléfono") },
                singleLine = true,
                colors = esenzaFieldColors(accent),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = city,
                onValueChange = {
                    city = it
                    viewModel.updateStoreConfig { c -> c.copy(city = it) }
                },
                label = { Text("Ciudad") },
                singleLine = true,
                colors = esenzaFieldColors(accent),
                modifier = Modifier.weight(0.8f),
            )
        }
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                viewModel.updateStoreConfig { c -> c.copy(email = it) }
            },
            label = { Text("Correo") },
            singleLine = true,
            colors = esenzaFieldColors(accent),
            modifier = Modifier.fillMaxWidth(),
        )

        AdminSectionTitle("Envío, Oferta y Seguridad", accent)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = freeShip,
                onValueChange = { raw ->
                    freeShip = raw
                    raw.toLongOrNull()?.let { v ->
                        viewModel.updateStoreConfig { c -> c.copy(freeShippingThresholdCop = v.coerceAtLeast(0L)) }
                    }
                },
                label = { Text("Envío gratis ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = esenzaFieldColors(accent),
                modifier = Modifier.weight(1.2f),
            )
            OutlinedTextField(
                value = discount,
                onValueChange = { raw ->
                    discount = raw
                    raw.toIntOrNull()?.let { v ->
                        viewModel.updateStoreConfig { c -> c.copy(discountPercent = v.coerceIn(0, 90)) }
                    }
                },
                label = { Text("Desc. (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = esenzaFieldColors(accent),
                modifier = Modifier.weight(0.8f),
            )
            OutlinedTextField(
                value = days,
                onValueChange = { raw ->
                    days = raw
                    raw.toIntOrNull()?.let { v -> viewModel.updateOfferDurationDays(v) }
                },
                label = { Text("Días") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = esenzaFieldColors(accent),
                modifier = Modifier.weight(0.7f),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CardSurface)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Mostrar banner de oferta especial", style = MaterialTheme.typography.bodyMedium, color = OffWhite)
            Switch(
                checked = cfg.showOffer,
                onCheckedChange = { checked -> viewModel.updateStoreConfig { c -> c.copy(showOffer = checked) } },
                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = accent),
            )
        }

        OutlinedTextField(
            value = communityUrl,
            onValueChange = {
                communityUrl = it
                viewModel.updateStoreConfig { c -> c.copy(communityWhatsappUrl = it.trim()) }
            },
            label = { Text("Enlace comunidad WhatsApp WIDAX") },
            singleLine = true,
            colors = esenzaFieldColors(accent),
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = newPin,
            onValueChange = { raw ->
                if (raw.length <= 8) {
                    newPin = raw
                    if (raw.length >= 4) {
                        viewModel.updateStoreConfig { c -> c.copy(adminPin = raw) }
                    }
                }
            },
            label = { Text("Nueva clave privada admin (mín. 4 dígitos)") },
            placeholder = { Text("••••") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            colors = esenzaFieldColors(accent),
            modifier = Modifier.fillMaxWidth(),
        )

        AdminFcmNotificationCenterCard(
            state = state,
            viewModel = viewModel,
            accent = accent,
        )
    }
}

@Composable
private fun AdminFcmNotificationCenterCard(
    state: EsenzaUiState,
    viewModel: EsenzaViewModel,
    accent: Color,
) {
    val context = LocalContext.current
    val pushCfg = state.adminPushConfig
    var hasPermission by remember {
        mutableStateOf(AdminNotificationHelper.hasNotificationPermission(context))
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted || AdminNotificationHelper.hasNotificationPermission(context)
        if (granted) {
            viewModel.syncFcmTokenAndTopics(context)
            viewModel.showToast("✓ Notificaciones push activadas")
        } else {
            viewModel.showToast("Activa el permiso de notificaciones en Ajustes")
        }
    }

    val tokenPreview = remember(pushCfg.fcmToken) {
        if (pushCfg.fcmToken.isBlank()) {
            "Token FCM pendiente (Play Services)"
        } else if (pushCfg.fcmToken.length > 26) {
            "${pushCfg.fcmToken.take(14)}…${pushCfg.fcmToken.takeLast(8)}"
        } else {
            pushCfg.fcmToken
        }
    }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    AdminSectionTitle("Centro Push FCM · Ventas & Inventario", accent)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurface)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(14.dp)
            .testTag("admin_fcm_center_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Column {
                    Text(
                        text = "Firebase Cloud Messaging",
                        style = MaterialTheme.typography.titleSmall,
                        color = OffWhite,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Tópicos: ${pushCfg.topicSales} · ${pushCfg.topicInventory}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = MutedGray,
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = if (hasPermission) SuccessEmerald.copy(alpha = 0.16f) else DangerCoral.copy(alpha = 0.16f),
                border = BorderStroke(
                    1.dp,
                    if (hasPermission) SuccessEmerald.copy(alpha = 0.55f) else DangerCoral.copy(alpha = 0.55f),
                ),
            ) {
                Text(
                    text = if (hasPermission) "PUSH ACTIVO" else "SIN PERMISO",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (hasPermission) SuccessEmerald else DangerCoral,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            GoldGradientButton(
                text = "Activar permisos push en dispositivo",
                onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_fcm_permission_btn"),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ElevatedSurface)
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "TOKEN FCM DEL DISPOSITIVO",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = MutedGray,
                )
                Text(
                    text = tokenPreview,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (pushCfg.fcmToken.isNotBlank()) {
                    IconButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(ClipData.newPlainText("WIDAX FCM Token", pushCfg.fcmToken))
                            viewModel.showToast("✓ Token FCM copiado")
                        },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copiar token FCM",
                            tint = accent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                IconButton(
                    onClick = { viewModel.refreshFcmToken(context) },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("admin_fcm_refresh_token_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Actualizar token FCM",
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ElevatedSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Alertas de nuevas ventas", style = MaterialTheme.typography.bodyMedium, color = OffWhite)
                Text(
                    "Suscripción FCM '${pushCfg.topicSales}' al confirmar pedidos",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = MutedGray,
                )
            }
            Switch(
                checked = pushCfg.salesAlertsEnabled,
                onCheckedChange = { checked ->
                    viewModel.toggleAdminPushPreference(AdminAlertCategory.SALE, checked, context)
                },
                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = accent),
                modifier = Modifier.testTag("admin_fcm_switch_sales"),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ElevatedSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Alertas de inventario y SKU", style = MaterialTheme.typography.bodyMedium, color = OffWhite)
                Text(
                    "Suscripción FCM '${pushCfg.topicInventory}' ante edición, stock o bajas",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = MutedGray,
                )
            }
            Switch(
                checked = pushCfg.inventoryAlertsEnabled,
                onCheckedChange = { checked ->
                    viewModel.toggleAdminPushPreference(AdminAlertCategory.INVENTORY, checked, context)
                },
                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = accent),
                modifier = Modifier.testTag("admin_fcm_switch_inventory"),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                onClick = { viewModel.sendTestAdminPush(AdminAlertCategory.SALE, context) },
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("admin_fcm_test_sale_btn"),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Text(
                        text = "Probar push venta",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Surface(
                onClick = { viewModel.sendTestAdminPush(AdminAlertCategory.INVENTORY, context) },
                shape = RoundedCornerShape(10.dp),
                color = ElevatedSurface,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("admin_fcm_test_inventory_btn"),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Text(
                        text = "Probar push stock",
                        style = MaterialTheme.typography.labelMedium,
                        color = OffWhite,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "EVENTOS RECIENTES (${state.adminAlerts.size})",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = accent,
            )
            if (state.adminAlerts.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (state.unreadAdminAlertsCount > 0) {
                        TextButton(
                            onClick = { viewModel.markAllAdminAlertsRead() },
                            modifier = Modifier.testTag("admin_fcm_mark_read_btn"),
                        ) {
                            Text("Marcar leídas", style = MaterialTheme.typography.labelSmall, color = accent)
                        }
                    }
                    TextButton(
                        onClick = { viewModel.clearAdminAlerts() },
                        modifier = Modifier.testTag("admin_fcm_clear_alerts_btn"),
                    ) {
                        Text("Limpiar", style = MaterialTheme.typography.labelSmall, color = DangerCoral)
                    }
                }
            }
        }

        if (state.adminAlerts.isEmpty()) {
            Text(
                text = "Sin alertas registradas aún. Al confirmarse una compra o editar inventario aparecerán aquí.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGray,
            )
        } else {
            state.adminAlerts.take(5).forEach { alert ->
                val catColor = if (alert.category == AdminAlertCategory.SALE) SuccessEmerald else accent
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElevatedSurface)
                        .border(
                            1.dp,
                            if (!alert.isRead) catColor.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.06f),
                            RoundedCornerShape(10.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (!alert.isRead) catColor else MutedGray.copy(alpha = 0.4f)),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${alert.category.labelEs.uppercase()} · ${alert.companyLabel}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = catColor,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = timeFormatter.format(Date(alert.timestampMillis)),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = MutedGray,
                            )
                        }
                        Text(
                            text = alert.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = OffWhite,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = alert.body,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MutedGray,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCatalogTab(
    state: EsenzaUiState,
    viewModel: EsenzaViewModel,
    accent: Color,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var inspiredBy by remember { mutableStateOf("") }
    var exactMeasures by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var universe by remember {
        mutableStateOf(state.adminSelectedCompany.targetUniverse ?: ProductUniverse.FRAGRANCE)
    }
    LaunchedEffect(state.adminSelectedCompany) {
        state.adminSelectedCompany.targetUniverse?.let { target ->
            universe = target
        }
    }
    var newProductPhotoUri by remember { mutableStateOf("") }
    var pickingTarget by remember { mutableStateOf<String?>(null) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var editingDraftPhotoUri by remember { mutableStateOf("") }

    fun handlePickedUri(uri: Uri?) {
        val target = pickingTarget
        pickingTarget = null
        if (uri == null) return
        scope.launch {
            val saved = ProductPhotoStorage.savePickedPhoto(context, uri)
            if (saved == null) {
                viewModel.showToast("No se pudo cargar la foto seleccionada")
                return@launch
            }
            when {
                target == null || target == "NEW" -> newProductPhotoUri = saved
                target == "EDIT" -> editingDraftPhotoUri = saved
                target.startsWith("MAIN:") -> viewModel.updateProductPhoto(target.removePrefix("MAIN:"), saved)
                target.startsWith("SIZE:") -> {
                    val parts = target.removePrefix("SIZE:").split(":")
                    val prodId = parts.getOrNull(0).orEmpty()
                    val sizeIdx = parts.getOrNull(1)?.toIntOrNull() ?: 0
                    if (prodId.isNotBlank()) {
                        viewModel.updateProductPresentationPhoto(prodId, sizeIdx, saved)
                    }
                }
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> handlePickedUri(uri) }

    val fallbackGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri -> handlePickedUri(uri) }

    fun launchPhotoPicker(target: String, useGalleryFallback: Boolean = false) {
        pickingTarget = target
        if (useGalleryFallback) {
            runCatching { fallbackGalleryLauncher.launch("image/*") }
                .onFailure { viewModel.showToast("No se encontró selector multimedia") }
            return
        }
        try {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        } catch (_: ActivityNotFoundException) {
            runCatching { fallbackGalleryLauncher.launch("image/*") }
                .onFailure { viewModel.showToast("No se encontró galería de imágenes") }
        }
    }

    var adminSearch by remember { mutableStateOf("") }
    val scopedProducts = state.adminScopedProducts
    val filteredAdminProducts = remember(scopedProducts, adminSearch) {
        val q = adminSearch.trim()
        if (q.isEmpty()) scopedProducts
        else scopedProducts.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.sku.contains(q, ignoreCase = true) ||
                it.universe.labelEs.contains(q, ignoreCase = true) ||
                it.exactMeasures.contains(q, ignoreCase = true)
        }
    }

    val esenzaPresentations = remember(state.products) {
        state.products.filter { it.universe == ProductUniverse.FRAGRANCE && it.sizes.isNotEmpty() }
    }
    val showEsenzaPresentationStudio = state.adminSelectedCompany == EcosystemCompany.ALL ||
        state.adminSelectedCompany == EcosystemCompany.ESENZA

    editingProduct?.let { targetProduct ->
        AdminEditProductDialog(
            product = targetProduct,
            draftPhotoUri = editingDraftPhotoUri,
            accent = accent,
            onPickPhoto = { launchPhotoPicker("EDIT") },
            onClearPhoto = { editingDraftPhotoUri = "" },
            onDismiss = { editingProduct = null },
            onSave = { updated ->
                viewModel.updateProduct(updated)
                editingProduct = null
            },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "${state.activeAdminCompanyProfile.publicName} · ${scopedProducts.size} productos en división",
            style = MaterialTheme.typography.bodySmall,
            color = SuccessEmerald,
            modifier = Modifier.testTag("admin_catalog_scope_label"),
        )

        AdminSectionTitle("Agregar nuevo producto", accent)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ProductUniverse.entries.forEach { u ->
                val selected = u == universe
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) accent.copy(alpha = 0.2f) else ElevatedSurface)
                        .border(1.dp, if (selected) accent else Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .clickable { universe = u }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(u.labelEs, style = MaterialTheme.typography.labelMedium, color = if (selected) accent else SoftWhite)
                }
            }
        }

        // Photo Picker Card for new product
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardSurface)
                .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                .clickable { launchPhotoPicker("NEW") }
                .padding(12.dp)
                .testTag("admin_pick_new_photo_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ElevatedSurface)
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (newProductPhotoUri.isNotBlank()) {
                    val previewModel: Any = if (newProductPhotoUri.startsWith("file://")) {
                        File(Uri.parse(newProductPhotoUri).path ?: newProductPhotoUri.removePrefix("file://"))
                    } else {
                        newProductPhotoUri
                    }
                    AsyncImage(
                        model = ImageRequest.Builder(context).data(previewModel).crossfade(true).build(),
                        contentDescription = "Foto seleccionada",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(56.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (newProductPhotoUri.isNotBlank()) "Foto lista desde multimedia" else "Subir foto desde multimedia",
                    style = MaterialTheme.typography.labelLarge,
                    color = OffWhite,
                )
                Text(
                    text = if (newProductPhotoUri.isNotBlank()) "Toca para cambiar la imagen" else "Selecciona una foto de tu galería o archivos",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                )
            }
            Surface(
                onClick = { launchPhotoPicker("NEW", useGalleryFallback = true) },
                shape = RoundedCornerShape(8.dp),
                color = accent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
            ) {
                Text(
                    text = "Galería",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                )
            }
            if (newProductPhotoUri.isNotBlank()) {
                IconButton(
                    onClick = { newProductPhotoUri = "" },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Quitar foto", tint = DangerCoral, modifier = Modifier.size(18.dp))
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre del producto") },
                singleLine = true,
                colors = esenzaFieldColors(accent),
                modifier = Modifier.weight(1.4f),
            )
            OutlinedTextField(
                value = sku,
                onValueChange = { sku = it.uppercase() },
                label = { Text("SKU (opcional)") },
                placeholder = { Text("ESZ-FRG-007") },
                singleLine = true,
                colors = esenzaFieldColors(accent),
                modifier = Modifier
                    .weight(1f)
                    .testTag("admin_add_sku_input"),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Precio ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = esenzaFieldColors(accent),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Etiqueta (ej. 50 ml)") },
                singleLine = true,
                colors = esenzaFieldColors(accent),
                modifier = Modifier.weight(1f),
            )
        }
        OutlinedTextField(
            value = exactMeasures,
            onValueChange = { exactMeasures = it },
            label = { Text("Medidas exactas (ej. 50 ml · 1.7 fl oz · 22% aceite)") },
            singleLine = true,
            colors = esenzaFieldColors(accent),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = inspiredBy,
            onValueChange = { inspiredBy = it },
            label = { Text("Referencia / Línea (opcional)") },
            singleLine = true,
            colors = esenzaFieldColors(accent),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Descripción detallada con especificaciones") },
            colors = esenzaFieldColors(accent),
            modifier = Modifier.fillMaxWidth(),
        )
        GoldGradientButton(
            text = "Publicar en catálogo",
            onClick = {
                viewModel.addCustomProduct(
                    name = name,
                    universe = universe,
                    categoryLabel = category,
                    description = description,
                    priceCop = price.toLongOrNull() ?: 0L,
                    badgeTag = "Nuevo",
                    imageUri = newProductPhotoUri,
                    exactMeasures = exactMeasures,
                    inspiredBy = inspiredBy,
                    sku = sku,
                )
                name = ""
                sku = ""
                price = ""
                category = ""
                inspiredBy = ""
                exactMeasures = ""
                description = ""
                newProductPhotoUri = ""
            },
            modifier = Modifier.fillMaxWidth(),
        )

        if (showEsenzaPresentationStudio && esenzaPresentations.isNotEmpty()) {
            AdminSectionTitle("ESENZA · Imágenes por presentación (ml)", accent)
            Text(
                text = "Sube una fotografía distinta para cada mililitraje (10, 30, 50 y 100 ml). Al seleccionar el tamaño en tienda cambiará la imagen.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGray,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardSurface)
                    .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                    .padding(12.dp)
                    .testTag("admin_esenza_presentation_studio"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                esenzaPresentations.forEach { frag ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = frag.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = OffWhite,
                            fontWeight = FontWeight.Bold,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            frag.sizes.forEachIndexed { idx, opt ->
                                Surface(
                                    onClick = { launchPhotoPicker("SIZE:${frag.id}:$idx") },
                                    shape = RoundedCornerShape(10.dp),
                                    color = ElevatedSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (opt.imageUri.isNotBlank()) accent else Color.White.copy(alpha = 0.12f),
                                    ),
                                    modifier = Modifier.testTag("admin_pres_${frag.id}_$idx"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(ObsidianBg),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (opt.imageUri.isNotBlank()) {
                                                ProductArtwork(
                                                    product = frag,
                                                    overrideImageUri = opt.imageUri,
                                                    modifier = Modifier.size(28.dp),
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.AddAPhoto,
                                                    contentDescription = "Subir imagen ${opt.label}",
                                                    tint = accent,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = opt.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = OffWhite,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                text = if (opt.imageUri.isNotBlank()) "Cambiar" else "Subir foto",
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                                color = if (opt.imageUri.isNotBlank()) accent else MutedGray,
                                            )
                                        }
                                        if (opt.imageUri.isNotBlank()) {
                                            IconButton(
                                                onClick = {
                                                    viewModel.updateProductPresentationPhoto(frag.id, idx, "")
                                                },
                                                modifier = Modifier.size(26.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Quitar foto ${opt.label}",
                                                    tint = DangerCoral,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                    }
                }
            }
        }

        AdminSectionTitle("Editar, borrar, fotos y disponibilidad", accent)
        OutlinedTextField(
            value = adminSearch,
            onValueChange = { adminSearch = it },
            placeholder = { Text("Filtrar por nombre, SKU o medidas...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = accent) },
            singleLine = true,
            colors = esenzaFieldColors(accent),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_inventory_search_input"),
        )
        filteredAdminProducts.forEach { prod ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardSurface)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .clickable { launchPhotoPicker("MAIN:${prod.id}") },
                ) {
                    ProductArtwork(product = prod, modifier = Modifier.size(44.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = prod.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OffWhite,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${prod.sku.ifBlank { prod.id.uppercase() }} · ${prod.universe.labelEs} · ${CurrencyFormatter.formatCop(prod.minPriceCop)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("admin_item_meta_${prod.id}"),
                    )
                    if (prod.exactMeasures.isNotBlank()) {
                        Text(
                            text = prod.exactMeasures,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = accent.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                IconButton(
                    onClick = { launchPhotoPicker("MAIN:${prod.id}") },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("admin_photo_${prod.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Default.AddAPhoto,
                        contentDescription = "Subir foto para ${prod.name}",
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }

                if (prod.imageUri.isNotBlank()) {
                    IconButton(
                        onClick = { viewModel.updateProductPhoto(prod.id, "") },
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.HideImage,
                            contentDescription = "Restaurar ilustración",
                            tint = MutedGray,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                IconButton(
                    onClick = {
                        editingProduct = prod
                        editingDraftPhotoUri = prod.imageUri
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("admin_edit_${prod.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar ${prod.name}",
                        tint = OffWhite,
                        modifier = Modifier.size(18.dp),
                    )
                }

                IconButton(
                    onClick = { viewModel.deleteProduct(prod.id) },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("admin_delete_${prod.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Eliminar ${prod.name}",
                        tint = DangerCoral,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Switch(
                    checked = prod.isAvailable,
                    onCheckedChange = { viewModel.toggleProductAvailability(prod) },
                    colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = accent),
                )
            }
        }
    }
}

@Composable
private fun AdminEditProductDialog(
    product: Product,
    draftPhotoUri: String,
    accent: Color,
    onPickPhoto: () -> Unit,
    onClearPhoto: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit,
) {
    var name by remember(product.id) { mutableStateOf(product.name) }
    var sku by remember(product.id) { mutableStateOf(product.sku) }
    var universe by remember(product.id) { mutableStateOf(product.universe) }
    var categoryLabel by remember(product.id) { mutableStateOf(product.categoryLabel) }
    var inspiredBy by remember(product.id) { mutableStateOf(product.inspiredBy) }
    var exactMeasures by remember(product.id) { mutableStateOf(product.exactMeasures) }
    var basePrice by remember(product.id) { mutableStateOf(product.basePriceCop.toString()) }
    var badgeTag by remember(product.id) { mutableStateOf(product.badgeTag) }
    var description by remember(product.id) { mutableStateOf(product.description) }
    var highlightsText by remember(product.id) { mutableStateOf(product.highlights.joinToString(", ")) }
    var sizesList by remember(product.id) { mutableStateOf(product.sizes) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ObsidianBg,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp)
                .testTag("admin_edit_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Editar producto",
                        style = MaterialTheme.typography.titleLarge,
                        color = OffWhite,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = MutedGray)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardSurface)
                        .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onPickPhoto)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElevatedSurface),
                    ) {
                        ProductArtwork(
                            product = product.copy(imageUri = draftPhotoUri),
                            modifier = Modifier.size(50.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (draftPhotoUri.isNotBlank()) "Imagen asignada" else "Sin imagen subida",
                            style = MaterialTheme.typography.labelLarge,
                            color = OffWhite,
                        )
                        Text(
                            text = "Toca para subir desde multimedia",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                        )
                    }
                    if (draftPhotoUri.isNotBlank()) {
                        IconButton(onClick = onClearPhoto) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Quitar foto", tint = DangerCoral)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ProductUniverse.entries.forEach { u ->
                        val selected = u == universe
                        Surface(
                            onClick = { universe = u },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) accent.copy(alpha = 0.22f) else ElevatedSurface,
                            border = BorderStroke(1.dp, if (selected) accent else Color.White.copy(alpha = 0.1f)),
                        ) {
                            Text(
                                text = u.labelEs,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) accent else SoftWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre") },
                        singleLine = true,
                        colors = esenzaFieldColors(accent),
                        modifier = Modifier
                            .weight(1.35f)
                            .testTag("admin_edit_name_input"),
                    )
                    OutlinedTextField(
                        value = sku,
                        onValueChange = { sku = it.uppercase() },
                        label = { Text("Código SKU") },
                        singleLine = true,
                        colors = esenzaFieldColors(accent),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_edit_sku_input"),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = basePrice,
                        onValueChange = { basePrice = it },
                        label = { Text("Precio base ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = esenzaFieldColors(accent),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = badgeTag,
                        onValueChange = { badgeTag = it },
                        label = { Text("Badge") },
                        singleLine = true,
                        colors = esenzaFieldColors(accent),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = categoryLabel,
                        onValueChange = { categoryLabel = it },
                        label = { Text("Categoría") },
                        singleLine = true,
                        colors = esenzaFieldColors(accent),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = inspiredBy,
                        onValueChange = { inspiredBy = it },
                        label = { Text("Referencia / Línea") },
                        singleLine = true,
                        colors = esenzaFieldColors(accent),
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = exactMeasures,
                    onValueChange = { exactMeasures = it },
                    label = { Text("Medidas exactas") },
                    colors = esenzaFieldColors(accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_edit_measures_input"),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción completa") },
                    colors = esenzaFieldColors(accent),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = highlightsText,
                    onValueChange = { highlightsText = it },
                    label = { Text("Beneficios (separados por coma)") },
                    colors = esenzaFieldColors(accent),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Presentaciones / tamaños (${sizesList.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                    )
                    TextButton(
                        onClick = {
                            sizesList = sizesList + ProductSizeOption(
                                value = (sizesList.size + 1) * 10,
                                label = "Nuevo",
                                priceCop = basePrice.toLongOrNull() ?: product.basePriceCop,
                            )
                        },
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Añadir", color = accent)
                    }
                }

                sizesList.forEachIndexed { idx, opt ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = opt.label,
                            onValueChange = { updatedLabel ->
                                val digits = Regex("""\d+""").find(updatedLabel)?.value?.toIntOrNull()
                                sizesList = sizesList.mapIndexed { i, item ->
                                    if (i == idx) item.copy(label = updatedLabel, value = digits ?: item.value)
                                    else item
                                }
                            },
                            label = { Text("Medida") },
                            singleLine = true,
                            colors = esenzaFieldColors(accent),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = opt.priceCop.toString(),
                            onValueChange = { updatedPrice ->
                                val parsed = updatedPrice.toLongOrNull() ?: itemPriceOrZero(opt.priceCop)
                                sizesList = sizesList.mapIndexed { i, item ->
                                    if (i == idx) item.copy(priceCop = parsed) else item
                                }
                            },
                            label = { Text("Precio ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = esenzaFieldColors(accent),
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                sizesList = sizesList.filterIndexed { i, _ -> i != idx }
                            },
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Quitar tamaño", tint = DangerCoral)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Text("Cancelar", color = MutedGray)
                    }
                    GoldGradientButton(
                        text = "Guardar cambios",
                        onClick = {
                            val parsedPrice = basePrice.toLongOrNull() ?: product.basePriceCop
                            onSave(
                                product.copy(
                                    name = name.trim().ifBlank { product.name },
                                    sku = sku.trim().uppercase(),
                                    universe = universe,
                                    categoryLabel = categoryLabel.trim().ifBlank { universe.labelEs.uppercase() },
                                    inspiredBy = inspiredBy.trim(),
                                    exactMeasures = exactMeasures.trim(),
                                    basePriceCop = parsedPrice.coerceAtLeast(1L),
                                    badgeTag = badgeTag.trim(),
                                    description = description.trim().ifBlank { product.description },
                                    highlights = highlightsText.split(",").map { it.trim() }.filter { it.isNotBlank() },
                                    sizes = sizesList,
                                    imageUri = draftPhotoUri,
                                )
                            )
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("admin_edit_save_button"),
                    )
                }
            }
        }
    }
}

private fun itemPriceOrZero(fallback: Long): Long = fallback.coerceAtLeast(0L)

@Composable
private fun AdminFinanceTab(
    state: EsenzaUiState,
    viewModel: EsenzaViewModel,
    accent: Color,
) {
    val fin = state.financeSummary
    val context = LocalContext.current
    var concept by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Inventario") }
    val categories = remember { listOf("Inventario", "Publicidad", "Envíos", "Arriendo", "Otros") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${state.activeAdminCompanyProfile.publicName} · Últimos 14 días",
                style = MaterialTheme.typography.bodySmall,
                color = MutedGray,
                modifier = Modifier.testTag("admin_finance_scope_label"),
            )
            Surface(
                onClick = {
                    val report = buildString {
                        append("Reporte financiero ${state.activeAdminCompanyProfile.publicName}:\n")
                        append("Ingresos: ${CurrencyFormatter.formatCop(fin.totalIncomeCop)}\n")
                        append("Egresos: ${CurrencyFormatter.formatCop(fin.totalExpenseCop)}\n")
                        append("Utilidad neta: ${CurrencyFormatter.formatCop(fin.netProfitCop)}\n")
                        append("Margen: ${String.format("%.1f%%", fin.marginPercent)}\n")
                        append("Pedidos: ${fin.totalOrdersCount}")
                    }
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, report)
                    }
                    runCatching { context.startActivity(Intent.createChooser(shareIntent, "Compartir reporte")) }
                },
                shape = RoundedCornerShape(99.dp),
                color = accent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
                    Text("Compartir", style = MaterialTheme.typography.labelSmall, color = accent)
                }
            }
        }

        // 2x3 KPI grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiCard("Ingresos", CurrencyFormatter.formatCop(fin.totalIncomeCop), accent, Modifier.weight(1f))
                KpiCard("Egresos", CurrencyFormatter.formatCop(fin.totalExpenseCop), OffWhite, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiCard(
                    "Utilidad neta",
                    CurrencyFormatter.formatCop(fin.netProfitCop),
                    if (fin.netProfitCop >= 0) accent else DangerCoral,
                    Modifier.weight(1f),
                )
                KpiCard(
                    "Margen",
                    String.format("%.1f%%", fin.marginPercent),
                    if (fin.marginPercent >= 0f) SuccessEmerald else DangerCoral,
                    Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiCard("Pedidos", fin.totalOrdersCount.toString(), OffWhite, Modifier.weight(1f))
                KpiCard("Ticket promedio", CurrencyFormatter.formatCop(fin.averageTicketCop), accent, Modifier.weight(1f))
            }
        }

        FinanceDualBarChart(points = fin.chartPoints)

        SalesBySkuMonthlyChart(trends = fin.skuMonthlyTrends)

        AdminSectionTitle("Egresos registrados (${state.adminScopedExpenses.size})", accent)
        if (state.adminScopedExpenses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardSurface)
                    .padding(14.dp),
            ) {
                Text(
                    text = "Aún no hay egresos registrados para ${state.activeAdminCompanyProfile.publicName}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                )
            }
        } else {
            state.adminScopedExpenses.forEach { expense ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardSurface)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(expense.concept, style = MaterialTheme.typography.bodyMedium, color = OffWhite)
                        Text(expense.category, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                    }
                    Text(
                        text = CurrencyFormatter.formatCop(expense.amountCop),
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                    )
                    IconButton(onClick = { viewModel.deleteExpense(expense.id) }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar egreso", tint = DangerCoral, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        AdminSectionTitle("Registrar egreso", accent)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            categories.forEach { cat ->
                val selected = cat == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) accent.copy(alpha = 0.2f) else ElevatedSurface)
                        .border(1.dp, if (selected) accent else Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .clickable { category = cat }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(cat, style = MaterialTheme.typography.bodySmall, color = if (selected) accent else SoftWhite)
                }
            }
        }

        OutlinedTextField(
            value = concept,
            onValueChange = { concept = it },
            label = { Text("Concepto") },
            placeholder = { Text("Ej: Compra de envases") },
            singleLine = true,
            colors = esenzaFieldColors(accent),
            modifier = Modifier.fillMaxWidth().testTag("expense_concept_input"),
        )
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Monto ($)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = esenzaFieldColors(accent),
            modifier = Modifier.fillMaxWidth().testTag("expense_amount_input"),
        )
        GoldGradientButton(
            text = "Registrar egreso (${state.adminSelectedCompany.shortLabel})",
            onClick = {
                viewModel.addExpense(concept, category, amount.toLongOrNull() ?: 0L)
                concept = ""
                amount = ""
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("expense_submit_button"),
        )
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val borderSubtle = LocalEsenzaAccent.current.borderSubtle
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CardSurface)
            .border(1.dp, borderSubtle, RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = MutedGray,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontFamily = PlayfairDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = valueColor,
        )
    }
}

@Composable
private fun AdminSectionTitle(title: String, accent: Color) {
    Column(modifier = Modifier.padding(top = 4.dp)) {
        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = accent,
        )
    }
}
