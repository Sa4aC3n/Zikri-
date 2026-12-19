package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppContainer
import com.example.core.ZikriApplication
import com.example.presentation.navigation.MainAppNavigation
import com.example.tracker.reminders.TrackerReminderScheduler
import com.example.ui.theme.ZikriTheme

class MainActivity : ComponentActivity() {

    private lateinit var appContainer: AppContainer
    private val pendingDeepLinkRoute = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        appContainer = (application as? ZikriApplication)?.appContainer
            ?: AppContainer(applicationContext)

        pendingDeepLinkRoute.value = intent?.getStringExtra(TrackerReminderScheduler.EXTRA_NAVIGATE_ROUTE)

        setContent {
            val themeMode by appContainer.preferencesRepository.themeMode
                .collectAsStateWithLifecycle(initialValue = "LIGHT")
            val themePalette by appContainer.preferencesRepository.themePalette
                .collectAsStateWithLifecycle(initialValue = "EMERALD")
            val isGlowingEnabled by appContainer.preferencesRepository.isGlowingEnabled
                .collectAsStateWithLifecycle(initialValue = true)
            val deepLinkRoute by pendingDeepLinkRoute

            val isDark = when (themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }

            ZikriTheme(
                darkTheme = isDark,
                palette = themePalette,
                isGlowing = isGlowingEnabled
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppNavigation(
                        appContainer = appContainer,
                        pendingRoute = deepLinkRoute,
                        onPendingRouteConsumed = { pendingDeepLinkRoute.value = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val route = intent.getStringExtra(TrackerReminderScheduler.EXTRA_NAVIGATE_ROUTE)
        if (!route.isNullOrBlank()) {
            pendingDeepLinkRoute.value = route
        }
    }
}
