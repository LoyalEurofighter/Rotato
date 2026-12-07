package com.rotato.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoSpacing
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode

data class RotatoNavDestination(
    val id: String,
    val label: String,
    val icon: ImageVector
)

/**
 * Floating bottom navigation pill sitting cleanly above system gesture insets.
 * Selected tab expands to icon + label; unselected tabs remain icon-only with >= 48 dp targets.
 */
@Composable
fun FloatingNavPill(
    destinations: List<RotatoNavDestination>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val isDark = RotatoTheme.colors.isDark

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = RotatoSpacing.ScreenHorizontal, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RotatoRadii.Pill,
            color = scheme.surface,
            shadowElevation = if (isDark) 0.dp else 8.dp,
            border = if (isDark) BorderStroke(1.dp, scheme.outline) else BorderStroke(1.dp, scheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                destinations.forEachIndexed { index, dest ->
                    val isSelected = index == selectedIndex
                    val bg = if (isSelected) scheme.primary else scheme.surface
                    val fg = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .heightIn(min = RotatoSpacing.MinTouchTarget)
                            .widthIn(min = RotatoSpacing.MinTouchTarget)
                            .clip(RotatoRadii.Pill)
                            .background(bg)
                            .clickable { onSelect(index) }
                            .semantics {
                                role = Role.Tab
                                selected = isSelected
                                contentDescription = dest.label
                            }
                            .padding(horizontal = if (isSelected) 16.dp else 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = dest.icon,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(22.dp)
                        )
                        AnimatedVisibility(visible = isSelected) {
                            Text(
                                text = dest.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = fg,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Navigation rail counterpart for tablet/foldable widths >= 600 dp.
 */
@Composable
fun RotatoNavRail(
    destinations: List<RotatoNavDestination>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier.fillMaxHeight(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            destinations.forEachIndexed { index, dest ->
                NavigationRailItem(
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) },
                    icon = { Icon(dest.icon, contentDescription = dest.label) },
                    label = { Text(dest.label, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }
    }
}

private val previewDestinations = listOf(
    RotatoNavDestination("home", "Home", Icons.Default.Home),
    RotatoNavDestination("insights", "Insights", Icons.Default.BarChart),
    RotatoNavDestination("punishments", "Punishments", Icons.Default.Gavel),
    RotatoNavDestination("group", "Group", Icons.Default.Groups)
)

@Preview(showBackground = true, name = "FloatingNavPill Light")
@Composable
private fun FloatingNavPillLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            FloatingNavPill(
                destinations = previewDestinations,
                selectedIndex = 0,
                onSelect = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "FloatingNavPill Dark")
@Composable
private fun FloatingNavPillDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            FloatingNavPill(
                destinations = previewDestinations,
                selectedIndex = 1,
                onSelect = {}
            )
        }
    }
}
