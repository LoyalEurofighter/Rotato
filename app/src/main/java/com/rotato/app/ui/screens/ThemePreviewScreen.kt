package com.rotato.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoSpacing
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode

/**
 * Debug-only token showcase screen verifying Fresh Meadow colors, containers,
 * typography, shapes, and the 8-member palette in both light and dark modes.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemePreviewScreen(modifier: Modifier = Modifier) {
    val colors = RotatoTheme.colors
    val scheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RotatoSpacing.ScreenHorizontal, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(RotatoSpacing.CardGap)
    ) {
        Text(
            text = "Fresh Meadow Tokens",
            style = MaterialTheme.typography.headlineLarge,
            color = scheme.onBackground
        )
        Text(
            text = if (colors.isDark) "Dark Mode" else "Light Mode",
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant
        )

        TokenSwatch("Surface", scheme.surface, scheme.onSurface, scheme.onSurfaceVariant)
        TokenSwatch("Primary", scheme.primary, scheme.onPrimary, scheme.onPrimary)
        TokenSwatch("Mint Container (Yours)", colors.mintContainer, scheme.onSurface, scheme.onSurfaceVariant)
        TokenSwatch("Peach Container (Daily / Punishments)", colors.peachContainer, scheme.onSurface, scheme.onSurfaceVariant)
        TokenSwatch("Lavender Container (Biweekly / Streaks)", colors.lavenderContainer, scheme.onSurface, scheme.onSurfaceVariant)
        TokenSwatch("Sky Container (Stats / Info)", colors.skyContainer, scheme.onSurface, scheme.onSurfaceVariant)
        TokenSwatch("Error Container", scheme.errorContainer, scheme.onErrorContainer, scheme.onErrorContainer)

        Text(
            text = "Member Palette (8 deterministic slots)",
            style = MaterialTheme.typography.titleMedium,
            color = scheme.onBackground,
            modifier = Modifier.padding(top = 8.dp)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val labels = listOf("MI", "AL", "SA", "NO", "EL", "KA", "JO", "RI")
            labels.forEachIndexed { idx, initials ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RotatoRadii.Pill)
                        .background(scheme.surface)
                        .border(1.dp, colors.outlineStrong, RotatoRadii.Pill)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RotatoRadii.Pill)
                            .background(colors.memberAvatarColor(idx)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.avatarInk
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 24.dp, height = 10.dp)
                            .clip(RotatoRadii.Pill)
                            .background(colors.memberChartColor(idx))
                    )
                }
            }
        }
    }
}

@Composable
private fun TokenSwatch(
    title: String,
    containerColor: Color,
    titleColor: Color,
    subtitleColor: Color
) {
    Surface(
        shape = RotatoRadii.Card,
        color = containerColor,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (RotatoTheme.colors.isDark) MaterialTheme.colorScheme.outline else Color.Transparent,
                shape = RotatoRadii.Card
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = titleColor)
            Text(
                text = "Body sample • 14 sp medium on container",
                style = MaterialTheme.typography.bodyMedium,
                color = subtitleColor
            )
        }
    }
}

@Preview(showBackground = true, name = "Fresh Meadow Light")
@Composable
private fun ThemePreviewLight() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        ThemePreviewScreen()
    }
}

@Preview(showBackground = true, name = "Fresh Meadow Dark")
@Composable
private fun ThemePreviewDark() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        ThemePreviewScreen()
    }
}
