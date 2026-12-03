package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.EsenzaDataStore
import com.example.data.local.EsenzaDatabase
import com.example.data.model.ProductUniverse
import com.example.data.repository.EsenzaRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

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
                EsenzaDatabase.getInstance(context).cartDao().clearAll()
            }
        }
    }

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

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
        // Switch directly to Admin Panel via top segmented switcher
        composeRule.onNodeWithTag("switcher_admin_panel").assertIsDisplayed().performClick()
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
        composeRule.onNodeWithTag("switcher_fragrance_catalog").assertIsDisplayed().performClick()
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
}
