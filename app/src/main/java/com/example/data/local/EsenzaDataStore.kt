package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AdminAlertCategory
import com.example.data.model.AdminAlertRecord
import com.example.data.model.AdminPushConfig
import com.example.data.model.StoreConfig
import com.example.data.model.UserAccountDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.esenzaDataStore: DataStore<Preferences> by preferencesDataStore(name = "esenza_store_prefs")

class EsenzaDataStore(private val context: Context) {

    private object Keys {
        val BRAND_NAME = stringPreferencesKey("brand_name")
        val SLOGAN = stringPreferencesKey("slogan")
        val ACCENT_HEX = stringPreferencesKey("accent_hex")
        val PHONE = stringPreferencesKey("phone")
        val EMAIL = stringPreferencesKey("email")
        val CITY = stringPreferencesKey("city")
        val HERO_TEXT = stringPreferencesKey("hero_text")
        val COMMUNITY_WHATSAPP_URL = stringPreferencesKey("community_whatsapp_url")
        val FREE_SHIP = longPreferencesKey("free_ship")
        val DISCOUNT_PCT = intPreferencesKey("discount_pct")
        val OFFER_DAYS = intPreferencesKey("offer_days")
        val OFFER_END = longPreferencesKey("offer_end")
        val SHOW_OFFER = booleanPreferencesKey("show_offer")
        val ADMIN_PIN = stringPreferencesKey("admin_pin")
        val SEEDED_FINANCE = booleanPreferencesKey("seeded_finance")
        val USER_FULL_NAME = stringPreferencesKey("user_full_name")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_CITY = stringPreferencesKey("user_city")
        val USER_ADDRESS = stringPreferencesKey("user_address")
        val USER_PAYMENT = stringPreferencesKey("user_payment")
        val ADMIN_SELECTED_COMPANY = stringPreferencesKey("admin_selected_company")
        val ADMIN_SELECTED_TAB = stringPreferencesKey("admin_selected_tab")
        val ADMIN_FCM_TOKEN = stringPreferencesKey("admin_fcm_token")
        val ADMIN_PUSH_SALES_ENABLED = booleanPreferencesKey("admin_push_sales_enabled")
        val ADMIN_PUSH_INVENTORY_ENABLED = booleanPreferencesKey("admin_push_inventory_enabled")
        val ADMIN_ALERT_LOG_JSON = stringPreferencesKey("admin_alert_log_json")
    }

    val storeConfig: Flow<StoreConfig> = context.esenzaDataStore.data.map { prefs ->
        val default = StoreConfig()
        val days = prefs[Keys.OFFER_DAYS] ?: default.offerDurationDays
        val storedEnd = prefs[Keys.OFFER_END] ?: 0L
        StoreConfig(
            brandName = prefs[Keys.BRAND_NAME] ?: default.brandName,
            slogan = prefs[Keys.SLOGAN] ?: default.slogan,
            accentHex = prefs[Keys.ACCENT_HEX] ?: default.accentHex,
            phone = prefs[Keys.PHONE] ?: default.phone,
            email = prefs[Keys.EMAIL] ?: default.email,
            city = prefs[Keys.CITY] ?: default.city,
            heroText = prefs[Keys.HERO_TEXT] ?: default.heroText,
            communityWhatsappUrl = prefs[Keys.COMMUNITY_WHATSAPP_URL] ?: default.communityWhatsappUrl,
            freeShippingThresholdCop = prefs[Keys.FREE_SHIP] ?: default.freeShippingThresholdCop,
            discountPercent = prefs[Keys.DISCOUNT_PCT] ?: default.discountPercent,
            offerDurationDays = days,
            offerEndEpochMillis = storedEnd,
            showOffer = prefs[Keys.SHOW_OFFER] ?: default.showOffer,
            adminPin = prefs[Keys.ADMIN_PIN] ?: default.adminPin,
        )
    }

    suspend fun ensureOfferEndInitialized(durationDays: Int = 7) {
        context.esenzaDataStore.edit { prefs ->
            val currentEnd = prefs[Keys.OFFER_END] ?: 0L
            val now = System.currentTimeMillis()
            if (currentEnd < now) {
                val days = prefs[Keys.OFFER_DAYS] ?: durationDays
                prefs[Keys.OFFER_END] = now + days * 86_400_000L
            }
        }
    }

