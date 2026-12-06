package com.example

import android.content.Context
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.EsenzaDataStore
import com.example.data.local.EsenzaDatabase
import com.example.data.model.AdminAlertCategory
import com.example.data.model.EcosystemCompany
import com.example.data.model.ProductUniverse
import com.example.data.repository.EsenzaRepository
import com.example.ui.components.AdminScreen
import com.example.ui.components.LaunchSplashIntro
import com.example.ui.screens.HomeScreen
import com.example.ui.state.EsenzaUiState
import com.example.ui.state.EsenzaViewModel
import com.example.ui.theme.EsenzaTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h914dp")
class AdminEcosystemRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createTestViewModel(
        repository: EsenzaRepository,
        store: ViewModelStore,
    ): EsenzaViewModel {
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return EsenzaViewModel(repository, enableTicker = false) as T
            }
        }
        return ViewModelProvider(store, factory)[EsenzaViewModel::class.java]
    }

    private fun awaitUiState(
        timeoutMs: Long = 5_000L,
        provider: () -> EsenzaUiState,
        predicate: (EsenzaUiState) -> Boolean,
    ): EsenzaUiState {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idle()
            val current = provider()
            if (predicate(current)) return current
            Thread.sleep(15L)
        }
        val last = provider()
        error("Timed out awaiting UI state after ${timeoutMs}ms; last=$last")
    }

    @Test
    fun `centralized state switches scoped catalog finance and company profiles by ecosystem`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, EsenzaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val store = ViewModelStore()
        val testScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        var latestState = EsenzaUiState()
        try {
            val repository = EsenzaRepository(db, EsenzaDataStore(context))
            runBlocking(Dispatchers.IO) {
                repository.setAdminSelectedCompanyName(EcosystemCompany.ALL.name)
                repository.setAdminSelectedTabName("STORE")
                repository.initializeDefaults()
            }
            val viewModel = createTestViewModel(repository, store)
            testScope.launch { viewModel.uiState.collect { latestState = it } }

            val allState = awaitUiState(provider = { latestState }) { it.products.isNotEmpty() }
            assertEquals(EcosystemCompany.ALL, allState.adminSelectedCompany)
            assertEquals(15, allState.adminScopedProducts.size)
            assertEquals(5, allState.financeSummary.skuMonthlyTrends.size)

            viewModel.selectAdminCompany(EcosystemCompany.DRAKO)
            val drakoState = awaitUiState(provider = { latestState }) {
                it.adminSelectedCompany == EcosystemCompany.DRAKO
            }
            assertEquals(6, drakoState.adminScopedProducts.size)
            assertTrue(drakoState.adminScopedProducts.all { it.universe == ProductUniverse.SUPPLEMENT })
            assertTrue(drakoState.financeSummary.totalIncomeCop < allState.financeSummary.totalIncomeCop)
            assertTrue(drakoState.financeSummary.skuMonthlyTrends.all { it.sku.startsWith("DRK-") && it.points.size == 6 })

            // Scoped expense added while DRAKO is selected must appear under DRAKO only
            viewModel.addExpense("Lote Creatina", "Otros", 45_000L)
            val drakoWithExpense = awaitUiState(provider = { latestState }) { state ->
                state.adminScopedExpenses.any { it.concept == "Lote Creatina" }
            }
            assertTrue(drakoWithExpense.adminScopedExpenses.any { it.concept == "Lote Creatina" })

            viewModel.selectAdminCompany(EcosystemCompany.ESENZA)
            val esenzaState = awaitUiState(provider = { latestState }) {
                it.adminSelectedCompany == EcosystemCompany.ESENZA
            }
            assertEquals(6, esenzaState.adminScopedProducts.size)
            assertTrue(esenzaState.adminScopedProducts.all { it.universe == ProductUniverse.FRAGRANCE })
            assertTrue(esenzaState.adminScopedExpenses.none { it.concept == "Lote Creatina" })
            assertTrue(esenzaState.financeSummary.skuMonthlyTrends.all { it.sku.startsWith("ESZ-") && it.points.size == 6 })

            viewModel.selectAdminCompany(EcosystemCompany.WIDAX_PERFORMANCE)
            val perfState = awaitUiState(provider = { latestState }) {
                it.adminSelectedCompany == EcosystemCompany.WIDAX_PERFORMANCE
            }
            assertEquals(3, perfState.adminScopedProducts.size)
            assertTrue(perfState.adminScopedProducts.all { it.universe == ProductUniverse.TRAINING })

            viewModel.updateCompanyProfile(EcosystemCompany.DRAKO) {
                it.copy(publicName = "DRAKO Pro Nutrition")
            }
            viewModel.selectAdminCompany(EcosystemCompany.DRAKO)
            val updatedDrako = awaitUiState(provider = { latestState }) {
                it.activeAdminCompanyProfile.publicName == "DRAKO Pro Nutrition"
            }
            assertEquals("DRAKO Pro Nutrition", updatedDrako.activeAdminCompanyProfile.publicName)
        } finally {
            testScope.cancel()
            store.clear()
            db.close()
        }
    }

    @Test
    fun `unlocked admin ecosystem selector switches views and data between drako esenza and widax performance`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, EsenzaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val store = ViewModelStore()
        val repository = EsenzaRepository(db, EsenzaDataStore(context))
        runBlocking(Dispatchers.IO) {
            repository.setAdminSelectedCompanyName(EcosystemCompany.ALL.name)
            repository.setAdminSelectedTabName("STORE")
            repository.initializeDefaults()
        }
        val viewModel = createTestViewModel(repository, store)
        var openedPublicCompany: EcosystemCompany? = null

        try {
            composeRule.setContent {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                EsenzaTheme(accentHex = state.storeConfig.accentHex) {
                    AdminScreen(
                        state = state,
                        viewModel = viewModel,
                        onGoToFragranceCatalog = {},
                        onOpenEcosystemPublicView = { openedPublicCompany = it },
                        onLockAndExit = {},
                    )
                }
            }

            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                viewModel.uiState.value.products.isNotEmpty()
            }

            // Unlock admin panel
            composeRule.onNodeWithTag("admin_pin_input").performScrollTo().performTextReplacement("2398")
            composeRule.onNodeWithTag("admin_pin_submit").performScrollTo().performClick()

            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                composeRule.onAllNodesWithTag("admin_ecosystem_selector").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("admin_ecosystem_selector").assertIsDisplayed()
            composeRule.onNodeWithTag("admin_multicompany_overview").assertExists()
            composeRule.onNodeWithTag("admin_overview_drako").assertExists()
            composeRule.onNodeWithTag("admin_overview_esenza").assertExists()
            composeRule.onNodeWithTag("admin_overview_widax_performance").assertExists()

            // Select DRAKO and verify Company Profile editor appears in Store tab
            composeRule.onNodeWithTag("admin_eco_drako").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                composeRule.onAllNodesWithTag("admin_company_name_input").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("admin_company_name_input").assertTextContains("DRAKO Suplementos")

            // Switch to Catalog tab and toggle DRAKO -> ESENZA
            composeRule.onNodeWithTag("admin_tab_catalog").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                composeRule.onAllNodesWithTag("admin_catalog_scope_label").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("admin_catalog_scope_label")
                .assertTextContains("DRAKO Suplementos · 6 productos en división")

            composeRule.onNodeWithTag("admin_eco_esenza").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                viewModel.uiState.value.adminSelectedCompany == EcosystemCompany.ESENZA
            }
            composeRule.onNodeWithTag("admin_catalog_scope_label")
                .assertTextContains("ESENZA Parfums · 6 productos en división")

            // Switch to Finance tab and select WIDAX Performance
            composeRule.onNodeWithTag("admin_tab_finance").performScrollTo().performClick()
            composeRule.onNodeWithTag("admin_eco_widax_performance").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                composeRule.onAllNodesWithTag("admin_finance_scope_label").fetchSemanticsNodes().isNotEmpty() &&
                    viewModel.uiState.value.adminSelectedCompany == EcosystemCompany.WIDAX_PERFORMANCE
            }
            composeRule.onNodeWithTag("admin_finance_scope_label")
                .assertTextContains("WIDAX Performance · Últimos 14 días")
            val widaxTrends = viewModel.uiState.value.financeSummary.skuMonthlyTrends
            assertTrue(widaxTrends.isNotEmpty())
            assertTrue(widaxTrends.all { it.sku.startsWith("WDX-") && it.points.size == 6 })
            composeRule.onNodeWithTag("admin_sales_by_sku_chart").performScrollTo().assertIsDisplayed()

            // Verify "Vista pública" button passes active ecosystem company
            composeRule.onNodeWithTag("admin_eco_open_public").performScrollTo().performClick()
            assertEquals(EcosystemCompany.WIDAX_PERFORMANCE, openedPublicCompany)
        } finally {
            store.clear()
            db.close()
        }
    }

    @Test
    fun `unified admin sidebar switches brand catalogs in real time and persists header branding`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, EsenzaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val dataStore = EsenzaDataStore(context)
        val firstStore = ViewModelStore()
        val secondStore = ViewModelStore()
        val repository = EsenzaRepository(db, dataStore)
        runBlocking(Dispatchers.IO) {
            repository.setAdminSelectedCompanyName(EcosystemCompany.ALL.name)
            repository.setAdminSelectedTabName("STORE")
            repository.initializeDefaults()
        }
        val firstVm = createTestViewModel(repository, firstStore)

        try {
            composeRule.setContent {
                val state by firstVm.uiState.collectAsStateWithLifecycle()
                EsenzaTheme(accentHex = state.effectiveHeaderAccentHex) {
                    AdminScreen(
                        state = state,
                        viewModel = firstVm,
                        onGoToFragranceCatalog = {},
                        onOpenEcosystemPublicView = {},
                        onLockAndExit = {},
                    )
                }
            }

            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                firstVm.uiState.value.products.isNotEmpty()
            }

            // Unlock admin panel
            composeRule.onNodeWithTag("admin_pin_input").performScrollTo().performTextReplacement("2398")
            composeRule.onNodeWithTag("admin_pin_submit").performScrollTo().performClick()

            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                composeRule.onAllNodesWithTag("admin_persisting_header").fetchSemanticsNodes().isNotEmpty()
            }

            // Open unified admin navigation sidebar on compact width
            composeRule.onNodeWithTag("admin_sidebar_toggle").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                composeRule.onAllNodesWithTag("admin_unified_sidebar").fetchSemanticsNodes().isNotEmpty()
            }

            // Click DRAKO brand catalog inside unified sidebar -> switches to DRAKO + Catalog tab
            composeRule.onNodeWithTag("admin_sidebar_brand_drako").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                firstVm.uiState.value.adminSelectedCompany == EcosystemCompany.DRAKO &&
                    composeRule.onAllNodesWithTag("admin_catalog_scope_label").fetchSemanticsNodes().isNotEmpty()
            }
            assertEquals("DRAKO", firstVm.uiState.value.effectiveHeaderBrandName)
            assertEquals("#C95D5D", firstVm.uiState.value.effectiveHeaderAccentHex)
            composeRule.onNodeWithTag("admin_persisting_header_title").assertTextContains("DRAKO Suplementos")
            composeRule.onNodeWithTag("admin_catalog_scope_label")
                .assertTextContains("DRAKO Suplementos · 6 productos en división")

            // Re-open unified sidebar and switch to WIDAX Performance catalog
            composeRule.onNodeWithTag("admin_sidebar_toggle").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                composeRule.onAllNodesWithTag("admin_sidebar_brand_widax_performance").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("admin_sidebar_brand_widax_performance").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                firstVm.uiState.value.adminSelectedCompany == EcosystemCompany.WIDAX_PERFORMANCE
            }
            assertEquals("WIDAX", firstVm.uiState.value.effectiveHeaderBrandName)
            assertEquals("#4CA67A", firstVm.uiState.value.effectiveHeaderAccentHex)
            composeRule.onNodeWithTag("admin_persisting_header_title").assertTextContains("WIDAX Performance")

            // Verify DataStore persistence across a fresh ViewModel instance
            val persistedVm = createTestViewModel(repository, secondStore)
            val testScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
            var restored = EsenzaUiState()
            val collectJob = testScope.launch { persistedVm.uiState.collect { restored = it } }
            try {
                val restoredState = awaitUiState(provider = { restored }) {
                    it.adminSelectedCompany == EcosystemCompany.WIDAX_PERFORMANCE
                }
                assertEquals("WIDAX", restoredState.effectiveHeaderBrandName)
                assertEquals("#4CA67A", restoredState.effectiveHeaderAccentHex)
            } finally {
                collectJob.cancel()
                testScope.cancel()
            }
        } finally {
            runBlocking(Dispatchers.IO) {
                repository.setAdminSelectedCompanyName(EcosystemCompany.ALL.name)
                repository.setAdminSelectedTabName("STORE")
            }
            firstStore.clear()
            secondStore.clear()
            db.close()
        }
    }

    @Test
    fun `universal product edit delete esenza presentation photo and no footer admin button`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, EsenzaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val store = ViewModelStore()
        val testScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        var latestState = EsenzaUiState()
        try {
            val repository = EsenzaRepository(db, EsenzaDataStore(context))
            runBlocking(Dispatchers.IO) {
                repository.setAdminSelectedCompanyName(EcosystemCompany.ESENZA.name)
                repository.setAdminSelectedTabName("CATALOG")
                repository.initializeDefaults()
            }
            val viewModel = createTestViewModel(repository, store)
            testScope.launch { viewModel.uiState.collect { latestState = it } }

            val seeded = awaitUiState(provider = { latestState }) { it.products.size == 15 }
            val noir = seeded.products.first { it.id == "frag_noir_absolu" }
            assertTrue(noir.exactMeasures.contains("28% Extrait"))

            // Edit built-in product name and exactMeasures
            viewModel.updateProduct(
                noir.copy(
                    name = "Noir Absolu Edición Prive",
                    exactMeasures = "30% Extrait · 50 ml (1.7 fl oz · 700 sprays)",
                )
            )
            val afterEdit = awaitUiState(provider = { latestState }) { state ->
                state.products.any {
                    it.id == "frag_noir_absolu" &&
                        it.name == "Noir Absolu Edición Prive" &&
                        it.exactMeasures.contains("30% Extrait")
                }
            }
            assertEquals(15, afterEdit.products.size)

            // Mount presentation-specific photo on 50 ml slot (index 2)
            viewModel.updateProductPresentationPhoto("frag_noir_absolu", 2, "file:///tmp/noir_50ml.jpg")
            val afterPresPhoto = awaitUiState(provider = { latestState }) { state ->
                val prod = state.products.firstOrNull { it.id == "frag_noir_absolu" }
                prod != null && prod.sizes.getOrNull(2)?.imageUri == "file:///tmp/noir_50ml.jpg"
            }
            assertEquals(
                "file:///tmp/noir_50ml.jpg",
                afterPresPhoto.products.first { it.id == "frag_noir_absolu" }.sizes[2].imageUri,
            )

            // Delete a built-in product cleanly
            viewModel.deleteProduct("sup_shaker")
            val afterDelete = awaitUiState(provider = { latestState }) { state ->
                state.products.none { it.id == "sup_shaker" }
            }
            assertEquals(14, afterDelete.products.size)

            // Render HomeScreen and assert bottom footer_admin_button was removed
            composeRule.setContent {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                EsenzaTheme(accentHex = state.storeConfig.accentHex) {
                    HomeScreen(state = state, viewModel = viewModel)
                }
            }
            composeRule.waitForIdle()
            assertEquals(
                0,
                composeRule.onAllNodesWithTag("footer_admin_button").fetchSemanticsNodes().size,
            )
        } finally {
            testScope.cancel()
            store.clear()
            db.close()
        }
    }

    @Test
    fun `sku field seeds persists filters and updates cleanly from admin edit modal`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, EsenzaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val store = ViewModelStore()
        val repository = EsenzaRepository(db, EsenzaDataStore(context))
        runBlocking(Dispatchers.IO) {
            repository.setAdminSelectedCompanyName(EcosystemCompany.ESENZA.name)
            repository.setAdminSelectedTabName("CATALOG")
            repository.initializeDefaults()
        }
        val viewModel = createTestViewModel(repository, store)

        try {
            composeRule.setContent {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                EsenzaTheme(accentHex = state.storeConfig.accentHex) {
                    AdminScreen(
                        state = state,
                        viewModel = viewModel,
                        onGoToFragranceCatalog = {},
                        onOpenEcosystemPublicView = {},
                        onLockAndExit = {},
                    )
                }
            }

            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                viewModel.uiState.value.products.size == 15
            }

            val seededProducts = viewModel.uiState.value.products
            assertEquals("ESZ-FRG-001", seededProducts.first { it.id == "frag_noir_absolu" }.sku)
            assertEquals("DRK-SUP-001", seededProducts.first { it.id == "sup_whey_gold" }.sku)
            assertEquals("WDX-TRN-001", seededProducts.first { it.id == "trn_esencia_4s" }.sku)

            // Verify catalog search matches by SKU
            viewModel.updateSearchQuery("ESZ-FRG-002")
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                viewModel.uiState.value.filteredProducts.map { it.id } == listOf("frag_oud_royale")
            }
            viewModel.updateSearchQuery("")

            // Unlock admin panel
            composeRule.onNodeWithTag("admin_pin_input").performScrollTo().performTextReplacement("2398")
            composeRule.onNodeWithTag("admin_pin_submit").performScrollTo().performClick()

            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                composeRule.onAllNodesWithTag("admin_edit_frag_noir_absolu").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("admin_item_meta_frag_noir_absolu").assertTextContains("ESZ-FRG-001", substring = true)

            // Open edit modal and verify SKU is displayed and editable
            composeRule.onNodeWithTag("admin_edit_frag_noir_absolu").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                composeRule.onAllNodesWithTag("admin_edit_sku_input").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("admin_edit_sku_input").assertTextContains("ESZ-FRG-001")
            composeRule.onNodeWithTag("admin_edit_sku_input").performScrollTo().performTextReplacement("ESZ-LUX-999")
            composeRule.onNodeWithTag("admin_edit_save_button").performScrollTo().performClick()

            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                viewModel.uiState.value.products.firstOrNull { it.id == "frag_noir_absolu" }?.sku == "ESZ-LUX-999"
            }

            // Filter admin inventory by updated SKU
            composeRule.onNodeWithTag("admin_inventory_search_input").performScrollTo().performTextReplacement("ESZ-LUX-999")
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("admin_item_meta_frag_noir_absolu").assertTextContains("ESZ-LUX-999", substring = true)
        } finally {
            runBlocking(Dispatchers.IO) {
                repository.setAdminSelectedCompanyName(EcosystemCompany.ALL.name)
                repository.setAdminSelectedTabName("STORE")
            }
            store.clear()
            db.close()
        }
    }

    @Test
    fun `fcm admin notifications record sales and inventory alerts and respect topic preferences`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, EsenzaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val store = ViewModelStore()
        val repository = EsenzaRepository(db, EsenzaDataStore(context))
        runBlocking(Dispatchers.IO) {
            repository.setAdminSelectedCompanyName(EcosystemCompany.ALL.name)
            repository.setAdminSelectedTabName("STORE")
            repository.clearAdminAlerts()
            repository.setAdminPushPreference(AdminAlertCategory.SALE, true)
            repository.setAdminPushPreference(AdminAlertCategory.INVENTORY, true)
            repository.initializeDefaults()
        }
        val viewModel = createTestViewModel(repository, store)

        try {
            composeRule.setContent {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                EsenzaTheme(accentHex = state.storeConfig.accentHex) {
                    AdminScreen(
                        state = state,
                        viewModel = viewModel,
                        onGoToFragranceCatalog = {},
                        onOpenEcosystemPublicView = {},
                        onLockAndExit = {},
                    )
                }
            }

            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                viewModel.uiState.value.products.size == 15
            }

            // Submit a simulated order -> must log SALE alert
            val noir = viewModel.uiState.value.products.first { it.id == "frag_noir_absolu" }
            viewModel.addToCart(noir, "50 ml", 110_000L, 1)
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                viewModel.uiState.value.cartCount == 1
            }
            viewModel.submitOrder("Laura Gómez", "3001234567", "Medellín", "Cra 43A #10", "Tarjeta crédito/débito")
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                viewModel.uiState.value.adminAlerts.any { it.category == AdminAlertCategory.SALE }
            }

            // Toggle availability -> must log INVENTORY alert
            viewModel.toggleProductAvailability(noir)
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                viewModel.uiState.value.adminAlerts.any {
                    it.category == AdminAlertCategory.INVENTORY && it.sku == "ESZ-FRG-001"
                }
            }
            assertTrue(viewModel.uiState.value.unreadAdminAlertsCount >= 2)

            // Unlock admin and inspect FCM center card + unread badge
            composeRule.onNodeWithTag("admin_pin_input").performScrollTo().performTextReplacement("2398")
            composeRule.onNodeWithTag("admin_pin_submit").performScrollTo().performClick()

            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                composeRule.onAllNodesWithTag("admin_unread_alerts_badge").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("admin_fcm_center_card").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("admin_fcm_switch_sales").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("admin_fcm_switch_inventory").performScrollTo().assertIsDisplayed()

            // Disable inventory push topic -> next inventory mutation should not append alert
            viewModel.toggleAdminPushPreference(AdminAlertCategory.INVENTORY, false, context = null)
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                !viewModel.uiState.value.adminPushConfig.inventoryAlertsEnabled
            }
            val countBeforeMutedUpdate = viewModel.uiState.value.adminAlerts.size
            val drako = viewModel.uiState.value.products.first { it.id == "sup_creatina" }
            viewModel.updateProduct(drako.copy(name = "Creatina Pro Test"))
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                viewModel.uiState.value.products.first { it.id == "sup_creatina" }.name == "Creatina Pro Test"
            }
            assertEquals(countBeforeMutedUpdate, viewModel.uiState.value.adminAlerts.size)

            // Mark alerts read clears unread count badge
            composeRule.onNodeWithTag("admin_unread_alerts_badge").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                viewModel.uiState.value.unreadAdminAlertsCount == 0
            }
        } finally {
            runBlocking(Dispatchers.IO) {
                repository.clearAdminAlerts()
                repository.setAdminPushPreference(AdminAlertCategory.SALE, true)
                repository.setAdminPushPreference(AdminAlertCategory.INVENTORY, true)
            }
            store.clear()
            db.close()
        }
    }

    @Test
    fun `launch splash intro renders logo stage and dismisses on skip tap`() {
        var finished = false
        composeRule.setContent {
            EsenzaTheme {
                LaunchSplashIntro(
                    autoDismissMillis = 0L,
                    onFinished = { finished = true },
                )
            }
        }

        composeRule.onNodeWithTag("launch_splash_container").assertIsDisplayed()
        composeRule.onNodeWithTag("launch_splash_skip").assertIsDisplayed().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            shadowOf(Looper.getMainLooper()).idle()
            finished
        }
        assertTrue(finished)
    }
}
