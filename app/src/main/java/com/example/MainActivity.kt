package com.example

import android.app.ActivityManager
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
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

        val isLowRamDevice = (getSystemService(ACTIVITY_SERVICE) as? ActivityManager)
            ?.isLowRamDevice == true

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

            // Keep Android 15/16 edge-to-edge system bar icon contrast synchronized with app theme
            LaunchedEffect(isDark) {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            ZikriTheme(
                darkTheme = isDark,
                palette = themePalette,
                isGlowing = isGlowingEnabled && !isLowRamDevice,
                isLowRamDevice = isLowRamDevice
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
