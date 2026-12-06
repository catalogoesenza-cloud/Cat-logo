package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CompanyAdminProfile
import com.example.data.model.CurrencyFormatter
import com.example.data.model.EcosystemCompany
import com.example.data.model.MetaPartnerCompany
import com.example.data.model.Product
import com.example.data.model.ProductUniverse
import com.example.data.model.StoreConfig
import com.example.ui.state.CountdownParts
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.LocalEsenzaAccent
import com.example.ui.theme.MutedGray
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SoftWhite

@Composable
fun DrakoLogoBadge(
    size: Dp = 38.dp,
    cornerRadius: Dp = 10.dp,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color.Black)
            .border(1.dp, accent.copy(alpha = 0.58f), RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.drako_logo),
            contentDescription = "Logo DRAKO Suplementos",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        )
    }
}

@Composable
fun WidaxGroupLogoBadge(
    width: Dp = 68.dp,
    height: Dp = 44.dp,
    cornerRadius: Dp = 10.dp,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color.Black)
            .border(1.dp, accent.copy(alpha = 0.58f), RoundedCornerShape(cornerRadius))
            .padding(3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.widax_group_logo),
            contentDescription = "WIDAX GROUP — Innovación, Rendimiento, Estilo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape((cornerRadius - 2.dp).coerceAtLeast(4.dp))),
        )
    }
}

@Composable
fun TopBusinessBackdrop(
    company: EcosystemCompany,
    modifier: Modifier = Modifier,
) {
    val isDrako = company == EcosystemCompany.DRAKO
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
            .testTag("top_business_backdrop_${company.name.lowercase()}"),
    ) {
        Crossfade(
            targetState = isDrako,
            animationSpec = tween(durationMillis = 320),
            label = "topBusinessBackdropLogo",
        ) { drakoActive ->
            Image(
                painter = painterResource(
                    id = if (drakoActive) R.drawable.drako_logo else R.drawable.widax_group_logo
                ),
                contentDescription = null,
                contentScale = if (drakoActive) ContentScale.Crop else ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .alpha(if (drakoActive) 0.22f else 0.18f),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.25f),
                            ObsidianBg.copy(alpha = 0.72f),
                            ObsidianBg,
                        )
                    )
                ),
        )
    }
}

@Composable
fun WidaxCommunityBanner(
    communityUrl: String,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    val borderSubtle = LocalEsenzaAccent.current.borderSubtle
    val context = LocalContext.current

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0A0907),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.52f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("widax_community_card"),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF060606), Color(0xFF14110B), Color(0xFF080808))
                    )
                )
                .padding(if (compact) 14.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black)
                    .border(1.dp, borderSubtle, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = if (compact) 8.dp else 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.widax_group_logo),
                    contentDescription = "WIDAX GROUP — Innovación, Rendimiento, Estilo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (compact) 96.dp else 138.dp),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "COMUNIDAD OFICIAL · WIDAX GROUP",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                    color = accent,
                )
                Text(
                    text = "Únete a nuestra comunidad en WhatsApp",
                    style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall,
                    color = OffWhite,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "INNOVACIÓN. RENDIMIENTO. ESTILO. · Construyendo marcas que transforman estilos de vida.",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = accent.copy(alpha = 0.92f),
                )
                Text(
                    text = "Entérate primero de lanzamientos DRAKO × ESENZA, promociones exclusivas, rutinas y asesoría directa.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftWhite,
                )
            }

            GoldGradientButton(
                text = "Unirme al grupo WhatsApp",
                compact = compact,
                onClick = {
                    val target = communityUrl.ifBlank { "https://chat.whatsapp.com/GJXtfCdPu64JNj3c9ggRyM" }
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("widax_community_join_button"),
            )
        }
    }
}

