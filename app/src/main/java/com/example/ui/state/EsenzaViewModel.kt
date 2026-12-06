package com.example.ui.state

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AdminAlertCategory
import com.example.data.model.AdminAlertRecord
import com.example.data.model.AdminPushConfig
import com.example.data.model.CartItem
import com.example.data.model.CatalogSortOption
import com.example.data.model.CompanyAdminProfile
import com.example.data.model.CurrencyFormatter
import com.example.data.model.DailyFinancePoint
import com.example.data.model.EcosystemCompany
import com.example.data.model.EcosystemCompanyMetrics
import com.example.data.model.ExpenseRecord
import com.example.data.model.GenderCategory
import com.example.data.model.OrderRecord
import com.example.data.model.Product
import com.example.data.model.ProductSizeOption
import com.example.data.model.ProductUniverse
import com.example.data.model.SkuMonthlyPoint
import com.example.data.model.SkuMonthlyTrendSeries
import com.example.data.model.StoreConfig
import com.example.data.model.TrainingGoal
import com.example.data.model.UserAccountDetails
import com.example.data.repository.EsenzaRepository
import com.example.notifications.AdminFcmCoordinator
import com.example.notifications.AdminNotificationHelper
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToLong
import kotlin.math.sin

enum class AppTab(val label: String) {
    HOME("Inicio"),
    CATALOG("Catálogo"),
    TRAINING("Entreno"),
    ORDERS("Pedidos"),
}

enum class AdminTab(val label: String) {
    STORE("Tienda"),
    CATALOG("Catálogo"),
    FINANCE("Finanzas"),
}

data class CountdownParts(
    val days: Int = 7,
    val hours: Int = 0,
    val minutes: Int = 0,
    val seconds: Int = 0,
)

data class FinanceSummary(
    val totalIncomeCop: Long = 0L,
    val totalExpenseCop: Long = 0L,
    val netProfitCop: Long = 0L,
    val marginPercent: Float = 0f,
    val totalOrdersCount: Int = 46,
    val averageTicketCop: Long = 0L,
    val chartPoints: List<DailyFinancePoint> = emptyList(),
    val skuMonthlyTrends: List<SkuMonthlyTrendSeries> = emptyList(),
)

data class EsenzaUiState(
    val currentTab: AppTab = AppTab.HOME,
    val storeConfig: StoreConfig = StoreConfig(),
    val countdown: CountdownParts = CountdownParts(),
    val products: List<Product> = emptyList(),
    val searchQuery: String = "",
    val selectedUniverse: ProductUniverse? = null,
    val favoritesOnly: Boolean = false,
    val availableOnly: Boolean = false,
    val sortOption: CatalogSortOption = CatalogSortOption.FEATURED,
    val selectedGender: GenderCategory = GenderCategory.ALL,
    val selectedTrainingGoal: TrainingGoal = TrainingGoal.MUSCLE,
    val selectedProduct: Product? = null,
    val cartItems: List<CartItem> = emptyList(),
    val promoCode: String = "",
    val promoDiscountPercent: Int = 0,
    val promoFeedback: String? = null,
    val isCartOpen: Boolean = false,
    val isCheckoutOpen: Boolean = false,
    val isAuthPromptOpen: Boolean = false,
    val authPromptReason: String = "",
    val pendingCheckoutAfterAuth: Boolean = false,
    val lastPlacedOrder: OrderRecord? = null,
    val orders: List<OrderRecord> = emptyList(),
    val expenses: List<ExpenseRecord> = emptyList(),
    val financeSummary: FinanceSummary = FinanceSummary(),
    val isAdminOpen: Boolean = false,
    val isAdminUnlocked: Boolean = false,
    val adminTab: AdminTab = AdminTab.STORE,
    val adminPinError: String? = null,
    val adminSelectedCompany: EcosystemCompany = EcosystemCompany.ALL,
    val ecosystemProfiles: Map<EcosystemCompany, CompanyAdminProfile> = EcosystemCompany.entries.associateWith {
        CompanyAdminProfile(company = it)
    },
    val adminCompanyMetrics: Map<EcosystemCompany, EcosystemCompanyMetrics> = emptyMap(),
    val userAccountDetails: UserAccountDetails = UserAccountDetails(),
    val adminPushConfig: AdminPushConfig = AdminPushConfig(),
    val adminAlerts: List<AdminAlertRecord> = emptyList(),
    val compareProductIds: List<String> = emptyList(),
    val isCompareOpen: Boolean = false,
    val toastMessage: String? = null,
) {
    val unreadAdminAlertsCount: Int
        get() = adminAlerts.count { !it.isRead }

    val activeAdminCompanyProfile: CompanyAdminProfile
        get() = ecosystemProfiles[adminSelectedCompany] ?: CompanyAdminProfile(adminSelectedCompany)

    val effectiveHeaderBrandName: String
        get() = when (adminSelectedCompany) {
            EcosystemCompany.ALL -> storeConfig.brandName
            EcosystemCompany.DRAKO -> "DRAKO"
            EcosystemCompany.ESENZA -> "ESENZA"
            EcosystemCompany.WIDAX_PERFORMANCE -> "WIDAX"
        }

    val effectiveHeaderDivision: String
        get() = when (adminSelectedCompany) {
            EcosystemCompany.ALL -> "ALTA PERFUMERÍA & RENDIMIENTO"
            else -> activeAdminCompanyProfile.division.uppercase()
        }

    val effectiveHeaderAccentHex: String
        get() = when (adminSelectedCompany) {
            EcosystemCompany.ALL -> storeConfig.accentHex
            else -> activeAdminCompanyProfile.accentHex
        }

    val adminScopedProducts: List<Product>
        get() {
            val target = adminSelectedCompany.targetUniverse ?: return products
            return products.filter { it.universe == target }
        }

    val adminScopedExpenses: List<ExpenseRecord>
        get() = if (adminSelectedCompany == EcosystemCompany.ALL) {
            expenses
        } else {
            expenses.filter { expenseBelongsToCompany(it, adminSelectedCompany) }
        }
    val compareProducts: List<Product>
        get() = compareProductIds.mapNotNull { id -> products.find { it.id == id } }.take(2)

    val cartCount: Int
        get() = cartItems.sumOf { it.quantity }

    val wishlistCount: Int
        get() = products.count { it.isFavorite }

    val cartSubtotalCop: Long
        get() = cartItems.sumOf { it.lineTotalCop }

    val cartDiscountCop: Long
        get() {
            if (promoDiscountPercent <= 0) return 0L
            return (cartSubtotalCop * promoDiscountPercent) / 100L
        }

    val cartAfterDiscountCop: Long
        get() = max(0L, cartSubtotalCop - cartDiscountCop)

    val hasFreeShipping: Boolean
        get() = cartSubtotalCop >= storeConfig.freeShippingThresholdCop && cartItems.isNotEmpty()

    val amountToFreeShippingCop: Long
        get() = max(0L, storeConfig.freeShippingThresholdCop - cartSubtotalCop)

    val shippingProgress: Float
        get() = if (storeConfig.freeShippingThresholdCop <= 0L) 1f
        else (cartSubtotalCop.toFloat() / storeConfig.freeShippingThresholdCop.toFloat()).coerceIn(0f, 1f)

    val cartShippingCop: Long
        get() = if (cartItems.isEmpty() || hasFreeShipping) 0L else 14_000L

    val cartFinalTotalCop: Long
        get() = cartAfterDiscountCop + cartShippingCop

    val filteredProducts: List<Product>
        get() {
            val base = products.filter { product ->
                val matchesUniverse = selectedUniverse == null || product.universe == selectedUniverse
                val matchesFav = !favoritesOnly || product.isFavorite
                val matchesAvail = !availableOnly || product.isAvailable
                val matchesGender = selectedUniverse != ProductUniverse.FRAGRANCE ||
                    selectedGender == GenderCategory.ALL ||
                    product.gender == selectedGender
                val q = searchQuery.trim().lowercase()
                val matchesSearch = q.isEmpty() ||
                    product.name.lowercase().contains(q) ||
                    product.sku.lowercase().contains(q) ||
                    product.inspiredBy.lowercase().contains(q) ||
                    product.categoryLabel.lowercase().contains(q) ||
                    product.exactMeasures.lowercase().contains(q) ||
                    product.description.lowercase().contains(q)
                matchesUniverse && matchesFav && matchesAvail && matchesGender && matchesSearch
            }
            return when (sortOption) {
                CatalogSortOption.FEATURED -> base
                CatalogSortOption.PRICE_LOW -> base.sortedBy { it.minPriceCop }
                CatalogSortOption.PRICE_HIGH -> base.sortedByDescending { it.minPriceCop }
                CatalogSortOption.TOP_RATED -> base.sortedWith(
                    compareByDescending<Product> { it.rating }.thenByDescending { it.reviewCount }
                )
            }
        }
}

