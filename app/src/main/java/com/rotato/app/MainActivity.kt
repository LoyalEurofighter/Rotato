package com.rotato.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rotato.app.data.repository.SettingsRepository
import com.rotato.app.ui.RotatoApp
import com.rotato.app.ui.RotatoViewModel
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.resolveDarkTheme
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Read saved ThemeMode synchronously before first composition to prevent a light flash on launch.
        val initialThemeMode = runCatching {
            runBlocking { SettingsRepository(applicationContext).getThemeModeOnce() }
        }.getOrDefault(com.rotato.app.ui.theme.ThemeMode.SYSTEM)

        enableEdgeToEdge()
        setContent {
            val viewModel: RotatoViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle(initialValue = initialThemeMode)
            val darkTheme = resolveDarkTheme(themeMode)

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        lightScrim = Color.TRANSPARENT,
                        darkScrim = Color.TRANSPARENT,
                        detectDarkMode = { darkTheme }
                    ),
                    navigationBarStyle = SystemBarStyle.auto(
                        lightScrim = Color.TRANSPARENT,
                        darkScrim = Color.TRANSPARENT,
                        detectDarkMode = { darkTheme }
                    )
                )
                onDispose {}
            }

            RotatoTheme(themeMode = themeMode) {
                RotatoApp(viewModel = viewModel)
            }
        }
    }
}