    suspend fun isFinanceSeeded(): Boolean {
        var seeded = false
        context.esenzaDataStore.edit { prefs ->
            seeded = prefs[Keys.SEEDED_FINANCE] ?: false
            if (!seeded) {
                prefs[Keys.SEEDED_FINANCE] = true
            }
        }
        return seeded
    }

    suspend fun updateStoreConfig(transform: (StoreConfig) -> StoreConfig) {
        context.esenzaDataStore.edit { prefs ->
            val current = StoreConfig(
                brandName = prefs[Keys.BRAND_NAME] ?: "ESENZA",
                slogan = prefs[Keys.SLOGAN] ?: "Tu esencia, tu transformación",
                accentHex = prefs[Keys.ACCENT_HEX] ?: "#C9A961",
                phone = prefs[Keys.PHONE] ?: "+57 321 655 5106",
                email = prefs[Keys.EMAIL] ?: "contacto@esenza.com",
                city = prefs[Keys.CITY] ?: "Colombia",
                heroText = prefs[Keys.HERO_TEXT]
                    ?: "Entrenamiento personalizado, suplementos de alto rendimiento y fragancias exclusivas.",
                communityWhatsappUrl = prefs[Keys.COMMUNITY_WHATSAPP_URL]
                    ?: "https://chat.whatsapp.com/GJXtfCdPu64JNj3c9ggRyM",
                freeShippingThresholdCop = prefs[Keys.FREE_SHIP] ?: 150_000L,
                discountPercent = prefs[Keys.DISCOUNT_PCT] ?: 20,
                offerDurationDays = prefs[Keys.OFFER_DAYS] ?: 7,
                offerEndEpochMillis = prefs[Keys.OFFER_END] ?: (System.currentTimeMillis() + 7 * 86_400_000L),
                showOffer = prefs[Keys.SHOW_OFFER] ?: true,
                adminPin = prefs[Keys.ADMIN_PIN] ?: "2398",
            )
            val updated = transform(current)
            prefs[Keys.BRAND_NAME] = updated.brandName
            prefs[Keys.SLOGAN] = updated.slogan
            prefs[Keys.ACCENT_HEX] = updated.accentHex
            prefs[Keys.PHONE] = updated.phone
            prefs[Keys.EMAIL] = updated.email
            prefs[Keys.CITY] = updated.city
            prefs[Keys.HERO_TEXT] = updated.heroText
            prefs[Keys.COMMUNITY_WHATSAPP_URL] = updated.communityWhatsappUrl
            prefs[Keys.FREE_SHIP] = updated.freeShippingThresholdCop
            prefs[Keys.DISCOUNT_PCT] = updated.discountPercent
            prefs[Keys.OFFER_DAYS] = updated.offerDurationDays
            if (updated.offerEndEpochMillis > 0L) {
                prefs[Keys.OFFER_END] = updated.offerEndEpochMillis
            }
            prefs[Keys.SHOW_OFFER] = updated.showOffer
            prefs[Keys.ADMIN_PIN] = updated.adminPin
        }
    }

    val userAccountDetails: Flow<UserAccountDetails> = context.esenzaDataStore.data.map { prefs ->
        UserAccountDetails(
            fullName = prefs[Keys.USER_FULL_NAME].orEmpty(),
            phone = prefs[Keys.USER_PHONE].orEmpty(),
            city = prefs[Keys.USER_CITY] ?: "Medellín",
            address = prefs[Keys.USER_ADDRESS].orEmpty(),
            preferredPaymentMethod = prefs[Keys.USER_PAYMENT] ?: "Pago contra entrega",
        )
    }

    suspend fun updateUserAccountDetails(details: UserAccountDetails) {
        context.esenzaDataStore.edit { prefs ->
            prefs[Keys.USER_FULL_NAME] = details.fullName.trim()
            prefs[Keys.USER_PHONE] = details.phone.trim()
            prefs[Keys.USER_CITY] = details.city.trim().ifBlank { "Medellín" }
            prefs[Keys.USER_ADDRESS] = details.address.trim()
            prefs[Keys.USER_PAYMENT] = details.preferredPaymentMethod.trim().ifBlank { "Pago contra entrega" }
        }
    }

