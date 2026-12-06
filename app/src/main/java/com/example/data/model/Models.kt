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
    val imageUri: String = "",
)

data class Product(
    val id: String,
    val sku: String = "",
    val name: String,
    val universe: ProductUniverse,
    val categoryLabel: String,
    val gender: GenderCategory = GenderCategory.UNISEX,
    val inspiredBy: String = "",
    val exactMeasures: String = "",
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

    val companyName: String
        get() = when (universe) {
            ProductUniverse.FRAGRANCE -> "ESENZA Parfums"
            ProductUniverse.SUPPLEMENT -> "DRAKO Suplementos"
            ProductUniverse.TRAINING -> "WIDAX Performance"
        }

    val initials: String
        get() = name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
}

data class MetaPartnerCompany(
    val id: String,
    val name: String,
    val division: String,
    val tagline: String,
    val universe: ProductUniverse?,
    val badge: String,
)

enum class EcosystemCompany(
    val shortLabel: String,
    val displayName: String,
    val division: String,
    val tagline: String,
    val accentHex: String,
    val targetUniverse: ProductUniverse?,
    val defaultCategoryHint: String,
    val revenueWeight: Double,
    val baseOrdersCount: Int,
) {
    ALL(
        shortLabel = "Todas",
        displayName = "WIDAX GROUP",
        division = "Ecosistema Meta",
        tagline = "INNOVACIÓN. RENDIMIENTO. ESTILO.",
        accentHex = "#C9A961",
        targetUniverse = null,
        defaultCategoryHint = "EDICIÓN BOUTIQUE",
        revenueWeight = 1.0,
        baseOrdersCount = 46,
    ),
    DRAKO(
        shortLabel = "DRAKO",
        displayName = "DRAKO Suplementos",
        division = "Nutrición Deportiva",
        tagline = "Creatina Healthy Sports 50/100 serv y Mass Evolution 2, 4 y 10 lb.",
        accentHex = "#C95D5D",
        targetUniverse = ProductUniverse.SUPPLEMENT,
        defaultCategoryHint = "50 SERVICIOS · SUPLEMENTO",
        revenueWeight = 0.34,
        baseOrdersCount = 16,
    ),
    ESENZA(
        shortLabel = "ESENZA",
        displayName = "ESENZA Parfums",
        division = "Alta Perfumería",
        tagline = "Extractos de autor de 10 ml a 100 ml con fijación superior a 10 horas.",
        accentHex = "#C9A961",
        targetUniverse = ProductUniverse.FRAGRANCE,
        defaultCategoryHint = "UNISEX · EXTRAIT DE PARFUM",
        revenueWeight = 0.48,
        baseOrdersCount = 22,
    ),
    WIDAX_PERFORMANCE(
        shortLabel = "WIDAX Perf.",
        displayName = "WIDAX Performance",
        division = "Coaching & Planes 1:1",
        tagline = "Programas por objetivos, nutrición inteligente y seguimiento semanal.",
        accentHex = "#4CA67A",
        targetUniverse = ProductUniverse.TRAINING,
        defaultCategoryHint = "PROGRAMA 1:1",
        revenueWeight = 0.18,
        baseOrdersCount = 8,
    );

    companion object {
        fun fromUniverse(universe: ProductUniverse?): EcosystemCompany = when (universe) {
            ProductUniverse.SUPPLEMENT -> DRAKO
            ProductUniverse.FRAGRANCE -> ESENZA
            ProductUniverse.TRAINING -> WIDAX_PERFORMANCE
            null -> ALL
        }
    }
}

data class CompanyAdminProfile(
    val company: EcosystemCompany,
    val publicName: String = company.displayName,
    val division: String = company.division,
    val slogan: String = company.tagline,
    val accentHex: String = company.accentHex,
    val contactPhone: String = "+57 321 655 5106",
    val contactEmail: String = when (company) {
        EcosystemCompany.DRAKO -> "drako@widaxgroup.com"
        EcosystemCompany.ESENZA -> "contacto@esenza.com"
        EcosystemCompany.WIDAX_PERFORMANCE -> "performance@widaxgroup.com"
        EcosystemCompany.ALL -> "meta@widaxgroup.com"
    },
    val spotlightLabel: String = when (company) {
        EcosystemCompany.DRAKO -> "Más fuerte. Más lejos."
        EcosystemCompany.ESENZA -> "Tu esencia, tu transformación"
        EcosystemCompany.WIDAX_PERFORMANCE -> "Disciplina & resultados"
        EcosystemCompany.ALL -> "Red multi-empresa oficial"
    },
)

data class EcosystemCompanyMetrics(
    val company: EcosystemCompany,
    val totalProducts: Int = 0,
    val availableProducts: Int = 0,
    val netProfitCop: Long = 0L,
)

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

data class SkuMonthlyPoint(
    val monthIndex: Int,
    val monthLabel: String,
    val units: Int,
    val revenueCop: Long,
)

data class SkuMonthlyTrendSeries(
    val productId: String,
    val sku: String,
    val productName: String,
    val colorHex: Long,
    val points: List<SkuMonthlyPoint>,
    val totalRevenueCop: Long,
    val totalUnits: Int,
    val growthPercent: Int,
)

data class UserAccountDetails(
    val fullName: String = "",
    val phone: String = "",
    val city: String = "Medellín",
    val address: String = "",
    val preferredPaymentMethod: String = "Pago contra entrega",
)

enum class AdminAlertCategory(val labelEs: String, val fcmTopic: String) {
    SALE("Nueva Venta", "admin_sales"),
    INVENTORY("Inventario", "admin_inventory"),
}

data class AdminAlertRecord(
    val id: Long,
    val category: AdminAlertCategory,
    val title: String,
    val body: String,
    val companyLabel: String = "WIDAX GROUP",
    val sku: String = "",
    val timestampMillis: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val source: String = "FCM",
)

data class AdminPushConfig(
    val fcmToken: String = "",
    val salesAlertsEnabled: Boolean = true,
    val inventoryAlertsEnabled: Boolean = true,
    val topicSales: String = AdminAlertCategory.SALE.fcmTopic,
    val topicInventory: String = AdminAlertCategory.INVENTORY.fcmTopic,
)

object CurrencyFormatter {
    private val coLocale = Locale.forLanguageTag("es-CO")

    fun formatCop(amount: Long): String {
        val nf = NumberFormat.getIntegerInstance(coLocale)
        return "$" + nf.format(amount)
    }
}