@Composable
fun WidaxMetaCompaniesHub(
    products: List<Product>,
    contactPhone: String,
    ecosystemProfiles: Map<EcosystemCompany, CompanyAdminProfile> = emptyMap(),
    onSelectUniverse: (ProductUniverse) -> Unit,
    onOpenTraining: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    val borderSubtle = LocalEsenzaAccent.current.borderSubtle
    val context = LocalContext.current

    val supCount = products.count { it.universe == ProductUniverse.SUPPLEMENT }
    val fragCount = products.count { it.universe == ProductUniverse.FRAGRANCE }
    val trnCount = products.count { it.universe == ProductUniverse.TRAINING }

    val drakoProfile = ecosystemProfiles[EcosystemCompany.DRAKO] ?: CompanyAdminProfile(EcosystemCompany.DRAKO)
    val esenzaProfile = ecosystemProfiles[EcosystemCompany.ESENZA] ?: CompanyAdminProfile(EcosystemCompany.ESENZA)
    val widaxPerfProfile = ecosystemProfiles[EcosystemCompany.WIDAX_PERFORMANCE]
        ?: CompanyAdminProfile(EcosystemCompany.WIDAX_PERFORMANCE)

    val partners = remember(supCount, fragCount, trnCount, drakoProfile, esenzaProfile, widaxPerfProfile) {
        listOf(
            MetaPartnerCompany(
                id = "drako",
                name = drakoProfile.publicName,
                division = drakoProfile.division,
                tagline = drakoProfile.slogan,
                universe = ProductUniverse.SUPPLEMENT,
                badge = "$supCount productos",
            ),
            MetaPartnerCompany(
                id = "esenza",
                name = esenzaProfile.publicName,
                division = esenzaProfile.division,
                tagline = esenzaProfile.slogan,
                universe = ProductUniverse.FRAGRANCE,
                badge = "$fragCount esencias",
            ),
            MetaPartnerCompany(
                id = "widax_perf",
                name = widaxPerfProfile.publicName,
                division = widaxPerfProfile.division,
                tagline = widaxPerfProfile.slogan,
                universe = ProductUniverse.TRAINING,
                badge = "$trnCount planes",
            ),
        )
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0A0907),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("widax_meta_hub"),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF090807), Color(0xFF14110C), Color(0xFF080808))
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                WidaxGroupLogoBadge(width = 72.dp, height = 46.dp, cornerRadius = 10.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ECOSISTEMA MULTI-EMPRESA",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                        color = accent,
                    )
                    Text(
                        text = "Empresas unidas en WIDAX Meta",
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            partners.forEach { partner ->
                Surface(
                    onClick = {
                        when (partner.universe) {
                            ProductUniverse.TRAINING -> onOpenTraining()
                            ProductUniverse.SUPPLEMENT -> onSelectUniverse(ProductUniverse.SUPPLEMENT)
                            ProductUniverse.FRAGRANCE -> onSelectUniverse(ProductUniverse.FRAGRANCE)
                            null -> onSelectUniverse(ProductUniverse.SUPPLEMENT)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("meta_partner_${partner.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = partner.division.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp),
                                    color = accent,
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(accent.copy(alpha = 0.14f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = partner.badge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = accent,
                                    )
                                }
                            }
                            Text(
                                text = partner.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = OffWhite,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = partner.tagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGray,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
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

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF060606),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "ALIANZA EMPRESARIAL WIDAX",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = accent,
                    )
                    Text(
                        text = "¿Tienes una empresa y quieres unirla al ecosistema Meta?",
                        style = MaterialTheme.typography.titleSmall,
                        color = OffWhite,
                    )
                    GoldGradientButton(
                        text = "Sumar mi empresa",
                        compact = true,
                        onClick = {
                            val cleanPhone = contactPhone.filter { it.isDigit() }.ifBlank { "573216555106" }
                            val msg = Uri.encode("Hola WIDAX GROUP, quiero integrar mi empresa al ecosistema Meta WIDAX.")
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$cleanPhone?text=$msg"))
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("widax_alliance_button"),
                    )
                }
            }
        }
    }
}

@Composable
fun WidaxCrestMedallion(
    width: Dp = 86.dp,
    height: Dp = 56.dp,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.22f),
                        Color(0xFF0A0907),
                        Color(0xFF030303),
                    )
                )
            )
            .border(1.2.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
            .padding(4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.widax_group_logo),
            contentDescription = "WIDAX GROUP — Innovación, Rendimiento, Estilo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black)
                .fillMaxWidth(),
        )
    }
}

