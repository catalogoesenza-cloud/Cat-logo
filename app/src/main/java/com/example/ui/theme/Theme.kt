package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class EsenzaAccentColors(
    val accent: Color = GoldPrimary,
    val accentLight: Color = GoldLight,
    val borderSubtle: Color = GoldPrimary.copy(alpha = 0.26f),
)

val LocalEsenzaAccent = staticCompositionLocalOf { EsenzaAccentColors() }

val EsenzaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun EsenzaTheme(
    accentHex: String = "#C9A961",
    content: @Composable () -> Unit,
) {
    val targetAccent = parseHexColor(accentHex, GoldPrimary)
    val accent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "esenzaThemeAccent",
    )
    val accentLight = mixAccentLight(accent, 0.42f)
    val borderSubtle = accent.copy(alpha = 0.28f)

    val colorScheme = darkColorScheme(
        primary = accent,
        onPrimary = ObsidianBg,
        primaryContainer = accent.copy(alpha = 0.16f),
        onPrimaryContainer = accentLight,
        secondary = accentLight,
        onSecondary = ObsidianBg,
        secondaryContainer = ElevatedSurface,
        onSecondaryContainer = OffWhite,
        tertiary = SuccessEmerald,
        onTertiary = ObsidianBg,
        background = ObsidianBg,
        onBackground = OffWhite,
        surface = VelvetSurface,
        onSurface = OffWhite,
        surfaceVariant = CardSurface,
        onSurfaceVariant = SoftWhite,
        surfaceContainerLowest = ObsidianBg,
        surfaceContainerLow = ObsidianElev,
        surfaceContainer = CardSurface,
        surfaceContainerHigh = ElevatedSurface,
        outline = borderSubtle,
        outlineVariant = Color.White.copy(alpha = 0.08f),
        error = DangerCoral,
        onError = ObsidianBg,
    )

    CompositionLocalProvider(
        LocalEsenzaAccent provides EsenzaAccentColors(
            accent = accent,
            accentLight = accentLight,
            borderSubtle = borderSubtle,
        )
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = EsenzaTypography,
            shapes = EsenzaShapes,
            content = content,
        )
    }
}
