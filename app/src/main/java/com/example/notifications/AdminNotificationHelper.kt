package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AdminAlertCategory
import com.example.data.model.AdminAlertRecord

object AdminNotificationHelper {

    const val CHANNEL_SALES_ID = "widax_admin_sales"
    const val CHANNEL_INVENTORY_ID = "widax_admin_inventory"
    const val EXTRA_OPEN_ADMIN_TAB = "extra_open_admin_tab"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val salesChannel = NotificationChannel(
            CHANNEL_SALES_ID,
            context.getString(R.string.fcm_channel_sales_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.fcm_channel_sales_desc)
            enableVibration(true)
        }

        val inventoryChannel = NotificationChannel(
            CHANNEL_INVENTORY_ID,
            context.getString(R.string.fcm_channel_inventory_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.fcm_channel_inventory_desc)
        }

        manager.createNotificationChannel(salesChannel)
        manager.createNotificationChannel(inventoryChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun showAdminNotification(
        context: Context,
        alert: AdminAlertRecord,
    ): Boolean {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return false
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false

        val channelId = when (alert.category) {
            AdminAlertCategory.SALE -> CHANNEL_SALES_ID
            AdminAlertCategory.INVENTORY -> CHANNEL_INVENTORY_ID
        }
        val targetTab = when (alert.category) {
            AdminAlertCategory.SALE -> "FINANCE"
            AdminAlertCategory.INVENTORY -> "CATALOG"
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_ADMIN_TAB, targetTab)
        }
        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(
            context,
            (alert.id % Int.MAX_VALUE).toInt(),
            launchIntent,
            pendingFlags,
        )

        val subtitle = buildString {
            append(alert.companyLabel)
            if (alert.sku.isNotBlank()) {
                append(" · ")
                append(alert.sku)
            }
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_admin_alert)
            .setColor(ContextCompat.getColor(context, R.color.esenza_gold))
            .setContentTitle(alert.title)
            .setContentText(alert.body)
            .setSubText(subtitle)
            .setStyle(NotificationCompat.BigTextStyle().bigText(alert.body))
            .setPriority(
                if (alert.category == AdminAlertCategory.SALE) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                }
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context)
                .notify((alert.id % Int.MAX_VALUE).toInt(), notification)
            true
        }.getOrDefault(false)
    }
}
