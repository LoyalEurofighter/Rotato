package com.rotato.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.data.model.GroupMember
import com.rotato.app.data.model.Punishment
import com.rotato.app.data.model.PunishmentStatus
import com.rotato.app.data.model.PunishmentTemplate
import com.rotato.app.ui.components.PunishmentCard
import com.rotato.app.ui.components.RotatoButton
import com.rotato.app.ui.components.RotatoCard
import com.rotato.app.ui.components.RotatoChip
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoSpacing
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode

/**
 * Fresh Meadow Punishments screen:
 * - Soft peach accountability cards for active punishments
 * - Configurable punishment pool with non-color severity indicators
 */
@Composable
fun PunishmentsScreen(
    punishments: List<Punishment>,
    pool: List<PunishmentTemplate>,
    members: List<GroupMember>,
    onServePunishment: (String) -> Unit,
    onAddPoolTemplate: (String, String, Int) -> Unit,
    onRemovePoolTemplate: (String) -> Unit,
    onAssignPunishment: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddTemplateDialog by remember { mutableStateOf(false) }

    val orderedMembers = remember(members) { members.sortedBy { it.joinedAt } }
    val memberIndexByUid = remember(orderedMembers) {
        orderedMembers.withIndex().associate { (i, m) -> m.uid to i }
    }
    val activeCount = remember(punishments) {
        punishments.count { it.status == PunishmentStatus.ACTIVE }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = RotatoSpacing.ScreenHorizontal,
                end = RotatoSpacing.ScreenHorizontal,
                top = 8.dp,
                bottom = 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(RotatoSpacing.CardGap)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Lighthearted accountability",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Punishments",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            item(key = "tabs") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RotatoChip(
                        label = "Active ($activeCount)",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    RotatoChip(
                        label = "Pool (${pool.size})",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (selectedTab == 0) {
                if (punishments.isEmpty()) {
                    item(key = "empty_punishments") {
                        RotatoCard(
                            containerColor = RotatoTheme.colors.mintContainer,
                            shape = RotatoRadii.Card,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircleOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "No punishments owed",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Everyone is keeping up with their chores.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(punishments, key = { it.id }) { item ->
                        PunishmentCard(
                            punishment = item,
                            memberIndex = memberIndexByUid[item.memberId] ?: 0,
                            onServe = { onServePunishment(item.id) }
                        )
                    }
                }
            } else {
                if (pool.isEmpty()) {
                    item(key = "empty_pool") {
                        RotatoCard(
                            containerColor = MaterialTheme.colorScheme.surface,
                            shape = RotatoRadii.Card,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Pool is empty",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tap + to add a lighthearted household forfeit.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(pool, key = { it.id }) { tpl ->
                        val severityLabel = when (tpl.severity) {
                            1 -> "Mild (1/3)"
                            2 -> "Medium (2/3)"
                            else -> "Spicy (3/3)"
                        }
                        RotatoCard(
                            containerColor = MaterialTheme.colorScheme.surface,
                            shape = RotatoRadii.ListRow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = tpl.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (tpl.description.isNotBlank()) {
                                        Text(
                                            text = tpl.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = severityLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onRemovePoolTemplate(tpl.id) },
                                    modifier = Modifier.size(RotatoSpacing.MinTouchTarget)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove ${tpl.title} from pool",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedTab == 1) {
            FloatingActionButton(
                onClick = { showAddTemplateDialog = true },
                shape = RotatoRadii.Pill,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = RotatoSpacing.ScreenHorizontal, bottom = 92.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add punishment to pool")
            }
        }
    }

    if (showAddTemplateDialog) {
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var severity by remember { mutableFloatStateOf(1f) }
        AlertDialog(
            onDismissRequest = { showAddTemplateDialog = false },
            title = { Text("Add to punishment pool") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Severity: ${severity.toInt()} / 3",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = severity,
                        onValueChange = { severity = it },
                        valueRange = 1f..3f,
                        steps = 1
                    )
                }
            },
            confirmButton = {
                RotatoButton(
                    text = "Add",
                    onClick = {
                        onAddPoolTemplate(title, description, severity.toInt())
                        showAddTemplateDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAddTemplateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Preview(showBackground = true, name = "Punishments Light")
@Composable
private fun PunishmentsLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        PunishmentsScreen(
            punishments = listOf(
                Punishment(
                    id = "p1",
                    memberId = "m1",
                    memberName = "Maya Chen",
                    taskTitle = "Water patio plants",
                    title = "Buy coffee for the group",
                    description = "Treat everyone on the next coffee run."
                )
            ),
            pool = listOf(
                PunishmentTemplate("t1", "Buy coffee for the group", "Treat everyone.", 1)
            ),
            members = listOf(GroupMember(uid = "m1", displayName = "Maya Chen")),
            onServePunishment = {},
            onAddPoolTemplate = { _, _, _ -> },
            onRemovePoolTemplate = {},
            onAssignPunishment = { _, _, _ -> }
        )
    }
}

@Preview(showBackground = true, name = "Punishments Dark")
@Composable
private fun PunishmentsDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        PunishmentsScreen(
            punishments = emptyList(),
            pool = emptyList(),
            members = emptyList(),
            onServePunishment = {},
            onAddPoolTemplate = { _, _, _ -> },
            onRemovePoolTemplate = {},
            onAssignPunishment = { _, _, _ -> }
        )
    }
}
