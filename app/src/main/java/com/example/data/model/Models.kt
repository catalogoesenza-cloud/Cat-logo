package com.example.data.model

import java.text.NumberFormat
import java.util.Locale

enum class ProductUniverse(val labelEs: String) {
    FRAGRANCE("Fragancias"),
    SUPPLEMENT("Suplementos"),
    TRAINING("Entrenamiento"),
}

enum class GenderCategory(val labelEs: String) {
    ALL("Todas"),
    HOMBRE("Hombre"),
    MUJER("Mujer"),
    UNISEX("Unisex"),
}

enum class CatalogSortOption(val labelEs: String) {
    FEATURED("Destacados"),
    PRICE_LOW("Menor precio"),
    PRICE_HIGH("Mayor precio"),
    TOP_RATED("Mejor valorados"),
}

enum class TrainingGoal(
    val title: String,
    val subtitle: String,
    val recommendedPlanId: String,
    val recommendedSupplementId: String,
    val recommendedFragranceId: String,
    val weeklySplit: List<String>,
) {
    MUSCLE(
        title = "Ganar Masa",
        subtitle = "Hipertrofia progresiva + superávit limpio",
        recommendedPlanId = "trn_transformacion_12s",
        recommendedSupplementId = "sup_whey_gold",
        recommendedFragranceId = "frag_noir_absolu",
        weeklySplit = listOf("Lun: Pecho & Tríceps", "Mar: Espalda & Bíceps", "Mié: Pierna Fuerza", "Vie: Hombro & Core"),
    ),
    DEFINITION(
        title = "Definición",
        subtitle = "Pérdida de grasa preservando tono muscular",
        recommendedPlanId = "trn_esencia_4s",
        recommendedSupplementId = "sup_bcaa_elite",
        recommendedFragranceId = "frag_rose_eternelle",
        weeklySplit = listOf("Lun: Full Body Metabólico", "Mié: Tren Superior + HIIT", "Vie: Tren Inferior + Core", "Sáb: Cardio Zona 2"),
    ),
    PERFORMANCE(
        title = "Rendimiento",
        subtitle = "Potencia explosiva, fuerza y recuperación",
        recommendedPlanId = "trn_elite_stack",
        recommendedSupplementId = "sup_creatina",
        recommendedFragranceId = "frag_oud_royale",
        weeklySplit = listOf("Lun: Empuje Potencia", "Mar: Tracción & Agarre", "Jue: Pierna Explosiva", "Sáb: Acondicionamiento"),
    ),
}

data class ProductSizeOption(
    val value: Int,
    val label: String,
    val priceCop: Long,
)

data class Product(
    val id: String,
    val name: String,
    val universe: ProductUniverse,
    val categoryLabel: String,
    val gender: GenderCategory = GenderCategory.UNISEX,
    val inspiredBy: String = "",
    val description: String,
    val highlights: List<String> = emptyList(),
    val olfactoryTop: String = "",
    val olfactoryHeart: String = "",
    val olfactoryBase: String = "",
    val intensityLevel: Int = 4, // 1..5
    val longevityText: String = "",
    val rating: Float = 5.0f,
    val reviewCount: Int = 0,
    val badgeTag: String = "",
    val isDiscounted: Boolean = false,
    val sizes: List<ProductSizeOption> = emptyList(),
    val basePriceCop: Long,
    val accentTintHex: Long = 0xFFC9A961,
    val imageUri: String = "",
    val isFavorite: Boolean = false,
    val isAvailable: Boolean = true,
) {
    val minPriceCop: Long
        get() = if (sizes.isNotEmpty()) sizes.minOf { it.priceCop } else basePriceCop

    val initials: String
        get() = name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
}

data class CartItem(
    val id: Long = 0,
    val productId: String,
    val productName: String,
    val variantLabel: String,
    val unitPriceCop: Long,
    val quantity: Int,
    val universe: ProductUniverse,
) {
    val lineTotalCop: Long
        get() = unitPriceCop * quantity
}

data class OrderRecord(
    val id: Long = 0,
    val customerName: String,
    val customerPhone: String,
    val city: String,
    val address: String,
    val paymentMethod: String,
    val itemsSummary: String,
    val subtotalCop: Long,
    val discountCop: Long,
    val shippingCop: Long,
    val totalCop: Long,
    val createdAtMillis: Long,
    val status: String,
)

data class ExpenseRecord(
    val id: Long = 0,
    val concept: String,
    val category: String,
    val amountCop: Long,
    val createdAtMillis: Long,
)

data class StoreConfig(
    val brandName: String = "ESENZA",
    val slogan: String = "Tu esencia, tu transformación",
    val accentHex: String = "#C9A961",
    val phone: String = "+57 321 655 5106",
    val email: String = "contacto@esenza.com",
    val city: String = "Colombia",
    val heroText: String = "Entrenamiento personalizado, suplementos de alto rendimiento y fragancias exclusivas.",
    val communityWhatsappUrl: String = "https://chat.whatsapp.com/GJXtfCdPu64JNj3c9ggRyM",
    val freeShippingThresholdCop: Long = 150_000L,
    val discountPercent: Int = 20,
    val offerDurationDays: Int = 7,
    val offerEndEpochMillis: Long = 0L,
    val showOffer: Boolean = true,
    val adminPin: String = "2398",
)

data class DailyFinancePoint(
    val dayIndex: Int,
    val label: String,
    val incomeCop: Long,
    val expenseCop: Long,
)

data class UserAccountDetails(
    val fullName: String = "",
    val phone: String = "",
    val city: String = "Medellín",
    val address: String = "",
    val preferredPaymentMethod: String = "Pago contra entrega",
)

object CurrencyFormatter {
    private val coLocale = Locale.forLanguageTag("es-CO")

    fun formatCop(amount: Long): String {
        val nf = NumberFormat.getIntegerInstance(coLocale)
        return "$" + nf.format(amount)
    }
}
