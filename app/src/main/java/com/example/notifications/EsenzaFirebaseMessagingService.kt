package com.example.notifications

import android.util.Log
import com.example.data.local.EsenzaDataStore
import com.example.data.model.AdminAlertCategory
import com.example.data.model.AdminAlertRecord
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EsenzaFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM token refreshed: ${token.take(12)}...")
        val dataStore = EsenzaDataStore(applicationContext)
        serviceScope.launch {
            dataStore.saveAdminFcmToken(token)
            val cfg = dataStore.adminPushConfig.first()
            runCatching {
                val messaging = FirebaseMessaging.getInstance()
                if (cfg.salesAlertsEnabled) {
                    messaging.subscribeToTopic(AdminAlertCategory.SALE.fcmTopic)
                }
                if (cfg.inventoryAlertsEnabled) {
                    messaging.subscribeToTopic(AdminAlertCategory.INVENTORY.fcmTopic)
                }
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val data = remoteMessage.data
        val notif = remoteMessage.notification

        val rawType = (data["type"] ?: data["eventType"] ?: data["category"] ?: "")
            .trim()
            .uppercase()
        val category = if (rawType.contains("INVENT") || rawType.contains("STOCK") || rawType.contains("SKU")) {
            AdminAlertCategory.INVENTORY
        } else {
            AdminAlertCategory.SALE
        }

        val title = data["title"]
            ?: notif?.title
            ?: if (category == AdminAlertCategory.SALE) {
                "Nueva venta registrada"
            } else {
                "Cambio en el inventario"
            }

        val body = data["body"]
            ?: notif?.body
            ?: if (category == AdminAlertCategory.SALE) {
                "Se confirmó un nuevo pedido en WIDAX Group."
            } else {
                "Un producto del catálogo fue actualizado."
            }

        val company = data["company"] ?: data["companyLabel"] ?: "WIDAX GROUP"
        val sku = data["sku"].orEmpty()

        val record = AdminAlertRecord(
            id = System.currentTimeMillis(),
            category = category,
            title = title,
            body = body,
            companyLabel = company,
            sku = sku,
            timestampMillis = remoteMessage.sentTime.takeIf { it > 0L } ?: System.currentTimeMillis(),
            isRead = false,
            source = "FCM · PUSH",
        )

        val dataStore = EsenzaDataStore(applicationContext)
        serviceScope.launch {
            val cfg = dataStore.adminPushConfig.first()
            val shouldDisplay = when (category) {
                AdminAlertCategory.SALE -> cfg.salesAlertsEnabled
                AdminAlertCategory.INVENTORY -> cfg.inventoryAlertsEnabled
            }
            if (shouldDisplay) {
                dataStore.appendAdminAlert(record)
                AdminNotificationHelper.showAdminNotification(applicationContext, record)
            }
        }
    }

    companion object {
        private const val TAG = "EsenzaFcmService"
    }
}
