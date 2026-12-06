package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.local.EsenzaDataStore
import com.example.data.local.EsenzaDatabase
import com.example.data.repository.EsenzaRepository
import com.example.notifications.AdminNotificationHelper
import com.example.ui.EsenzaApp
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
        AdminNotificationHelper.ensureChannels(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        val database = EsenzaDatabase.getInstance(applicationContext)
        val dataStore = EsenzaDataStore(applicationContext)
        val repository = EsenzaRepository(database, dataStore)
        val initialAdminTabExtra = intent?.getStringExtra(AdminNotificationHelper.EXTRA_OPEN_ADMIN_TAB)

        setContent {
            EsenzaApp(
                repository = repository,
                initialAdminTabExtra = initialAdminTabExtra,
            )
        }
    }
}
