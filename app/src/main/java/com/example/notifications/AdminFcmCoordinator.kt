package com.example.notifications

import android.content.Context
import android.util.Log
import com.example.data.local.EsenzaDataStore
import com.example.data.model.AdminAlertCategory
import com.example.data.model.AdminAlertRecord
import com.example.data.repository.EsenzaRepository
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.messaging
import kotlinx.coroutines.tasks.await

object AdminFcmCoordinator {
    private const val TAG = "AdminFcmCoordinator"

    suspend fun fetchAndStoreToken(
        context: Context,
        repository: EsenzaRepository,
    ): String {
        return runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) return ""
            val token = Firebase.messaging.token.await()
            if (token.isNotBlank()) {
                repository.saveAdminFcmToken(token)
            }
            token
        }.onFailure { err ->
            Log.w(TAG, "Unable to fetch FCM token: ${err.message}")
        }.getOrDefault("")
    }

    suspend fun syncTopicSubscriptions(
        context: Context,
        salesEnabled: Boolean,
        inventoryEnabled: Boolean,
    ) {
        runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) return
            val messaging: FirebaseMessaging = Firebase.messaging
            if (salesEnabled) {
                messaging.subscribeToTopic(AdminAlertCategory.SALE.fcmTopic).await()
            } else {
                messaging.unsubscribeFromTopic(AdminAlertCategory.SALE.fcmTopic).await()
            }
            if (inventoryEnabled) {
                messaging.subscribeToTopic(AdminAlertCategory.INVENTORY.fcmTopic).await()
            } else {
                messaging.unsubscribeFromTopic(AdminAlertCategory.INVENTORY.fcmTopic).await()
            }
        }.onFailure { err ->
            Log.w(TAG, "FCM topic sync skipped: ${err.message}")
        }
    }

    suspend fun dispatchAdminEventAlert(
        context: Context,
        category: AdminAlertCategory,
        title: String,
        body: String,
        companyLabel: String,
        sku: String = "",
        repository: EsenzaRepository? = null,
        pushEnabled: Boolean = true,
        source: String = "FCM · LOCAL",
    ) {
        if (!pushEnabled) return
        val record = AdminAlertRecord(
            id = System.currentTimeMillis(),
            category = category,
            title = title,
            body = body,
            companyLabel = companyLabel,
            sku = sku,
            timestampMillis = System.currentTimeMillis(),
            isRead = false,
            source = source,
        )
        if (repository != null) {
            repository.appendAdminAlert(record)
        } else {
            EsenzaDataStore(context.applicationContext).appendAdminAlert(record)
        }
        AdminNotificationHelper.showAdminNotification(context, record)
    }
}