private data class LocalTransientState(
    val currentTab: AppTab = AppTab.HOME,
    val searchQuery: String = "",
    val selectedUniverse: ProductUniverse? = null,
    val favoritesOnly: Boolean = false,
    val availableOnly: Boolean = false,
    val sortOption: CatalogSortOption = CatalogSortOption.FEATURED,
    val selectedGender: GenderCategory = GenderCategory.ALL,
    val selectedTrainingGoal: TrainingGoal = TrainingGoal.MUSCLE,
    val selectedProductId: String? = null,
    val promoCode: String = "",
    val promoDiscountPercent: Int = 0,
    val promoFeedback: String? = null,
    val isCartOpen: Boolean = false,
    val isCheckoutOpen: Boolean = false,
    val isAuthPromptOpen: Boolean = false,
    val authPromptReason: String = "",
    val pendingCheckoutAfterAuth: Boolean = false,
    val lastPlacedOrder: OrderRecord? = null,
    val isAdminOpen: Boolean = false,
    val isAdminUnlocked: Boolean = false,
    val adminTab: AdminTab = AdminTab.STORE,
    val hasExplicitAdminTabSelection: Boolean = false,
    val adminPinError: String? = null,
    val adminSelectedCompany: EcosystemCompany = EcosystemCompany.ALL,
    val hasExplicitAdminCompanySelection: Boolean = false,
    val ecosystemProfiles: Map<EcosystemCompany, CompanyAdminProfile> = EcosystemCompany.entries.associateWith {
        CompanyAdminProfile(company = it)
    },
    val compareProductIds: List<String> = emptyList(),
    val isCompareOpen: Boolean = false,
    val toastMessage: String? = null,
)

