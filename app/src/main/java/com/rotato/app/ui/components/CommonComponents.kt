package com.rotato.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.data.model.Punishment
import com.rotato.app.data.model.PunishmentStatus
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoSpacing
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode

/**
 * Base Fresh Meadow surface container:
 * - Light mode: soft elevation shadow, no hard border.
 * - Dark mode: tonal fill + 1 dp subtle outline.
 */
@Composable
fun RotatoCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    shape: Shape = RotatoRadii.Card,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val isDark = RotatoTheme.colors.isDark
    val border = if (isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null
    val shadow = if (isDark) 0.dp else 3.dp

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = containerColor,
            shadowElevation = shadow,
            border = border,
            content = content
        )
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            shadowElevation = shadow,
            border = border,
            content = content
        )
    }
}

/**
 * Primary filled pill button with >= 48 dp touch target height.
 */
@Composable
fun RotatoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RotatoRadii.Pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier.heightIn(min = RotatoSpacing.MinTouchTarget)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * Outlined pill button using [RotatoColors.outlineStrong] (>= 3:1 contrast) and >= 48 dp height.
 */
@Composable
fun RotatoOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RotatoRadii.Pill,
        border = BorderStroke(1.5.dp, RotatoTheme.colors.outlineStrong),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier.heightIn(min = RotatoSpacing.MinTouchTarget)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * Selectable Fresh Meadow pill chip with accessible 48 dp minimum height and explicit border/tint.
 */
@Composable
fun RotatoChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val border = if (selected) null else BorderStroke(1.dp, RotatoTheme.colors.outlineStrong)

    Surface(
        onClick = onClick,
        shape = RotatoRadii.Pill,
        color = containerColor,
        border = border,
        modifier = modifier
            .heightIn(min = RotatoSpacing.MinTouchTarget)
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor
            )
        }
    }
}

/**
 * Tinted 22 dp stat tile for Insights and household summaries.
 */
@Composable
fun StatTile(
    label: String,
    value: String,
    subtitle: String,
    containerColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    RotatoCard(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "$label: $value. $subtitle"
        },
        containerColor = containerColor,
        shape = RotatoRadii.StatTile
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Soft peach punishment card (active) or calm surface card (served) with member avatar and verify action.
 */
@Composable
fun PunishmentCard(
    punishment: Punishment,
    memberIndex: Int,
    onServe: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isActive = punishment.status == PunishmentStatus.ACTIVE
    val containerColor = if (isActive) {
        RotatoTheme.colors.peachContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    RotatoCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = containerColor,
        shape = RotatoRadii.Card
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MemberAvatar(
                    name = punishment.memberName,
                    memberIndex = memberIndex,
                    size = 40.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = punishment.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val meta = buildString {
                        append("Owed by ${punishment.memberName}")
                        if (punishment.taskTitle.isNotBlank()) {
                            append(" • Missed: ${punishment.taskTitle}")
                        }
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RotatoRadii.Pill)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, RotatoTheme.colors.outlineStrong, RotatoRadii.Pill)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isActive) "Active" else "Served",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (punishment.description.isNotBlank()) {
                Text(
                    text = punishment.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isActive && onServe != null) {
                RotatoButton(
                    text = "Mark as served",
                    onClick = onServe,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Common Components Light")
@Composable
private fun CommonComponentsLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatTile(
                label = "Balance score",
                value = "94%",
                subtitle = "Within 2 pts of even",
                containerColor = RotatoTheme.colors.skyContainer,
                modifier = Modifier.fillMaxWidth()
            )
            PunishmentCard(
                punishment = Punishment(
                    id = "p1",
                    memberName = "Maya Chen",
                    taskTitle = "Water patio plants",
                    title = "Buy coffee for the group",
                    description = "Treat everyone on the next coffee run.",
                    status = PunishmentStatus.ACTIVE
                ),
                memberIndex = 0,
                onServe = {}
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RotatoButton(text = "Shuffle now", onClick = {})
                RotatoOutlinedButton(text = "Redraw", onClick = {})
            }
        }
    }
}

@Preview(showBackground = true, name = "Common Components Dark")
@Composable
private fun CommonComponentsDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatTile(
                label = "Balance score",
                value = "94%",
                subtitle = "Within 2 pts of even",
                containerColor = RotatoTheme.colors.skyContainer,
                modifier = Modifier.fillMaxWidth()
            )
            PunishmentCard(
                punishment = Punishment(
                    id = "p1",
                    memberName = "Maya Chen",
                    taskTitle = "Water patio plants",
                    title = "Buy coffee for the group",
                    description = "Treat everyone on the next coffee run.",
                    status = PunishmentStatus.ACTIVE
                ),
                memberIndex = 0,
                onServe = {}
            )
        }
    }
}