@Composable
fun DrakoCrestMedallion(
    modifier: Modifier = Modifier,
) {
    WidaxCrestMedallion(modifier = modifier)
}

@Composable
fun EsenzaBrandLogo(
    brandName: String,
    modifier: Modifier = Modifier,
    subtitle: String = "ALTA PERFUMERÍA & RENDIMIENTO",
    useDrakoEmblem: Boolean = false,
) {
    val accent = LocalEsenzaAccent.current.accent
    val clean = brandName.trim().ifEmpty { "ESENZA" }.uppercase()
    val annotated = remember(clean, accent) {
        buildAnnotatedString {
            if (clean.length >= 3) {
                append(clean.dropLast(2))
                withStyle(SpanStyle(color = accent)) {
                    append(clean[clean.length - 2])
                }
                append(clean.last())
            } else {
                append(clean)
            }
        }
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        modifier = modifier,
    ) {
        if (useDrakoEmblem) {
            DrakoLogoBadge(size = 38.dp, cornerRadius = 8.dp)
        } else {
            WidaxGroupLogoBadge(width = 48.dp, height = 32.dp, cornerRadius = 8.dp)
        }
        Column {
            Text(
                text = annotated,
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                letterSpacing = 4.sp,
                color = OffWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, letterSpacing = 1.sp),
                color = MutedGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun GoldGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
) {
    val accent = LocalEsenzaAccent.current.accent
    val accentLight = LocalEsenzaAccent.current.accentLight
    val shape = RoundedCornerShape(if (compact) 10.dp else 99.dp)

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = ObsidianBg,
            disabledContainerColor = ElevatedSurface,
            disabledContentColor = MutedGray,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(
                if (enabled) {
                    Brush.linearGradient(listOf(accent, accentLight))
                } else {
                    Brush.linearGradient(listOf(ElevatedSurface, ElevatedSurface))
                }
            ),
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = if (compact) 11.sp else 12.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = if (compact) 14.dp else 24.dp, vertical = 12.dp),
        )
    }
}