class EsenzaViewModel(
    private val repository: EsenzaRepository,
    private val enableTicker: Boolean = true,
    private val appContext: Context? = null,
) : ViewModel() {

    private val localState = MutableStateFlow(LocalTransientState())

    private val tickerFlow = flow {
        emit(System.currentTimeMillis())
        while (enableTicker) {
            delay(1000L)
            emit(System.currentTimeMillis())
        }
    }

    init {
        viewModelScope.launch {
            repository.initializeDefaults()
        }
        viewModelScope.launch {
            repository.adminSelectedCompanyName.collect { savedName ->
                val resolved = runCatching { EcosystemCompany.valueOf(savedName) }
                    .getOrDefault(EcosystemCompany.ALL)
                localState.update { current ->
                    if (current.hasExplicitAdminCompanySelection) current
                    else current.copy(adminSelectedCompany = resolved)
                }
            }
        }
        viewModelScope.launch {
            repository.adminSelectedTabName.collect { savedTab ->
                val resolved = runCatching { AdminTab.valueOf(savedTab) }
                    .getOrDefault(AdminTab.STORE)
                localState.update { current ->
                    if (current.hasExplicitAdminTabSelection) current
                    else current.copy(adminTab = resolved)
                }
            }
        }
    }

    private val settingsAndProductsFlow = combine(
        repository.storeConfig,
        repository.userAccountDetails,
        repository.catalogProducts,
    ) { config, accountDetails, products ->
        Triple(config, accountDetails, products)
    }

    private val pushStateFlow = combine(
        repository.adminPushConfig,
        repository.adminAlerts,
    ) { pushConfig, alerts ->
        pushConfig to alerts
    }

    private val coreDataFlow = combine(
        settingsAndProductsFlow,
        repository.cartItems,
        repository.orders,
        repository.expenses,
        pushStateFlow,
    ) { (config, accountDetails, products), cart, orders, expenses, (pushConfig, alerts) ->
        CoreDataBundle(config, accountDetails, products, cart, orders, expenses, pushConfig, alerts)
    }

    val uiState: StateFlow<EsenzaUiState> = combine(
        coreDataFlow,
        localState,
        tickerFlow,
    ) { core, local, nowMillis ->
        val config = core.config
        val endMillis = if (config.offerEndEpochMillis > 0L) config.offerEndEpochMillis else nowMillis + 7 * 86_400_000L
        val remaining = max(0L, endMillis - nowMillis)
        val days = (remaining / 86_400_000L).toInt()
        val hours = ((remaining % 86_400_000L) / 3_600_000L).toInt()
        val minutes = ((remaining % 3_600_000L) / 60_000L).toInt()
        val seconds = ((remaining % 60_000L) / 1_000L).toInt()

        val selectedProd = local.selectedProductId?.let { id -> core.products.find { it.id == id } }
        val finance = computeFinanceSummary(
            expenses = core.expenses,
            orders = core.orders,
            products = core.products,
            company = local.adminSelectedCompany,
        )
        val companyMetrics = EcosystemCompany.entries.associateWith { comp ->
            val scoped = comp.targetUniverse?.let { u ->
                core.products.filter { it.universe == u }
            } ?: core.products
            val compFinance = if (comp == local.adminSelectedCompany) {
                finance
            } else {
                computeFinanceSummary(core.expenses, core.orders, core.products, comp)
            }
            EcosystemCompanyMetrics(
                company = comp,
                totalProducts = scoped.size,
                availableProducts = scoped.count { it.isAvailable },
                netProfitCop = compFinance.netProfitCop,
            )
        }

        EsenzaUiState(
            currentTab = local.currentTab,
            storeConfig = config,
            countdown = CountdownParts(days, hours, minutes, seconds),
            products = core.products,
            searchQuery = local.searchQuery,
            selectedUniverse = local.selectedUniverse,
            favoritesOnly = local.favoritesOnly,
            availableOnly = local.availableOnly,
            sortOption = local.sortOption,
            selectedGender = local.selectedGender,
            selectedTrainingGoal = local.selectedTrainingGoal,
            selectedProduct = selectedProd,
            cartItems = core.cart,
            promoCode = local.promoCode,
            promoDiscountPercent = local.promoDiscountPercent,
            promoFeedback = local.promoFeedback,
            isCartOpen = local.isCartOpen,
            isCheckoutOpen = local.isCheckoutOpen,
            isAuthPromptOpen = local.isAuthPromptOpen,
            authPromptReason = local.authPromptReason,
            pendingCheckoutAfterAuth = local.pendingCheckoutAfterAuth,
            lastPlacedOrder = local.lastPlacedOrder,
            orders = core.orders,
            expenses = core.expenses,
            financeSummary = finance,
            isAdminOpen = local.isAdminOpen,
            isAdminUnlocked = local.isAdminUnlocked,
            adminTab = local.adminTab,
            adminPinError = local.adminPinError,
            adminSelectedCompany = local.adminSelectedCompany,
            ecosystemProfiles = local.ecosystemProfiles,
            adminCompanyMetrics = companyMetrics,
            userAccountDetails = core.accountDetails,
            adminPushConfig = core.pushConfig,
            adminAlerts = core.alerts,
            compareProductIds = local.compareProductIds,
            isCompareOpen = local.isCompareOpen,
            toastMessage = local.toastMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EsenzaUiState(),
    )

    private fun computeFinanceSummary(
        expenses: List<ExpenseRecord>,
        orders: List<OrderRecord>,
        products: List<Product>,
        company: EcosystemCompany = EcosystemCompany.ALL,
    ): FinanceSummary {
        val baseDailyIncomes = List(14) { i ->
            val raw = ((180.0 + (sin(i * 1.7) * 0.5 + 0.5) * 420.0) * 1000.0)
            (raw * company.revenueWeight).roundToLong()
        }.toMutableList()

        // Attribute live orders cleanly by product universe when viewing a single company
        val liveOrderRevenue = if (company == EcosystemCompany.ALL) {
            orders.sumOf { it.totalCop }
        } else {
            val companyProdNames = products
                .filter { it.universe == company.targetUniverse }
                .map { it.name.lowercase() }
            orders.sumOf { order ->
                val summaryLower = order.itemsSummary.lowercase()
                val matchesCompany = companyProdNames.any { name -> summaryLower.contains(name) }
                if (matchesCompany) order.totalCop else 0L
            }
        }
        baseDailyIncomes[13] = baseDailyIncomes[13] + liveOrderRevenue

        val scopedExpenses = if (company == EcosystemCompany.ALL) {
            expenses
        } else {
            expenses.filter { expenseBelongsToCompany(it, company) }
        }
        val totalExpense = scopedExpenses.sumOf { it.amountCop }
        val weights = List(14) { i -> 0.6 + (cos(i * 1.3) * 0.5 + 0.5) }
        val weightSum = weights.sum().coerceAtLeast(1.0)
        val dailyExpenses = weights.map { w -> (totalExpense * w / weightSum).roundToLong() }

        val totalIncome = baseDailyIncomes.sum()
        val netProfit = totalIncome - totalExpense
        val margin = if (totalIncome > 0L) (netProfit.toFloat() / totalIncome.toFloat()) * 100f else 0f
        val matchingOrdersCount = if (company == EcosystemCompany.ALL) {
            orders.size
        } else {
            val companyProdNames = products
                .filter { it.universe == company.targetUniverse }
                .map { it.name.lowercase() }
            orders.count { order ->
                val summaryLower = order.itemsSummary.lowercase()
                companyProdNames.any { name -> summaryLower.contains(name) }
            }
        }
        val totalOrders = company.baseOrdersCount + matchingOrdersCount
        val avgTicket = if (totalOrders > 0) totalIncome / totalOrders else 0L

        val points = (0 until 14).map { idx ->
            DailyFinancePoint(
                dayIndex = idx,
                label = if (idx == 13) "Hoy" else "D-${13 - idx}",
                incomeCop = baseDailyIncomes[idx],
                expenseCop = dailyExpenses[idx],
            )
        }

        val skuTrends = computeSkuMonthlyTrends(
            products = products,
            orders = orders,
            company = company,
        )

        return FinanceSummary(
            totalIncomeCop = totalIncome,
            totalExpenseCop = totalExpense,
            netProfitCop = netProfit,
            marginPercent = margin,
            totalOrdersCount = totalOrders,
            averageTicketCop = avgTicket,
            chartPoints = points,
            skuMonthlyTrends = skuTrends,
        )
    }

    private fun computeSkuMonthlyTrends(
        products: List<Product>,
        orders: List<OrderRecord>,
        company: EcosystemCompany,
    ): List<SkuMonthlyTrendSeries> {
        val scoped = company.targetUniverse?.let { u -> products.filter { it.universe == u } } ?: products
        if (scoped.isEmpty()) return emptyList()

        val paletteHex = listOf(0xFFC9A961L, 0xFF4CA67AL, 0xFFE07A5FL, 0xFF8FA7C4L, 0xFFD4958AL)
        val cal = java.util.Calendar.getInstance()
        val monthNames = arrayOf("Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic")
        val months = (5 downTo 0).mapIndexed { idx, offset ->
            val mCal = (cal.clone() as java.util.Calendar).apply { add(java.util.Calendar.MONTH, -offset) }
            val y = mCal.get(java.util.Calendar.YEAR)
            val m = mCal.get(java.util.Calendar.MONTH)
            Triple(idx, "${y}-${m}", monthNames[m])
        }

        val liveOrdersByKey = mutableMapOf<String, Pair<Int, Long>>()
        orders.forEach { order ->
            val oCal = java.util.Calendar.getInstance().apply { timeInMillis = order.createdAtMillis }
            val mKey = "${oCal.get(java.util.Calendar.YEAR)}-${oCal.get(java.util.Calendar.MONTH)}"
            val summaryLower = order.itemsSummary.lowercase()
            scoped.forEach { prod ->
                val skuKey = prod.sku.ifBlank { prod.id.uppercase() }
                if (summaryLower.contains(prod.name.lowercase()) || summaryLower.contains(skuKey.lowercase())) {
                    val mapKey = "$skuKey::$mKey"
                    val prev = liveOrdersByKey[mapKey] ?: (0 to 0L)
                    liveOrdersByKey[mapKey] = (prev.first + 1) to (prev.second + prod.minPriceCop)
                }
            }
        }

        val baseCurve = listOf(0.72, 0.78, 0.84, 0.91, 0.97, 1.06)
        val rawSeries = scoped.map { prod ->
            val skuCode = prod.sku.ifBlank { prod.id.uppercase() }
            var hash = 0
            skuCode.forEach { ch -> hash = (hash * 31 + ch.code) % 997 }
            val reviewAnchor = max(8, ((prod.reviewCount + 12) * 0.38).roundToLong().toInt())
            val badgeBoost = if (prod.badgeTag.isNotBlank()) 1.15 else 1.0
            val avgUnitPrice = if (prod.sizes.isNotEmpty()) {
                prod.sizes.sumOf { it.priceCop } / prod.sizes.size
            } else {
                prod.basePriceCop
            }

            val monthlyPts = months.mapIndexed { idx, (_, ymKey, label) ->
                val wave = 0.88 + 0.24 * sin(idx * 1.15 + (hash % 17))
                val baseUnits = max(2, (reviewAnchor * badgeBoost * baseCurve[idx] * wave * 0.55).roundToLong().toInt())
                val live = liveOrdersByKey["$skuCode::$ymKey"] ?: (0 to 0L)
                val units = baseUnits + live.first
                val rev = baseUnits * avgUnitPrice + live.second
                SkuMonthlyPoint(
                    monthIndex = idx,
                    monthLabel = label,
                    units = units,
                    revenueCop = rev,
                )
            }

            val totalRev = monthlyPts.sumOf { it.revenueCop }
            val totalU = monthlyPts.sumOf { it.units }
            val firstRev = max(1L, monthlyPts.first().revenueCop)
            val lastRev = monthlyPts.last().revenueCop
            val growth = (((lastRev - firstRev).toDouble() / firstRev.toDouble()) * 100.0).roundToLong().toInt()
            Triple(prod, skuCode, Triple(monthlyPts, totalRev, totalU to growth))
        }

        return rawSeries
            .sortedByDescending { it.third.second }
            .take(5)
            .mapIndexed { idx, (prod, skuCode, stats) ->
                val (pts, totalRev, unitsGrowth) = stats
                SkuMonthlyTrendSeries(
                    productId = prod.id,
                    sku = skuCode,
                    productName = prod.name,
                    colorHex = paletteHex[idx % paletteHex.size],
                    points = pts,
                    totalRevenueCop = totalRev,
                    totalUnits = unitsGrowth.first,
                    growthPercent = unitsGrowth.second,
                )
            }
    }

    fun selectTab(tab: AppTab) {
        localState.update { it.copy(currentTab = tab) }
    }

    fun openCatalogForUniverse(universe: ProductUniverse?) {
        localState.update {
            it.copy(
                currentTab = AppTab.CATALOG,
                selectedUniverse = universe,
                favoritesOnly = false,
            )
        }
    }

    fun updateSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
    }

    fun selectUniverseFilter(universe: ProductUniverse?, favoritesOnly: Boolean = false) {
        localState.update {
            it.copy(
                selectedUniverse = universe,
                favoritesOnly = favoritesOnly,
                selectedGender = if (universe == ProductUniverse.FRAGRANCE) it.selectedGender else GenderCategory.ALL,
            )
        }
    }

    fun selectGenderFilter(gender: GenderCategory) {
        localState.update { it.copy(selectedGender = gender) }
    }

    fun selectSortOption(option: CatalogSortOption) {
        localState.update { it.copy(sortOption = option) }
    }

    fun toggleAvailableOnly() {
        localState.update { it.copy(availableOnly = !it.availableOnly) }
    }

    fun selectTrainingGoal(goal: TrainingGoal) {
        localState.update { it.copy(selectedTrainingGoal = goal) }
    }

    fun openProductDetail(product: Product) {
        localState.update { it.copy(selectedProductId = product.id) }
    }

    fun closeProductDetail() {
        localState.update { it.copy(selectedProductId = null) }
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            val added = repository.toggleFavorite(productId)
            showToast(if (added) "♥ Guardado en tu wishlist" else "Eliminado de tu wishlist")
        }
    }

    fun toggleCompareProduct(productId: String) {
        val current = localState.value.compareProductIds
        when {
            productId in current -> {
                val updated = current.filterNot { it == productId }
                localState.update {
                    it.copy(
                        compareProductIds = updated,
                        isCompareOpen = if (updated.size < 2) false else it.isCompareOpen,
                    )
                }
                showToast("Eliminado de la comparativa")
            }
            current.isEmpty() -> {
                localState.update { it.copy(compareProductIds = listOf(productId)) }
                showToast("✓ 1/2 en comparativa · Elige otro producto")
            }
            current.size == 1 -> {
                localState.update {
                    it.copy(
                        compareProductIds = current + productId,
                        isCompareOpen = true,
                    )
                }
            }
            else -> {
                // Replace oldest selection so user can compare quickly without friction
                localState.update {
                    it.copy(
                        compareProductIds = listOf(current.last(), productId),
                        isCompareOpen = true,
                    )
                }
                showToast("✓ Comparando los últimos 2 productos")
            }
        }
    }

    fun openCompareModal() {
        if (uiState.value.compareProducts.size >= 2) {
            localState.update { it.copy(isCompareOpen = true) }
        } else {
            showToast("Selecciona 2 productos para comparar")
        }
    }

    fun closeCompareModal() {
        localState.update { it.copy(isCompareOpen = false) }
    }

    fun swapCompareProducts() {
        localState.update {
            if (it.compareProductIds.size == 2) {
                it.copy(compareProductIds = it.compareProductIds.reversed())
            } else {
                it
            }
        }
    }

    fun clearCompareProducts() {
        localState.update { it.copy(compareProductIds = emptyList(), isCompareOpen = false) }
        showToast("Comparativa limpia")
    }

    fun addToCart(product: Product, variantLabel: String, unitPriceCop: Long, quantity: Int = 1) {
        if (!product.isAvailable) {
            showToast("Producto temporalmente agotado")
            return
        }
        viewModelScope.launch {
            repository.addToCart(product, variantLabel, unitPriceCop, quantity)
            showToast("✓ ${product.name} ($variantLabel) añadido al carrito")
        }
    }

    fun addRecommendedStack(goal: TrainingGoal) {
        val products = uiState.value.products
        val plan = products.find { it.id == goal.recommendedPlanId }
        val sup = products.find { it.id == goal.recommendedSupplementId }
        val frag = products.find { it.id == goal.recommendedFragranceId }
        viewModelScope.launch {
            plan?.let { repository.addToCart(it, "Programa", it.basePriceCop, 1) }
            sup?.let { repository.addToCart(it, it.categoryLabel.substringBefore(" ·"), it.basePriceCop, 1) }
            frag?.let {
                val opt = it.sizes.getOrNull(1) ?: it.sizes.firstOrNull()
                if (opt != null) repository.addToCart(it, opt.label, opt.priceCop, 1)
            }
            showToast("✓ Stack ${goal.title} añadido al carrito")
        }
    }

    fun buyNow(
        product: Product,
        variantLabel: String,
        unitPriceCop: Long,
        quantity: Int = 1,
        isAuthenticated: Boolean,
    ) {
        if (!product.isAvailable) {
            showToast("Producto temporalmente agotado")
            return
        }
        viewModelScope.launch {
            repository.addToCart(product, variantLabel, unitPriceCop, quantity)
            localState.update { it.copy(selectedProductId = null) }
            if (isAuthenticated) {
                localState.update { it.copy(isCheckoutOpen = true, isCartOpen = false) }
            } else {
                localState.update {
                    it.copy(
                        isAuthPromptOpen = true,
                        pendingCheckoutAfterAuth = true,
                        authPromptReason = "Inicia sesión con Google para confirmar tu pedido.",
                    )
                }
            }
        }
    }

    fun updateCartQuantity(itemId: Long, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(itemId, quantity)
        }
    }

    fun removeCartItem(itemId: Long) {
        viewModelScope.launch {
            repository.removeCartItem(itemId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
            localState.update {
                it.copy(promoCode = "", promoDiscountPercent = 0, promoFeedback = null)
            }
            showToast("Carrito vaciado")
        }
    }

    fun applyPromoCode(rawCode: String) {
        val code = rawCode.trim().uppercase()
        val offerDiscount = uiState.value.storeConfig.discountPercent
        when (code) {
            "" -> localState.update {
                it.copy(promoCode = "", promoDiscountPercent = 0, promoFeedback = null)
            }
            "ESENZA10" -> localState.update {
                it.copy(
                    promoCode = code,
                    promoDiscountPercent = 10,
                    promoFeedback = "Código ESENZA10 aplicado (-10%)",
                )
            }
            "ESENZA20", "VIP", "OFERTA" -> localState.update {
                it.copy(
                    promoCode = code,
                    promoDiscountPercent = offerDiscount,
                    promoFeedback = "Descuento VIP aplicado (-$offerDiscount%)",
                )
            }
            else -> localState.update {
                it.copy(
                    promoCode = code,
                    promoDiscountPercent = 0,
                    promoFeedback = "Código inválido. Prueba ESENZA10 o ESENZA20",
                )
            }
        }
    }

    fun setCartOpen(open: Boolean) {
        localState.update { it.copy(isCartOpen = open) }
    }

    fun requestCheckout(isAuthenticated: Boolean) {
        if (uiState.value.cartItems.isEmpty()) {
            showToast("Agrega productos antes de finalizar compra")
            return
        }
        if (isAuthenticated) {
            setCheckoutOpen(true)
        } else {
            localState.update {
                it.copy(
                    isCartOpen = false,
                    isAuthPromptOpen = true,
                    pendingCheckoutAfterAuth = true,
                    authPromptReason = "Inicia sesión con Google para realizar tu pedido y hacer seguimiento.",
                )
            }
        }
    }

    fun openAuthPrompt(reason: String = "Inicia sesión para guardar tus pedidos y agilizar tus compras.") {
        localState.update {
            it.copy(
                isAuthPromptOpen = true,
                pendingCheckoutAfterAuth = false,
                authPromptReason = reason,
            )
        }
    }

    fun dismissAuthPrompt() {
        localState.update {
            it.copy(
                isAuthPromptOpen = false,
                pendingCheckoutAfterAuth = false,
            )
        }
    }

    fun onAuthSuccessCompleted() {
        val current = localState.value
        val hasItems = uiState.value.cartItems.isNotEmpty()
        if (current.pendingCheckoutAfterAuth && hasItems) {
            localState.update {
                it.copy(
                    isAuthPromptOpen = false,
                    pendingCheckoutAfterAuth = false,
                    isCheckoutOpen = true,
                )
            }
            showToast("✓ Sesión iniciada · Confirma tu pedido")
        } else {
            localState.update {
                it.copy(
                    isAuthPromptOpen = false,
                    pendingCheckoutAfterAuth = false,
                )
            }
            showToast("✓ Sesión iniciada en ESENZA")
        }
    }

    fun setCheckoutOpen(open: Boolean) {
        localState.update {
            it.copy(
                isCheckoutOpen = open,
                isCartOpen = if (open) false else it.isCartOpen,
                lastPlacedOrder = if (!open) null else it.lastPlacedOrder,
            )
        }
    }

    fun submitOrder(
        customerName: String,
        customerPhone: String,
        city: String,
        address: String,
        paymentMethod: String,
    ) {
        val state = uiState.value
        if (state.cartItems.isEmpty()) return
        viewModelScope.launch {
            val id = repository.placeOrder(
                customerName = customerName.trim(),
                customerPhone = customerPhone.trim(),
                city = city.trim(),
                address = address.trim(),
                paymentMethod = paymentMethod,
                items = state.cartItems,
                subtotalCop = state.cartSubtotalCop,
                discountCop = state.cartDiscountCop,
                shippingCop = state.cartShippingCop,
                totalCop = state.cartFinalTotalCop,
            )
            val confirmed = OrderRecord(
                id = id,
                customerName = customerName.trim(),
                customerPhone = customerPhone.trim(),
                city = city.trim(),
                address = address.trim(),
                paymentMethod = paymentMethod,
                itemsSummary = state.cartItems.joinToString(" · ") {
                    "${it.productName} (${it.variantLabel} ×${it.quantity})"
                },
                subtotalCop = state.cartSubtotalCop,
                discountCop = state.cartDiscountCop,
                shippingCop = state.cartShippingCop,
                totalCop = state.cartFinalTotalCop,
                createdAtMillis = System.currentTimeMillis(),
                status = "Confirmado",
            )
            repository.updateUserAccountDetails(
                UserAccountDetails(
                    fullName = customerName.trim(),
                    phone = customerPhone.trim(),
                    city = city.trim().ifBlank { "Medellín" },
                    address = address.trim(),
                    preferredPaymentMethod = paymentMethod,
                )
            )
            val cartCopy = state.cartItems
            val firstSku = cartCopy.firstOrNull()?.let { item ->
                state.products.find { it.id == item.productId }?.sku.orEmpty()
            }.orEmpty()
            val firstCompany = cartCopy.firstOrNull()?.universe?.let(::universeCompanyLabel) ?: "WIDAX GROUP"
            dispatchAdminAlert(
                category = AdminAlertCategory.SALE,
                title = "Nueva venta #$id · ${CurrencyFormatter.formatCop(state.cartFinalTotalCop)}",
                body = "${customerName.trim()} (${city.trim().ifBlank { "Colombia" }}) · ${confirmed.itemsSummary}",
                companyLabel = firstCompany,
                sku = firstSku,
            )
            localState.update {
                it.copy(
                    lastPlacedOrder = confirmed,
                    promoCode = "",
                    promoDiscountPercent = 0,
                    promoFeedback = null,
                )
            }
            showToast("✓ Pedido #$id confirmado")
        }
    }

    fun reorder(order: OrderRecord) {
        val products = uiState.value.products
        val matched = products.filter { prod ->
            prod.isAvailable && order.itemsSummary.contains(prod.name, ignoreCase = true)
        }
        if (matched.isEmpty()) {
            localState.update { it.copy(currentTab = AppTab.CATALOG) }
            showToast("Explora el catálogo para repetir tu compra")
            return
        }
        viewModelScope.launch {
            matched.forEach { prod ->
                val opt = prod.sizes.firstOrNull()
                val variant = opt?.label ?: when (prod.universe) {
                    ProductUniverse.SUPPLEMENT -> prod.categoryLabel.substringBefore(" ·")
                    ProductUniverse.TRAINING -> "Programa"
                    ProductUniverse.FRAGRANCE -> "Estándar"
                }
                val price = opt?.priceCop ?: prod.basePriceCop
                repository.addToCart(prod, variant, price, 1)
            }
            localState.update { it.copy(isCartOpen = true) }
            showToast("✓ ${matched.size} productos añadidos al carrito")
        }
    }

    // Admin controls
    fun openAdmin() {
        localState.update { it.copy(isAdminOpen = true, adminPinError = null) }
    }

    fun closeAdmin(lock: Boolean = true) {
        localState.update {
            it.copy(
                isAdminOpen = false,
                isAdminUnlocked = if (lock) false else it.isAdminUnlocked,
                adminPinError = null,
            )
        }
    }

    fun verifyAdminPin(pin: String) {
        val expected = uiState.value.storeConfig.adminPin
        if (pin == expected) {
            localState.update { it.copy(isAdminUnlocked = true, adminPinError = null) }
        } else {
            localState.update { it.copy(adminPinError = "Contraseña incorrecta") }
        }
    }

    fun selectAdminTab(tab: AdminTab) {
        localState.update {
            it.copy(
                adminTab = tab,
                hasExplicitAdminTabSelection = true,
            )
        }
        viewModelScope.launch {
            repository.setAdminSelectedTabName(tab.name)
        }
    }

    fun selectAdminCompany(company: EcosystemCompany) {
        localState.update {
            it.copy(
                adminSelectedCompany = company,
                hasExplicitAdminCompanySelection = true,
            )
        }
        viewModelScope.launch {
            repository.setAdminSelectedCompanyName(company.name)
        }
    }

    fun selectAdminCompanyCatalog(company: EcosystemCompany) {
        localState.update {
            it.copy(
                adminSelectedCompany = company,
                adminTab = AdminTab.CATALOG,
                hasExplicitAdminCompanySelection = true,
                hasExplicitAdminTabSelection = true,
            )
        }
        viewModelScope.launch {
            repository.setAdminSelectedCompanyName(company.name)
            repository.setAdminSelectedTabName(AdminTab.CATALOG.name)
        }
    }

    fun updateCompanyProfile(
        company: EcosystemCompany,
        transform: (CompanyAdminProfile) -> CompanyAdminProfile,
    ) {
        localState.update { current ->
            val existing = current.ecosystemProfiles[company] ?: CompanyAdminProfile(company)
            val updatedMap = current.ecosystemProfiles.toMutableMap().apply {
                this[company] = transform(existing)
            }
            current.copy(ecosystemProfiles = updatedMap)
        }
    }

    fun applyCompanyThemeToStore(company: EcosystemCompany) {
        val profile = uiState.value.ecosystemProfiles[company] ?: CompanyAdminProfile(company)
        updateStoreConfig {
            it.copy(
                accentHex = profile.accentHex,
                slogan = profile.slogan,
            )
        }
        showToast("✓ Acento y estilo de ${profile.publicName} aplicados")
    }

    fun updateStoreConfig(transform: (StoreConfig) -> StoreConfig) {
        viewModelScope.launch {
            repository.updateStoreConfig(transform)
        }
    }

    fun updateOfferDurationDays(days: Int) {
        val safeDays = days.coerceIn(1, 90)
        viewModelScope.launch {
            repository.updateStoreConfig {
                it.copy(
                    offerDurationDays = safeDays,
                    offerEndEpochMillis = System.currentTimeMillis() + safeDays * 86_400_000L,
                )
            }
        }
    }

    fun toggleProductAvailability(product: Product) {
        val nextAvailable = !product.isAvailable
        val resolvedSku = product.sku.ifBlank { product.id.uppercase() }
        viewModelScope.launch {
            repository.setProductAvailability(
                productId = product.id,
                available = nextAvailable,
                featured = product.badgeTag == "Destacado",
            )
            dispatchAdminAlert(
                category = AdminAlertCategory.INVENTORY,
                title = if (nextAvailable) "Stock disponible · $resolvedSku" else "Producto agotado · $resolvedSku",
                body = "${product.name} pasó a estado ${if (nextAvailable) "Disponible" else "Agotado"}.",
                companyLabel = universeCompanyLabel(product.universe),
                sku = resolvedSku,
            )
        }
    }

    fun updateProductPhoto(productId: String, imageUri: String) {
        viewModelScope.launch {
            repository.updateProductPhoto(productId, imageUri)
            showToast(if (imageUri.isNotBlank()) "✓ Foto actualizada en el catálogo" else "Foto eliminada")
        }
    }

    fun updateProductPresentationPhoto(productId: String, sizeIndex: Int, imageUri: String) {
        viewModelScope.launch {
            repository.updateProductPresentationPhoto(productId, sizeIndex, imageUri)
            showToast(if (imageUri.isNotBlank()) "✓ Imagen de presentación guardada" else "Imagen de presentación eliminada")
        }
    }

    fun updateProduct(updated: Product) {
        if (updated.name.isBlank() || updated.basePriceCop <= 0L) {
            showToast("Completa nombre y precio válido")
            return
        }
        val resolvedSku = updated.sku.trim().uppercase().ifBlank { updated.id.uppercase() }
        viewModelScope.launch {
            repository.upsertProduct(updated)
            dispatchAdminAlert(
                category = AdminAlertCategory.INVENTORY,
                title = "Inventario actualizado · $resolvedSku",
                body = "${updated.name.trim()} · Precio ${CurrencyFormatter.formatCop(updated.minPriceCop)}",
                companyLabel = universeCompanyLabel(updated.universe),
                sku = resolvedSku,
            )
            showToast("✓ Producto actualizado")
        }
    }

    fun deleteProduct(productId: String) {
        val existing = uiState.value.products.find { it.id == productId }
        localState.update { state ->
            val remaining = state.compareProductIds.filterNot { it == productId }
            state.copy(
                compareProductIds = remaining,
                isCompareOpen = if (remaining.size < 2) false else state.isCompareOpen,
                selectedProductId = if (state.selectedProductId == productId) null else state.selectedProductId,
            )
        }
        viewModelScope.launch {
            repository.deleteProduct(productId)
            val resolvedSku = existing?.sku?.ifBlank { productId.uppercase() } ?: productId.uppercase()
            dispatchAdminAlert(
                category = AdminAlertCategory.INVENTORY,
                title = "Producto eliminado · $resolvedSku",
                body = "${existing?.name ?: productId} retirado del catálogo activo.",
                companyLabel = existing?.universe?.let(::universeCompanyLabel) ?: "WIDAX GROUP",
                sku = resolvedSku,
            )
            showToast("✓ Producto eliminado del catálogo")
        }
    }

    fun deleteCustomProduct(productId: String) = deleteProduct(productId)

    fun addCustomProduct(
        name: String,
        universe: ProductUniverse,
        categoryLabel: String,
        description: String,
        priceCop: Long,
        badgeTag: String,
        imageUri: String = "",
        exactMeasures: String = "",
        inspiredBy: String = "",
        sizes: List<ProductSizeOption> = emptyList(),
        sku: String = "",
    ) {
        if (name.isBlank() || priceCop <= 0L) {
            showToast("Completa nombre y precio válido")
            return
        }
        val cleanSku = sku.trim().uppercase()
        viewModelScope.launch {
            repository.addCustomProduct(
                name = name.trim(),
                universe = universe,
                categoryLabel = categoryLabel.ifBlank { universe.labelEs.uppercase() },
                description = description.ifBlank { "Edición exclusiva ESENZA." },
                priceCop = priceCop,
                badgeTag = badgeTag.ifBlank { "Nuevo" },
                imageUri = imageUri,
                exactMeasures = exactMeasures.trim(),
                inspiredBy = inspiredBy.trim(),
                sizes = sizes,
                sku = cleanSku,
            )
            val displaySku = cleanSku.ifBlank { universe.labelEs.uppercase() }
            dispatchAdminAlert(
                category = AdminAlertCategory.INVENTORY,
                title = "Nuevo producto · $displaySku",
                body = "${name.trim()} (${CurrencyFormatter.formatCop(priceCop)}) publicado en catálogo.",
                companyLabel = universeCompanyLabel(universe),
                sku = cleanSku,
            )
            showToast("✓ Producto agregado al catálogo")
        }
    }

    fun syncFcmTokenAndTopics(context: Context) {
        viewModelScope.launch {
            val cfg = repository.adminPushConfig.first()
            AdminFcmCoordinator.fetchAndStoreToken(context, repository)
            AdminFcmCoordinator.syncTopicSubscriptions(
                context = context,
                salesEnabled = cfg.salesAlertsEnabled,
                inventoryEnabled = cfg.inventoryAlertsEnabled,
            )
        }
    }

    fun refreshFcmToken(context: Context) {
        viewModelScope.launch {
            val token = AdminFcmCoordinator.fetchAndStoreToken(context, repository)
            if (token.isNotBlank()) {
                showToast("✓ Token FCM actualizado")
            } else {
                showToast("FCM listo localmente · Servicios Google no disponibles en este emulador")
            }
        }
    }

    fun toggleAdminPushPreference(
        category: AdminAlertCategory,
        enabled: Boolean,
        context: Context? = appContext,
    ) {
        viewModelScope.launch {
            repository.setAdminPushPreference(category, enabled)
            val next = repository.adminPushConfig.first()
            if (context != null) {
                AdminFcmCoordinator.syncTopicSubscriptions(
                    context = context,
                    salesEnabled = next.salesAlertsEnabled,
                    inventoryEnabled = next.inventoryAlertsEnabled,
                )
            }
            val actionLabel = if (enabled) "activadas" else "pausadas"
            showToast("✓ Alertas FCM de ${category.labelEs} $actionLabel (${category.fcmTopic})")
        }
    }

    fun sendTestAdminPush(
        category: AdminAlertCategory,
        context: Context? = appContext,
    ) {
        viewModelScope.launch {
            val company = uiState.value.activeAdminCompanyProfile.publicName
            val sampleProduct = uiState.value.adminScopedProducts.firstOrNull()
            val sampleSku = sampleProduct?.sku?.ifBlank { "WIDAX-001" } ?: "WIDAX-001"
            val alert = if (category == AdminAlertCategory.SALE) {
                AdminAlertRecord(
                    id = System.currentTimeMillis(),
                    category = AdminAlertCategory.SALE,
                    title = "Prueba FCM Venta · $sampleSku",
                    body = "Pedido simulado de prueba en $company (${CurrencyFormatter.formatCop(sampleProduct?.minPriceCop ?: 120_000L)})",
                    companyLabel = company,
                    sku = sampleSku,
                    source = "FCM · TEST",
                )
            } else {
                AdminAlertRecord(
                    id = System.currentTimeMillis(),
                    category = AdminAlertCategory.INVENTORY,
                    title = "Prueba FCM Inventario · $sampleSku",
                    body = "${sampleProduct?.name ?: "Catálogo"} actualizado en tiempo real.",
                    companyLabel = company,
                    sku = sampleSku,
                    source = "FCM · TEST",
                )
            }
            repository.appendAdminAlert(alert)
            if (context != null) {
                AdminNotificationHelper.showAdminNotification(context, alert)
            }
            showToast("✓ Notificación FCM (${category.labelEs}) enviada")
        }
    }

    fun markAllAdminAlertsRead() {
        viewModelScope.launch {
            repository.markAllAdminAlertsRead()
        }
    }

    fun clearAdminAlerts() {
        viewModelScope.launch {
            repository.clearAdminAlerts()
            showToast("Historial de alertas limpiado")
        }
    }

    private suspend fun dispatchAdminAlert(
        category: AdminAlertCategory,
        title: String,
        body: String,
        companyLabel: String,
        sku: String = "",
    ) {
        val cfg = repository.adminPushConfig.first()
        val enabled = when (category) {
            AdminAlertCategory.SALE -> cfg.salesAlertsEnabled
            AdminAlertCategory.INVENTORY -> cfg.inventoryAlertsEnabled
        }
        if (!enabled) return
        val record = AdminAlertRecord(
            id = System.currentTimeMillis(),
            category = category,
            title = title,
            body = body,
            companyLabel = companyLabel,
            sku = sku,
            timestampMillis = System.currentTimeMillis(),
            isRead = false,
            source = "FCM · ${category.fcmTopic}",
        )
        repository.appendAdminAlert(record)
        appContext?.let { ctx ->
            AdminNotificationHelper.showAdminNotification(ctx, record)
        }
    }

    private fun universeCompanyLabel(universe: ProductUniverse): String = when (universe) {
        ProductUniverse.FRAGRANCE -> "ESENZA Parfums"
        ProductUniverse.SUPPLEMENT -> "DRAKO Suplementos"
        ProductUniverse.TRAINING -> "WIDAX Performance"
    }

    fun addExpense(concept: String, category: String, amountCop: Long) {
        if (concept.isBlank() || amountCop <= 0L) {
            showToast("Completa concepto y monto válido")
            return
        }
        val activeCompany = localState.value.adminSelectedCompany
        val scopedCategory = if (
            activeCompany == EcosystemCompany.ALL ||
            category.contains(activeCompany.shortLabel, ignoreCase = true)
        ) {
            category
        } else {
            "$category · ${activeCompany.shortLabel}"
        }
        viewModelScope.launch {
            repository.addExpense(concept.trim(), scopedCategory, amountCop)
            showToast("✓ Egreso registrado (${activeCompany.shortLabel})")
        }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch {
            repository.deleteExpense(id)
            showToast("Egreso eliminado")
        }
    }

    fun saveUserAccountDetails(
        details: UserAccountDetails,
        currentUser: FirebaseUser? = null,
    ) {
        val cleanName = details.fullName.trim()
        if (cleanName.isBlank()) {
            showToast("Ingresa tu nombre completo")
            return
        }
        viewModelScope.launch {
            val normalized = details.copy(
                fullName = cleanName,
                phone = details.phone.trim(),
                city = details.city.trim().ifBlank { "Medellín" },
                address = details.address.trim(),
                preferredPaymentMethod = details.preferredPaymentMethod.trim().ifBlank { "Pago contra entrega" },
            )
            repository.updateUserAccountDetails(normalized)
            if (currentUser != null && currentUser.displayName != cleanName) {
                runCatching {
                    val request = userProfileChangeRequest { displayName = cleanName }
                    currentUser.updateProfile(request).await()
                }
            }
            showToast("✓ Datos de cuenta actualizados")
        }
    }

    fun showToast(message: String) {
        localState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        localState.update { it.copy(toastMessage = null) }
    }

    private data class CoreDataBundle(
        val config: StoreConfig,
        val accountDetails: UserAccountDetails,
        val products: List<Product>,
        val cart: List<CartItem>,
        val orders: List<OrderRecord>,
        val expenses: List<ExpenseRecord>,
        val pushConfig: AdminPushConfig,
        val alerts: List<AdminAlertRecord>,
    )

    class Factory(
        private val repository: EsenzaRepository,
        private val appContext: Context? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EsenzaViewModel(repository, enableTicker = true, appContext = appContext) as T
        }
    }
}

