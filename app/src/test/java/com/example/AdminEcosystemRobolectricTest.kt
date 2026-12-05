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
import com.example.data.model.EcosystemCompany
import com.example.data.model.ProductUniverse
import com.example.data.repository.EsenzaRepository
import com.example.ui.components.AdminScreen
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
            runBlocking(Dispatchers.IO) { repository.initializeDefaults() }
            val viewModel = createTestViewModel(repository, store)
            testScope.launch { viewModel.uiState.collect { latestState = it } }

            val allState = awaitUiState(provider = { latestState }) { it.products.isNotEmpty() }
            assertEquals(EcosystemCompany.ALL, allState.adminSelectedCompany)
            assertEquals(15, allState.adminScopedProducts.size)

            viewModel.selectAdminCompany(EcosystemCompany.DRAKO)
            val drakoState = awaitUiState(provider = { latestState }) {
                it.adminSelectedCompany == EcosystemCompany.DRAKO
            }
            assertEquals(6, drakoState.adminScopedProducts.size)
            assertTrue(drakoState.adminScopedProducts.all { it.universe == ProductUniverse.SUPPLEMENT })
            assertTrue(drakoState.financeSummary.totalIncomeCop < allState.financeSummary.totalIncomeCop)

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
        runBlocking(Dispatchers.IO) { repository.initializeDefaults() }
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

            // Verify "Vista pública" button passes active ecosystem company
            composeRule.onNodeWithTag("admin_eco_open_public").performScrollTo().performClick()
            assertEquals(EcosystemCompany.WIDAX_PERFORMANCE, openedPublicCompany)
        } finally {
            store.clear()
            db.close()
        }
    }
}