@Composable
fun HeroSection(
    config: StoreConfig,
    onExploreFragrances: () -> Unit,
    onExploreTraining: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    val accentLight = LocalEsenzaAccent.current.accentLight
    val borderSubtle = LocalEsenzaAccent.current.borderSubtle

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.18f),
                        Color(0xFF0E0C08),
                        ObsidianBg,
                    ),
                )
            ),
    ) {
        TopBusinessBackdrop(
            company = EcosystemCompany.ALL,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                WidaxCrestMedallion(width = 80.dp, height = 52.dp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .border(1.dp, borderSubtle, RoundedCornerShape(99.dp))
                        .background(accent.copy(alpha = 0.08f))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "WIDAX GROUP · BOUTIQUE EXCLUSIVA",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = accent,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val headline = remember(accent) {
                buildAnnotatedString {
                    append("Esencia, fuerza\ny ")
                    withStyle(SpanStyle(color = accent, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Normal)) {
                        append("rendimiento")
                    }
                    append(".")
                }
            }
            Text(
                text = headline,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 25.sp,
                    lineHeight = 29.sp,
                ),
                color = OffWhite,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = config.heroText,
                style = MaterialTheme.typography.bodySmall,
                color = SoftWhite,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GoldGradientButton(
                    text = "Explorar catálogo",
                    onClick = onExploreFragrances,
                    modifier = Modifier.testTag("hero_explore_button"),
                )
                Surface(
                    onClick = onExploreTraining,
                    shape = RoundedCornerShape(99.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, borderSubtle),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hero_training_button"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = "MI PLAN",
                            style = MaterialTheme.typography.labelLarge,
                            color = accentLight,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                listOf("Catálogo libre", "Pago contra entrega", "Inicia sesión al pedir").forEach { tag ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(CardSurface.copy(alpha = 0.72f))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(99.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = SoftWhite,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrustStrip(
    onOpenCommunity: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    val borderSubtle = LocalEsenzaAccent.current.borderSubtle

    val items = remember {
        listOf(
            Triple(Icons.Default.LocalShipping, "Envío a Colombia", "Despacho en 24 horas"),
            Triple(Icons.Default.Security, "Compra segura", "Pago contra entrega"),
            Triple(Icons.Default.Verified, "Calidad garantizada", "Productos premium"),
            Triple(Icons.Default.SupportAgent, "Comunidad WIDAX", "Unirme en WhatsApp"),
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0B0B0B))
            .border(width = 1.dp, color = borderSubtle.copy(alpha = 0.25f))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        for (rowIdx in 0..1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (colIdx in 0..1) {
                    val idx = rowIdx * 2 + colIdx
                    val (icon, title, sub) = items[idx]
                    TrustTile(
                        icon = icon,
                        title = title,
                        subtitle = sub,
                        accent = accent,
                        onClick = if (idx == 3) onOpenCommunity else null,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun TrustTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val baseMod = modifier
        .clip(RoundedCornerShape(10.dp))
        .background(CardSurface.copy(alpha = 0.65f))
    val clickMod = if (onClick != null) baseMod.clickable(onClick = onClick) else baseMod

    Row(
        modifier = clickMod.padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp),
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = OffWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MutedGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun OfferCountdownBanner(
    config: StoreConfig,
    countdown: CountdownParts,
    onShopOffer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    AnimatedVisibility(visible = config.showOffer) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0E0A00), Color(0xFF1C1504), Color(0xFF0E0A00))
                    )
                )
                .border(1.dp, accent.copy(alpha = 0.65f))
                .clickable(onClick = onShopOffer)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val offerTitle = remember(config.discountPercent, accent) {
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = accent, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Normal)) {
                                append("Oferta especial ")
                            }
                            append("— ${config.discountPercent}% OFF")
                        }
                    }
                    Text(
                        text = offerTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = OffWhite,
                    )
                    Text(
                        text = "En toda la línea de fragancias exclusivas · Código ESENZA20",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftWhite,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CountdownCell(value = countdown.days, label = "Días", accent = accent, modifier = Modifier.weight(1f))
                CountdownCell(value = countdown.hours, label = "Horas", accent = accent, modifier = Modifier.weight(1f))
                CountdownCell(value = countdown.minutes, label = "Mins", accent = accent, modifier = Modifier.weight(1f))
                CountdownCell(value = countdown.seconds, label = "Segs", accent = accent, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CountdownCell(
    value: Int,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianBg.copy(alpha = 0.72f))
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value.toString().padStart(2, '0'),
            fontFamily = PlayfairDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = accent,
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = MutedGray,
        )
    }
}

@Composable
fun SectionHeader(
    titleLeading: String,
    titleAccent: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val annotated = remember(titleLeading, titleAccent, accent) {
            buildAnnotatedString {
                append(titleLeading)
                append(" ")
                withStyle(SpanStyle(color = accent, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Normal)) {
                    append(titleAccent)
                }
            }
        }
        Text(
            text = annotated,
            style = MaterialTheme.typography.headlineLarge,
            color = OffWhite,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(2.dp)
                .background(accent)
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedGray,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    onOpenDetail: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: (variantLabel: String, priceCop: Long) -> Unit,
    isCompared: Boolean = false,
    onToggleCompare: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val accent = LocalEsenzaAccent.current.accent
    val borderSubtle = LocalEsenzaAccent.current.borderSubtle
    var selectedSizeIdx by remember(product.id) { mutableIntStateOf(0) }
    val activeOption = product.sizes.getOrNull(selectedSizeIdx)

    Surface(
        onClick = onOpenDetail,
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, if (isCompared) accent else borderSubtle),
        modifier = modifier.testTag("product_card_${product.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.28f),
            ) {
                ProductArtwork(
                    product = product,
                    overrideImageUri = activeOption?.imageUri.orEmpty(),
                    modifier = Modifier.matchParentSize(),
                )

                // Soft bottom vignette blending artwork into card surface
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    CardSurface.copy(alpha = 0.78f),
                                )
                            )
                        )
                )

                if (product.badgeTag.isNotBlank() || !product.isAvailable) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (product.isAvailable) accent else MutedGray)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = if (product.isAvailable) product.badgeTag.uppercase() else "AGOTADO",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp),
                            color = ObsidianBg,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Frosted rating pill in artwork corner
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(ObsidianBg.copy(alpha = 0.78f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(99.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = "${product.rating}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = OffWhite,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "(${product.reviewCount})",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = MutedGray,
                    )
                }

                WidaxGroupLogoBadge(
                    width = 38.dp,
                    height = 24.dp,
                    cornerRadius = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                )

                val heartScale by animateFloatAsState(
                    targetValue = if (product.isFavorite) 1.15f else 1.0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "heart_scale",
                )
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (product.isFavorite) ObsidianBg.copy(alpha = 0.78f) else ObsidianBg.copy(alpha = 0.48f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (product.isFavorite) accent.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.14f),
                            shape = CircleShape,
                        )
                        .minimumInteractiveComponentSize()
                        .testTag("fav_btn_${product.id}"),
                ) {
                    Icon(
                        imageVector = if (product.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (product.isFavorite) "Quitar de wishlist" else "Guardar en wishlist",
                        tint = if (product.isFavorite) accent else SoftWhite,
                        modifier = Modifier.scale(heartScale),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "${product.companyName.uppercase()} · ${product.categoryLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.2.sp),
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = OffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = product.inspiredBy.ifBlank { product.description },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontStyle = if (product.inspiredBy.isNotBlank()) FontStyle.Italic else FontStyle.Normal,
                    ),
                    color = MutedGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (product.exactMeasures.isNotBlank()) {
                    Text(
                        text = product.exactMeasures,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.2.sp),
                        color = SoftWhite.copy(alpha = 0.88f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 1.dp),
                    )
                }

                val displayPrice = activeOption?.priceCop ?: product.basePriceCop
                val pricePrefix = if (product.sizes.isNotEmpty() && selectedSizeIdx == 0) "Desde " else ""
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    Text(
                        text = pricePrefix + CurrencyFormatter.formatCop(displayPrice),
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (product.isDiscounted && product.isAvailable) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(accent.copy(alpha = 0.16f))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "OFERTA",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.6.sp),
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                    }
                }

                if (product.sizes.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        product.sizes.forEachIndexed { idx, opt ->
                            val selected = idx == selectedSizeIdx
                            Surface(
                                onClick = { selectedSizeIdx = idx },
                                shape = RoundedCornerShape(7.dp),
                                color = if (selected) accent.copy(alpha = 0.22f) else ElevatedSurface,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) accent else Color.White.copy(alpha = 0.1f),
                                ),
                            ) {
                                Text(
                                    text = opt.label,
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.3.sp),
                                    color = if (selected) accent else SoftWhite,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }

                val variantLabel = activeOption?.label ?: when (product.universe) {
                    ProductUniverse.SUPPLEMENT -> product.categoryLabel.substringBefore(" ·")
                    ProductUniverse.TRAINING -> "Programa"
                    ProductUniverse.FRAGRANCE -> "Estándar"
                }

                if (onToggleCompare != null) {
                    Surface(
                        onClick = onToggleCompare,
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCompared) accent.copy(alpha = 0.22f) else ElevatedSurface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isCompared) accent else borderSubtle,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("compare_btn_${product.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (isCompared) Icons.Default.Check else Icons.AutoMirrored.Filled.CompareArrows,
                                contentDescription = if (isCompared) "Quitar de comparativa" else "Comparar producto",
                                tint = if (isCompared) accent else SoftWhite,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isCompared) "Comparando" else "Comparar",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                color = if (isCompared) accent else SoftWhite,
                                fontWeight = if (isCompared) FontWeight.Bold else FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                GoldGradientButton(
                    text = if (product.isAvailable) "Añadir" else "Agotado",
                    enabled = product.isAvailable,
                    compact = true,
                    onClick = { onAddToCart(variantLabel, displayPrice) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_cart_${product.id}"),
                )
            }
        }
    }
}
