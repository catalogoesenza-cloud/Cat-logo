package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import com.example.data.model.OrderRecord
import com.example.data.model.UserAccountDetails
import com.example.ui.screens.ProfileContent
import com.example.ui.state.EsenzaUiState
import com.example.ui.theme.EsenzaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h914dp")
class ProfileScreenRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `logged in profile displays order history and saves updated account details`() {
        var savedDetails: UserAccountDetails? = null
        var signedOut = false

        val sampleOrder = OrderRecord(
            id = 701L,
            customerName = "Mateo Valencia",
            customerPhone = "+57 310 123 4567",
            city = "Medellín",
            address = "Cra 43A #10-20",
            paymentMethod = "Nequi / Bancolombia",
            itemsSummary = "Noir Absolu (30 ml) x1",
            subtotalCop = 150_000L,
            discountCop = 0L,
            shippingCop = 0L,
            totalCop = 150_000L,
            createdAtMillis = 1_760_000_000_000L,
            status = "Confirmado",
        )

        val state = EsenzaUiState(
            orders = listOf(sampleOrder),
            userAccountDetails = UserAccountDetails(
                fullName = "Mateo Valencia",
                phone = "+57 310 123 4567",
                city = "Medellín",
                address = "Cra 43A #10-20",
                preferredPaymentMethod = "Pago contra entrega",
            ),
        )

        composeRule.setContent {
            EsenzaTheme {
                ProfileContent(
                    state = state,
                    isAuthenticated = true,
                    accountDisplayName = "Mateo Valencia",
                    accountEmail = "mateo@esenza.co",
                    accountPhotoUri = null,
                    isSigningIn = false,
                    authError = null,
                    onSignInClick = {},
                    onSaveAccountDetails = { savedDetails = it },
                    onReorder = {},
                    onSignOut = { signedOut = true },
                    onExploreCatalog = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithTag("profile_header_card").assertIsDisplayed()
        composeRule.onAllNodesWithText("mateo@esenza.co")[0].assertIsDisplayed()

        // Scroll to account details editor, update fields, then scroll directly to save button and save
        composeRule.onNodeWithTag("profile_scroll_list")
            .performScrollToNode(hasTestTag("profile_name_input"))
        composeRule.onNodeWithTag("profile_name_input").performScrollTo().performTextReplacement("Mateo V. Gómez")
        composeRule.onNodeWithTag("profile_address_input").performScrollTo().performTextReplacement("Calle 10 #35-18")
        composeRule.onNodeWithTag("profile_payment_option_1").performScrollTo().performClick()
        composeRule.onNodeWithTag("profile_save_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertEquals("Mateo V. Gómez", savedDetails?.fullName)
        assertEquals("Calle 10 #35-18", savedDetails?.address)
        assertEquals("Nequi / Bancolombia", savedDetails?.preferredPaymentMethod)

        // Scroll to order history card and verify logged-in user can view order history
        composeRule.onNodeWithTag("profile_scroll_list")
            .performScrollToNode(hasTestTag("order_history_card_701"))
        composeRule.onNodeWithTag("order_history_card_701").assertIsDisplayed()
        composeRule.onNodeWithText("Pedido #701").assertIsDisplayed()

        // Scroll back up to verify sign out button triggers callback
        composeRule.onNodeWithTag("profile_scroll_list")
            .performScrollToNode(hasTestTag("profile_sign_out_button"))
        composeRule.onNodeWithTag("profile_sign_out_button").performClick()
        assertTrue(signedOut)
    }
}
