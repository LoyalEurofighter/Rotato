package com.rotato.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromString(value: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: SYSTEM
    }
}

private val FreshMeadowLightColorScheme = lightColorScheme(
    primary = MeadowLightPrimary,
    onPrimary = MeadowLightOnPrimary,
    primaryContainer = MeadowLightPrimaryContainer,
    onPrimaryContainer = MeadowLightOnPrimaryContainer,
    secondary = MeadowLightSecondary,
    onSecondary = MeadowLightOnSecondary,
    secondaryContainer = MeadowLightSecondaryContainer,
    onSecondaryContainer = MeadowLightOnSecondaryContainer,
    tertiary = MeadowLightTertiary,
    onTertiary = MeadowLightOnTertiary,
    tertiaryContainer = MeadowLightTertiaryContainer,
    onTertiaryContainer = MeadowLightOnTertiaryContainer,
    error = MeadowLightError,
    onError = MeadowLightOnError,
    errorContainer = MeadowLightErrorContainer,
    onErrorContainer = MeadowLightOnErrorContainer,
    background = MeadowLightBackground,
    onBackground = MeadowLightOnSurface,
    surface = MeadowLightSurface,
    onSurface = MeadowLightOnSurface,
    surfaceVariant = MeadowLightSurfaceVariant,
    onSurfaceVariant = MeadowLightOnSurfaceVariant,
    outline = MeadowLightOutline,
    outlineVariant = MeadowLightOutline
)

private val FreshMeadowDarkColorScheme = darkColorScheme(
    primary = MeadowDarkPrimary,
    onPrimary = MeadowDarkOnPrimary,
    primaryContainer = MeadowDarkPrimaryContainer,
    onPrimaryContainer = MeadowDarkOnPrimaryContainer,
    secondary = MeadowDarkSecondary,
    onSecondary = MeadowDarkOnSecondary,
    secondaryContainer = MeadowDarkSecondaryContainer,
    onSecondaryContainer = MeadowDarkOnSecondaryContainer,
    tertiary = MeadowDarkTertiary,
    onTertiary = MeadowDarkOnTertiary,
    tertiaryContainer = MeadowDarkTertiaryContainer,
    onTertiaryContainer = MeadowDarkOnTertiaryContainer,
    error = MeadowDarkError,
    onError = MeadowDarkOnError,
    errorContainer = MeadowDarkErrorContainer,
    onErrorContainer = MeadowDarkOnErrorContainer,
    background = MeadowDarkBackground,
    onBackground = MeadowDarkOnSurface,
    surface = MeadowDarkSurface,
    onSurface = MeadowDarkOnSurface,
    surfaceVariant = MeadowDarkSurfaceVariant,
    onSurfaceVariant = MeadowDarkOnSurfaceVariant,
    outline = MeadowDarkOutline,
    outlineVariant = MeadowDarkOutline
)

object RotatoTheme {
    val colors: RotatoColors
        @Composable
        @ReadOnlyComposable
        get() = LocalRotatoColors.current
}

@Composable
fun resolveDarkTheme(themeMode: ThemeMode): Boolean = when (themeMode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun RotatoTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = resolveDarkTheme(themeMode)
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> FreshMeadowDarkColorScheme
        else -> FreshMeadowLightColorScheme
    }
    val rotatoColors = if (darkTheme) DarkRotatoColors else LightRotatoColors

    CompositionLocalProvider(LocalRotatoColors provides rotatoColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RotatoTypography,
            shapes = RotatoShapes,
            content = content
        )
    }
}