internal fun expenseBelongsToCompany(
    expense: ExpenseRecord,
    company: EcosystemCompany,
): Boolean {
    if (company == EcosystemCompany.ALL) return true
    val cat = expense.category.lowercase()
    val concept = expense.concept.lowercase()

    // Explicit tag appended when creating scoped expenses in Admin wins unconditionally
    if (cat.contains("· drako")) return company == EcosystemCompany.DRAKO
    if (cat.contains("· esenza")) return company == EcosystemCompany.ESENZA
    if (cat.contains("· widax perf")) return company == EcosystemCompany.WIDAX_PERFORMANCE

    val isDrako = cat.contains("inventario") ||
        concept.contains("creatina") ||
        concept.contains("suplement") ||
        concept.contains("prote") ||
        concept.contains("mass")
    if (isDrako) return company == EcosystemCompany.DRAKO

    val isWidaxPerf = cat.contains("publicidad") ||
        cat.contains("operación") ||
        cat.contains("coaching") ||
        concept.contains("instagram") ||
        concept.contains("coach") ||
        concept.contains("entren")
    if (isWidaxPerf) return company == EcosystemCompany.WIDAX_PERFORMANCE

    // Envíos, Arriendo, Envases, Fragancias & general boutique ops belong to ESENZA
    return company == EcosystemCompany.ESENZA
}
