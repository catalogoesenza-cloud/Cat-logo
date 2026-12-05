package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.HideImage
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.local.ProductPhotoStorage
import com.example.data.model.CompanyAdminProfile
import com.example.data.model.CurrencyFormatter
import com.example.data.model.EcosystemCompany
import com.example.data.model.EcosystemCompanyMetrics
import com.example.data.model.ProductUniverse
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp)
            .padding(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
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
                Column {
                    Text(
                        text = "MODO ADMINISTRACIÓN",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                    Text(
                        text = "Panel de control",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OffWhite,
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onGoToFragranceCatalog,
                    shape = RoundedCornerShape(99.dp),
                    color = accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("admin_to_catalog_button"),
                ) {
                    Text(
                        text = "Ver fragancias",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
                if (state.isAdminUnlocked) {
                    IconButton(
                        onClick = onLockAndExit,
                        modifier = Modifier.testTag("admin_close_button"),
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = "Bloquear y salir", tint = MutedGray)
                    }
                }
            }
        }

        if (!state.isAdminUnlocked) {
            AdminPinLockSection(
                errorMessage = state.adminPinError,
                accent = accent,
                onSubmitPin = { viewModel.verifyAdminPin(it) },
            )
        } else {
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
    var price by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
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
    var pickingTargetProductId by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val targetId = pickingTargetProductId
        pickingTargetProductId = null
        if (uri != null) {
            scope.launch {
                val saved = ProductPhotoStorage.savePickedPhoto(context, uri)
                if (saved != null) {
                    if (targetId == null) {
                        newProductPhotoUri = saved
                    } else {
                        viewModel.updateProductPhoto(targetId, saved)
                    }
                } else {
                    viewModel.showToast("No se pudo cargar la foto seleccionada")
                }
            }
        }
    }

    var adminSearch by remember { mutableStateOf("") }
    val scopedProducts = state.adminScopedProducts
    val filteredAdminProducts = remember(scopedProducts, adminSearch) {
        val q = adminSearch.trim()
        if (q.isEmpty()) scopedProducts
        else scopedProducts.filter {
            it.name.contains(q, ignoreCase = true) || it.universe.labelEs.contains(q, ignoreCase = true)
        }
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
                .clickable {
                    pickingTargetProductId = null
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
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
                    AsyncImage(
                        model = ImageRequest.Builder(context).data(newProductPhotoUri).crossfade(true).build(),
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
                    text = if (newProductPhotoUri.isNotBlank()) "Foto lista desde dispositivo" else "Subir foto desde dispositivo",
                    style = MaterialTheme.typography.labelLarge,
                    color = OffWhite,
                )
                Text(
                    text = if (newProductPhotoUri.isNotBlank()) "Toca para cambiar la imagen" else "Selecciona una imagen de tu galería",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray,
                )
            }
            if (newProductPhotoUri.isNotBlank()) {
                IconButton(
                    onClick = { newProductPhotoUri = "" },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Quitar foto", tint = DangerCoral, modifier = Modifier.size(18.dp))
                }
            } else {
                Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre del producto") },
            singleLine = true,
            colors = esenzaFieldColors(accent),
            modifier = Modifier.fillMaxWidth(),
        )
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
            value = description,
            onValueChange = { description = it },
            label = { Text("Descripción corta") },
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
                )
                name = ""
                price = ""
                category = ""
                description = ""
                newProductPhotoUri = ""
            },
            modifier = Modifier.fillMaxWidth(),
        )

        AdminSectionTitle("Fotos y disponibilidad en tienda", accent)
        OutlinedTextField(
            value = adminSearch,
            onValueChange = { adminSearch = it },
            placeholder = { Text("Filtrar inventario...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = accent) },
            singleLine = true,
            colors = esenzaFieldColors(accent),
            modifier = Modifier.fillMaxWidth(),
        )
        filteredAdminProducts.forEach { prod ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardSurface)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .clickable {
                            pickingTargetProductId = prod.id
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                ) {
                    ProductArtwork(product = prod, modifier = Modifier.size(44.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(prod.name, style = MaterialTheme.typography.bodyMedium, color = OffWhite, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${prod.universe.labelEs} · ${CurrencyFormatter.formatCop(prod.minPriceCop)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray,
                    )
                }

                IconButton(
                    onClick = {
                        pickingTargetProductId = prod.id
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .size(38.dp)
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
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.HideImage,
                            contentDescription = "Restaurar ilustración",
                            tint = MutedGray,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                if (prod.id.startsWith("custom_")) {
                    IconButton(onClick = { viewModel.deleteCustomProduct(prod.id) }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar producto", tint = DangerCoral, modifier = Modifier.size(18.dp))
                    }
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
