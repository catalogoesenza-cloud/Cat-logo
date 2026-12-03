package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

val ObsidianBg = Color(0xFF080808)
val ObsidianElev = Color(0xFF111111)
val VelvetSurface = Color(0xFF141414)
val CardSurface = Color(0xFF181818)
val ElevatedSurface = Color(0xFF222222)
val GoldPrimary = Color(0xFFC9A961)
val GoldLight = Color(0xFFE6CF95)
val GoldDark = Color(0xFF8E7235)
val OffWhite = Color(0xFFF8F8F8)
val SoftWhite = Color(0xFFC8C8C8)
val MutedGray = Color(0xFF8A8A8A)
val DangerCoral = Color(0xFFFF6B6B)
val ExpenseCrimson = Color(0xFFC0504D)
val SuccessEmerald = Color(0xFF4CA67A)

data class AccentPreset(
    val name: String,
    val hex: String,
)

val LuxuryAccentPresets = listOf(
    AccentPreset("Oro Esenza", "#C9A961"),
    AccentPreset("Oro Rosa", "#D4958A"),
    AccentPreset("Esmeralda", "#4CA67A"),
    AccentPreset("Platino", "#B8C0CC"),
    AccentPreset("Rubí", "#C95D5D"),
)

fun parseHexColor(hex: String, fallback: Color = GoldPrimary): Color {
    val clean = hex.trim().removePrefix("#")
    if (clean.length != 6 && clean.length != 8) return fallback
    return try {
        val value = clean.toLong(16)
        if (clean.length == 6) {
            Color(value or 0xFF000000L)
        } else {
            Color(value)
        }
    } catch (_: NumberFormatException) {
        fallback
    }
}

fun mixAccentLight(base: Color, factor: Float = 0.42f): Color {
    val r = (base.red + (1f - base.red) * factor).coerceIn(0f, 1f)
    val g = (base.green + (1f - base.green) * factor).coerceIn(0f, 1f)
    val b = (base.blue + (1f - base.blue) * factor).coerceIn(0f, 1f)
    return Color(r, g, b, 1f)
}

fun colorToHex(color: Color): String {
    val r = (color.red * 255).roundToInt().coerceIn(0, 255)
    val g = (color.green * 255).roundToInt().coerceIn(0, 255)
    val b = (color.blue * 255).roundToInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}
