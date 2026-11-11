package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppContainer
import com.example.presentation.navigation.MainAppNavigation
import com.example.ui.theme.ZikriTheme

class MainActivity : ComponentActivity() {

    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        appContainer = AppContainer(applicationContext)

        setContent {
            val themeMode by appContainer.preferencesRepository.themeMode
                .collectAsStateWithLifecycle(initialValue = "LIGHT")
            val themePalette by appContainer.preferencesRepository.themePalette
                .collectAsStateWithLifecycle(initialValue = "EMERALD")
            val isGlowingEnabled by appContainer.preferencesRepository.isGlowingEnabled
                .collectAsStateWithLifecycle(initialValue = true)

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
                    MainAppNavigation(appContainer = appContainer)
                }
            }
        }
    }
}