    val adminSelectedCompanyName: Flow<String> = context.esenzaDataStore.data.map { prefs ->
        prefs[Keys.ADMIN_SELECTED_COMPANY] ?: "ALL"
    }

    val adminSelectedTabName: Flow<String> = context.esenzaDataStore.data.map { prefs ->
        prefs[Keys.ADMIN_SELECTED_TAB] ?: "STORE"
    }

    suspend fun setAdminSelectedCompanyName(name: String) {
        context.esenzaDataStore.edit { prefs ->
            prefs[Keys.ADMIN_SELECTED_COMPANY] = name
        }
    }

    suspend fun setAdminSelectedTabName(name: String) {
        context.esenzaDataStore.edit { prefs ->
            prefs[Keys.ADMIN_SELECTED_TAB] = name
        }
    }

    val adminPushConfig: Flow<AdminPushConfig> = context.esenzaDataStore.data.map { prefs ->
        AdminPushConfig(
            fcmToken = prefs[Keys.ADMIN_FCM_TOKEN].orEmpty(),
            salesAlertsEnabled = prefs[Keys.ADMIN_PUSH_SALES_ENABLED] ?: true,
            inventoryAlertsEnabled = prefs[Keys.ADMIN_PUSH_INVENTORY_ENABLED] ?: true,
        )
    }

    val adminAlerts: Flow<List<AdminAlertRecord>> = context.esenzaDataStore.data.map { prefs ->
        decodeAlerts(prefs[Keys.ADMIN_ALERT_LOG_JSON].orEmpty())
    }

    suspend fun saveAdminFcmToken(token: String) {
        context.esenzaDataStore.edit { prefs ->
            prefs[Keys.ADMIN_FCM_TOKEN] = token.trim()
        }
    }

    suspend fun setAdminPushPreference(
        salesEnabled: Boolean? = null,
        inventoryEnabled: Boolean? = null,
    ) {
        context.esenzaDataStore.edit { prefs ->
            salesEnabled?.let { prefs[Keys.ADMIN_PUSH_SALES_ENABLED] = it }
            inventoryEnabled?.let { prefs[Keys.ADMIN_PUSH_INVENTORY_ENABLED] = it }
        }
    }

    suspend fun appendAdminAlert(alert: AdminAlertRecord) {
        context.esenzaDataStore.edit { prefs ->
            val current = decodeAlerts(prefs[Keys.ADMIN_ALERT_LOG_JSON].orEmpty())
            val next = (listOf(alert) + current).take(25)
            prefs[Keys.ADMIN_ALERT_LOG_JSON] = encodeAlerts(next)
        }
    }

    suspend fun markAllAdminAlertsRead() {
        context.esenzaDataStore.edit { prefs ->
            val current = decodeAlerts(prefs[Keys.ADMIN_ALERT_LOG_JSON].orEmpty())
            val updated = current.map { it.copy(isRead = true) }
            prefs[Keys.ADMIN_ALERT_LOG_JSON] = encodeAlerts(updated)
        }
    }

    suspend fun clearAdminAlerts() {
        context.esenzaDataStore.edit { prefs ->
            prefs[Keys.ADMIN_ALERT_LOG_JSON] = "[]"
        }
    }

    private fun decodeAlerts(raw: String): List<AdminAlertRecord> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val cat = runCatching {
                        AdminAlertCategory.valueOf(obj.optString("category", "SALE"))
                    }.getOrDefault(AdminAlertCategory.SALE)
                    add(
                        AdminAlertRecord(
                            id = obj.optLong("id", System.currentTimeMillis() + i),
                            category = cat,
                            title = obj.optString("title", ""),
                            body = obj.optString("body", ""),
                            companyLabel = obj.optString("companyLabel", "WIDAX GROUP"),
                            sku = obj.optString("sku", ""),
                            timestampMillis = obj.optLong("timestampMillis", System.currentTimeMillis()),
                            isRead = obj.optBoolean("isRead", false),
                            source = obj.optString("source", "FCM"),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeAlerts(list: List<AdminAlertRecord>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("category", item.category.name)
                    put("title", item.title)
                    put("body", item.body)
                    put("companyLabel", item.companyLabel)
                    put("sku", item.sku)
                    put("timestampMillis", item.timestampMillis)
                    put("isRead", item.isRead)
                    put("source", item.source)
                }
            )
        }
        return arr.toString()
    }
}
