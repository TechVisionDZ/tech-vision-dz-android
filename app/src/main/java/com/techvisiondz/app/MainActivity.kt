package com.techvisiondz.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.messaging.FirebaseMessaging
import com.techvisiondz.app.core.navigation.DeepLinkResolver
import com.techvisiondz.app.core.navigation.DeepLinkTarget
import com.techvisiondz.app.core.notification.NotificationHelper
import com.techvisiondz.app.core.settings.SharedPrefsSettingsPreferences
import com.techvisiondz.app.core.update.UpdateWorkScheduler

class MainActivity : ComponentActivity() {

    /**
     * The most recently delivered deep link or notification intent, resolved to a navigation target.
     * Held as Compose state so a new intent while the activity is alive re-composes the root and routes it.
     */
    private var deepLinkTarget: DeepLinkTarget? by mutableStateOf(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificationHelper.createNotificationChannels(this)

        // Constraint-aware periodic update checks. The worker only notifies; it
        // never downloads or installs, and the OS batches it with other work.
        UpdateWorkScheduler.schedule(this)

        // Push notifications are an optional service: a Firebase failure must
        // never prevent the app itself from starting. When FCM is unavailable
        // the app simply runs without push notifications.
        runCatching {
            FirebaseMessaging.getInstance()
                .subscribeToTopic("news")
                .addOnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        android.util.Log.w(
                            "MainActivity",
                            "News topic subscription failed",
                            task.exception,
                        )
                    }
                }

            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    if (!token.isNullOrBlank()) {
                        SharedPrefsSettingsPreferences(applicationContext).setFcmToken(token)
                        android.util.Log.i("MainActivity", "FCM token retrieved successfully on startup")
                    }
                }
                .addOnFailureListener { exception ->
                    android.util.Log.w("MainActivity", "Failed to retrieve FCM token on startup", exception)
                }
        }.onFailure { exception ->
            android.util.Log.w(
                "MainActivity",
                "Firebase Cloud Messaging is unavailable; continuing without push notifications",
                exception,
            )
        }

        enableEdgeToEdge()
        if (savedInstanceState == null) {
            deepLinkTarget = resolveTarget(intent)
        }
        setContent {
            TechVisionDzApp(deepLinkTarget = deepLinkTarget)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkTarget = resolveTarget(intent)
    }

    private fun resolveTarget(intent: Intent?): DeepLinkTarget? {
        if (intent == null) return null
        val articleSlugExtra = intent.getStringExtra(NotificationHelper.EXTRA_ARTICLE_SLUG)
        val targetRoute = intent.getStringExtra(NotificationHelper.EXTRA_TARGET_ROUTE)
        val dataUrl = intent.data?.toString()

        return when {
            targetRoute == NotificationHelper.ROUTE_UPDATE_CENTER ->
                DeepLinkTarget.UpdateCenter
            !articleSlugExtra.isNullOrBlank() -> DeepLinkTarget.Article(articleSlugExtra)
            !dataUrl.isNullOrBlank() -> DeepLinkResolver.resolve(dataUrl)
            else -> null
        }
    }
}
