package com.example

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.performTextReplacement
import com.example.data.local.EsenzaDataStore
import com.example.data.local.EsenzaDatabase
import com.example.data.model.EcosystemCompany
import com.example.data.model.ProductUniverse
import com.example.data.model.UserAccountDetails
import com.example.data.repository.EsenzaRepository
import com.example.ui.state.AdminTab
import com.example.ui.state.EsenzaViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import android.os.Looper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule(order = 0)
    val firebaseInitRule = object : ExternalResource() {
        override fun before() {
            val context = ApplicationProvider.getApplicationContext<Context>()
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context) ?: FirebaseApp.initializeApp(
                    context,
                    FirebaseOptions.Builder()
                        .setApplicationId("1:795899178884:android:8b4ac8fd96befcda57f7d1")
                        .setApiKey("test-api-key")
                        .setProjectId("gen-lang-client-0228797117")
                        .build(),
                )
            }
            runBlocking {
                val db = EsenzaDatabase.getInstance(context)
                db.cartDao().clearAll()
                db.wishlistDao().clearAll()
            }
        }
    }

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun dismissLaunchIntroIfPresent() {
        composeRule.waitForIdle()
        if (composeRule.onAllNodesWithTag("launch_splash_skip").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("launch_splash_skip").performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                shadowOf(Looper.getMainLooper()).idle()
                composeRule.onAllNodesWithTag("launch_splash_container").fetchSemanticsNodes().isEmpty()
            }
        }
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ESENZA", appName)
    }

    @Test
    fun `home screen is visible to guests on launch and gates checkout behind google sign in`() {
        composeRule.waitForIdle()
        // Guests immediately see the home screen without being blocked by login
        composeRule.onNodeWithTag("hero_explore_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Wait until catalog LazyVerticalGrid opens, then scroll down to Noir Absolu
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("catalog_lazy_grid").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("catalog_lazy_grid")
            .performScrollToNode(hasTestTag("product_card_frag_noir_absolu"))

        // Open product detail and tap "Pedir ahora" as a guest
        composeRule.onNodeWithTag("product_card_frag_noir_absolu").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("detail_buy_now_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("detail_buy_now_button").performScrollTo().performClick()

        // Guest is prompted to sign in with Google before placing the order
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("google_sign_in_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `navigation switches smoothly between fragrance catalog and admin panel`() {
        composeRule.waitForIdle()
        // Switch directly to Admin Panel via top admin icon button
        composeRule.onNodeWithTag("top_admin_button").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("admin_pin_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("admin_pin_input").assertIsDisplayed()

        // Switch from Admin Panel directly to Fragrance Catalog via Admin header pill
        composeRule.onNodeWithTag("admin_to_catalog_button").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("catalog_lazy_grid").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("catalog_admin_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("catalog_lazy_grid")
            .performScrollToNode(hasTestTag("product_card_frag_noir_absolu"))
        composeRule.onNodeWithTag("product_card_frag_noir_absolu").assertIsDisplayed()

        // Toggle back to Admin Panel using top bar action button
        composeRule.onNodeWithTag("top_admin_button").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("admin_pin_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("admin_pin_input").assertIsDisplayed()
    }

    @Test
    fun `clicking grid item opens detail view with full info and add to cart button`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_catalog").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("catalog_lazy_grid").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("catalog_lazy_grid")
            .performScrollToNode(hasTestTag("product_card_frag_noir_absolu"))
        composeRule.onNodeWithTag("product_card_frag_noir_absolu").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("product_detail_view").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("detail_hero_image").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_description").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("detail_add_button").performScrollTo().assertIsDisplayed().performClick()

        // Detail closes back to catalog after adding item to cart
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("product_detail_view").fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun `room stores boutique products offline and supports updates`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, EsenzaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = EsenzaRepository(db, EsenzaDataStore(context))
            repository.initializeDefaults()

            val seeded = repository.catalogProducts.first()
            assertEquals(15, seeded.size)
            assertTrue(seeded.any { it.name == "Noir Absolu" && it.sizes.size == 4 })

            repository.addCustomProduct(
                name = "Elixir Dorado",
                universe = ProductUniverse.FRAGRANCE,
                categoryLabel = "EDICIÓN LIMITADA",
                description = "Fragancia offline de prueba",
                priceCop = 165_000L,
                badgeTag = "Nuevo",
                imageUri = "file:///data/user/0/com.example/files/product_photos/elixir.jpg",
            )
            val afterInsert = repository.catalogProducts.first()
            assertEquals(16, afterInsert.size)
            assertTrue(
                afterInsert.any {
                    it.name == "Elixir Dorado" &&
                        it.basePriceCop == 165_000L &&
                        it.imageUri == "file:///data/user/0/com.example/files/product_photos/elixir.jpg"
                }
            )

            val target = afterInsert.first { it.id == "frag_noir_absolu" }
            repository.setProductAvailability(target.id, available = false, featured = true)
            repository.updateProductPhoto(target.id, "file:///data/user/0/com.example/files/product_photos/noir.jpg")
            val afterToggle = repository.catalogProducts.first()
            val updatedNoir = afterToggle.first { it.id == "frag_noir_absolu" }
            assertFalse(updatedNoir.isAvailable)
            assertEquals("file:///data/user/0/com.example/files/product_photos/noir.jpg", updatedNoir.imageUri)
        } finally {
            db.close()
        }
    }

    @Test
    fun `top account button opens profile screen for guests`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("top_account_button").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("profile_guest_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("profile_google_sign_in_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("profile_back_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("hero_explore_button").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun `repository persists and updates user account details cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, EsenzaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = EsenzaRepository(db, EsenzaDataStore(context))
            repository.initializeDefaults()

            val expected = UserAccountDetails(
                fullName = "Camila Restrepo",
                phone = "+57 300 555 1234",
                city = "Bogotá",
                address = "Calle 93 #12-45",
                preferredPaymentMethod = "Nequi / Bancolombia",
            )
            repository.updateUserAccountDetails(expected)

            val saved = repository.userAccountDetails.first()
            assertEquals("Camila Restrepo", saved.fullName)
            assertEquals("+57 300 555 1234", saved.phone)
            assertEquals("Bogotá", saved.city)
            assertEquals("Calle 93 #12-45", saved.address)
            assertEquals("Nequi / Bancolombia", saved.preferredPaymentMethod)
        } finally {
            db.close()
        }
    }

    @Test
    fun `wishlist table stores full product info when toggled via repository`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, EsenzaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = EsenzaRepository(db, EsenzaDataStore(context))
            repository.initializeDefaults()

            val added = repository.toggleFavorite("frag_oud_royale")
            assertTrue(added)
            assertTrue(db.wishlistDao().isInWishlist("frag_oud_royale"))

            val wishlistRows = repository.wishlistItems.first()
            assertEquals(1, wishlistRows.size)
            assertEquals("frag_oud_royale", wishlistRows.first().productId)
            assertEquals("Oud Royale", wishlistRows.first().productName)
            assertEquals(40_000L, wishlistRows.first().basePriceCop)

            val catalogItem = repository.catalogProducts.first().first { it.id == "frag_oud_royale" }
            assertTrue(catalogItem.isFavorite)

            val removed = repository.toggleFavorite("frag_oud_royale")
            assertFalse(removed)
            assertFalse(db.wishlistDao().isInWishlist("frag_oud_royale"))
            assertTrue(repository.wishlistItems.first().isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun `tapping heart icon on catalog grid item saves product to local room wishlist table`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_catalog").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("catalog_lazy_grid").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("catalog_lazy_grid")
            .performScrollToNode(hasTestTag("product_card_frag_noir_absolu"))
        composeRule.onNodeWithTag("fav_btn_frag_noir_absolu").assertIsDisplayed().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            shadowOf(Looper.getMainLooper()).idle()
            runBlocking {
                EsenzaDatabase.getInstance(context).wishlistDao().isInWishlist("frag_noir_absolu")
            }
        }

        val savedRows = runBlocking {
            EsenzaDatabase.getInstance(context).wishlistDao().observeWishlist().first()
        }
        assertEquals(1, savedRows.size)
        assertEquals("Noir Absolu", savedRows.first().productName)

        // Filter catalog by Wishlist pill and verify product renders
        composeRule.onNodeWithTag("catalog_lazy_grid")
            .performScrollToNode(hasTestTag("filter_wishlist_pill"))
        composeRule.onNodeWithTag("filter_wishlist_pill").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            shadowOf(Looper.getMainLooper()).idle()
            composeRule.onAllNodesWithText("Tu Wishlist").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("catalog_lazy_grid")
            .performScrollToNode(hasTestTag("product_card_frag_noir_absolu"))
        composeRule.onNodeWithTag("product_card_frag_noir_absolu").assertIsDisplayed()

        // Tap heart again to remove from Room wishlist table
        composeRule.onNodeWithTag("fav_btn_frag_noir_absolu").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            shadowOf(Looper.getMainLooper()).idle()
            runBlocking {
                !EsenzaDatabase.getInstance(context).wishlistDao().isInWishlist("frag_noir_absolu")
            }
        }
    }

    @Test
    fun `selecting two products via compare buttons opens side by side comparison modal`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_catalog").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("catalog_lazy_grid").fetchSemanticsNodes().isNotEmpty()
        }

        fun scrollGridButtonIntoView(cardTag: String, btnTag: String) {
            composeRule.onNodeWithTag("catalog_lazy_grid")
                .performScrollToNode(hasTestTag(cardTag))
            composeRule.waitForIdle()
            repeat(6) {
                val displayed = runCatching {
                    composeRule.onNodeWithTag(btnTag).assertIsDisplayed()
                }.isSuccess
                val dockTop = composeRule.onAllNodesWithTag("floating_compare_dock")
                    .fetchSemanticsNodes()
                    .firstOrNull()
                    ?.boundsInRoot
                    ?.top
                val btnCenterY = composeRule.onAllNodesWithTag(btnTag)
                    .fetchSemanticsNodes()
                    .firstOrNull()
                    ?.boundsInRoot
                    ?.center
                    ?.y
                val clearOfDock = dockTop == null || (btnCenterY != null && btnCenterY < dockTop - 8f)
                if (displayed && clearOfDock) return
                composeRule.onNodeWithTag("catalog_lazy_grid").performTouchInput {
                    val start = center
                    down(start)
                    moveTo(Offset(start.x, start.y - 80f))
                    moveTo(Offset(start.x, start.y - 110f))
                    up()
                }
                composeRule.waitForIdle()
            }
            composeRule.onNodeWithTag(btnTag).assertIsDisplayed()
        }

        scrollGridButtonIntoView("product_card_frag_noir_absolu", "compare_btn_frag_noir_absolu")
        composeRule.onNodeWithTag("compare_btn_frag_noir_absolu").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            shadowOf(Looper.getMainLooper()).idle()
            composeRule.onAllNodesWithTag("floating_compare_dock").fetchSemanticsNodes().isNotEmpty()
        }

        scrollGridButtonIntoView("product_card_frag_oud_royale", "compare_btn_frag_oud_royale")
        composeRule.onNodeWithTag("compare_btn_frag_oud_royale").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            shadowOf(Looper.getMainLooper()).idle()
            composeRule.onAllNodesWithTag("compare_modal").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("compare_modal").assertIsDisplayed()
        composeRule.onNodeWithTag("compare_col_0").assertIsDisplayed()
        composeRule.onNodeWithTag("compare_col_1").assertIsDisplayed()
        composeRule.onNodeWithText("COMPARATIVA TÉCNICA").assertIsDisplayed()
        composeRule.onNodeWithText("PRECIO Y PRESENTACIONES").assertIsDisplayed()
        composeRule.onNodeWithText("FICHA TÉCNICA Y RENDIMIENTO").assertExists()

        composeRule.onNodeWithTag("compare_swap_button").performClick()
        composeRule.onNodeWithTag("compare_close_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("compare_modal").fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun `widax group whatsapp community card is accessible on orders screen`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_orders").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("orders_lazy_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("orders_lazy_list")
            .performScrollToNode(hasTestTag("widax_community_card"))
        composeRule.onNodeWithTag("widax_community_card").assertIsDisplayed()
        composeRule.onNodeWithTag("orders_lazy_list")
            .performScrollToNode(hasTestTag("widax_community_join_button"))
        composeRule.onNodeWithTag("widax_community_join_button").assertExists()
    }

    @Test
    fun `admin lock screen never exposes password hint in ui`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("top_admin_button").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("admin_pin_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("admin_pin_input").assertIsDisplayed()
        composeRule.onAllNodesWithText("2398", substring = true).fetchSemanticsNodes().let {
            assertTrue("Admin password must never be shown in UI", it.isEmpty())
        }
    }

    @Test
    fun `home screen hides multiempresa hub from public visitors`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hero_explore_button").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("widax_meta_hub").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("META MULTI-EMPRESA", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Empresas unidas", substring = true).fetchSemanticsNodes().isEmpty())
    }
}
