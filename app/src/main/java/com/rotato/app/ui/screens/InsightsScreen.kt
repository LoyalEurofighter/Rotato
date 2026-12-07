package com.rotato.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.data.model.ActivityItem
import com.rotato.app.data.model.GroupMember
import com.rotato.app.data.model.Punishment
import com.rotato.app.data.model.PunishmentStatus
import com.rotato.app.data.model.RotatoTask
import com.rotato.app.data.model.TaskStatus
import com.rotato.app.ui.components.DivergingBar
import com.rotato.app.ui.components.PunishmentCard
import com.rotato.app.ui.components.RotatoCard
import com.rotato.app.ui.components.StatTile
import com.rotato.app.ui.components.WorkloadDivergingEntry
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoSpacing
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Fresh Meadow Insights screen:
 * - Balance score & completed-chores stat tiles
 * - Diverging workload bars centered on household average
 * - Active punishment spotlight (if any)
 * - Recent household activity feed
 */
@Composable
fun InsightsScreen(
    members: List<GroupMember>,
    tasks: List<RotatoTask>,
    punishments: List<Punishment>,
    activity: List<ActivityItem>,
    onServePunishment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val orderedMembers = remember(members) { members.sortedBy { it.joinedAt } }
    val memberIndexByUid = remember(orderedMembers) {
        orderedMembers.withIndex().associate { (i, m) -> m.uid to i }
    }
    val pendingPointsByMember = remember(tasks) {
        tasks.filter { it.status == TaskStatus.PENDING }
            .groupingBy { it.assigneeId }
            .fold(0) { acc, t -> acc + t.weight }
    }

    val totalWorkloads = remember(orderedMembers, pendingPointsByMember) {
        orderedMembers.map { m -> m to (m.totalPoints + (pendingPointsByMember[m.uid] ?: 0)) }
    }
    val avgPoints = remember(totalWorkloads) {
        if (totalWorkloads.isEmpty()) 0.0 else totalWorkloads.map { it.second }.average()
    }
    val spread = remember(totalWorkloads) {
        if (totalWorkloads.isEmpty()) 0 else {
            val max = totalWorkloads.maxOf { it.second }
            val min = totalWorkloads.minOf { it.second }
            max - min
        }
    }
    val balanceScore = remember(avgPoints, spread) {
        if (avgPoints <= 0.1) 100 else {
            (100.0 - (spread / (avgPoints * 2.0)) * 100.0).roundToInt().coerceIn(40, 100)
        }
    }
    val totalCompleted = remember(orderedMembers) { orderedMembers.sumOf { it.completedCount } }
    val activePunishment = remember(punishments) {
        punishments.firstOrNull { it.status == PunishmentStatus.ACTIVE }
    }
    val divergingEntries = remember(totalWorkloads, avgPoints) {
        totalWorkloads.mapIndexed { idx, (member, pts) ->
            WorkloadDivergingEntry(
                name = member.displayName,
                memberIndex = idx,
                points = pts,
                deltaFromAverage = pts - avgPoints
            )
        }.sortedByDescending { it.points }
    }

    val fmt = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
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
                    text = "Fairness & workload",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Insights",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        item(key = "stat_tiles") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(RotatoSpacing.CardGap)
            ) {
                StatTile(
                    label = "Balance score",
                    value = "$balanceScore%",
                    subtitle = if (spread == 0) "Perfectly even" else "$spread pt spread",
                    containerColor = RotatoTheme.colors.skyContainer,
                    icon = Icons.Default.Balance,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Completed",
                    value = "$totalCompleted",
                    subtitle = "${orderedMembers.size} active members",
                    containerColor = RotatoTheme.colors.lavenderContainer,
                    icon = Icons.Default.LocalFireDepartment,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "diverging_workload") {
            RotatoCard(
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RotatoRadii.Card,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Workload balance",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Completed + pending points compared to the household average.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (divergingEntries.isEmpty()) {
                        Text(
                            text = "Add members and chores to see balance bars.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        DivergingBar(
                            entries = divergingEntries,
                            averagePoints = avgPoints
                        )
                    }
                }
            }
        }

        if (activePunishment != null) {
            item(key = "active_punishment") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Open accountability",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    PunishmentCard(
                        punishment = activePunishment,
                        memberIndex = memberIndexByUid[activePunishment.memberId] ?: 0,
                        onServe = { onServePunishment(activePunishment.id) }
                    )
                }
            }
        }

        item(key = "activity_header") {
            Text(
                text = "Recent activity",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        if (activity.isEmpty()) {
            item(key = "empty_activity") {
                RotatoCard(
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RotatoRadii.ListRow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Shuffles, completions, and joins will show up here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(activity, key = { it.id }) { item ->
                val icon = when (item.type) {
                    "SHUFFLE" -> Icons.Default.Shuffle
                    "TASK_COMPLETED" -> Icons.Default.CheckCircle
                    "PUNISHMENT" -> Icons.Default.Gavel
                    "MEMBER_JOINED" -> Icons.Default.PersonAdd
                    else -> Icons.Default.History
                }
                val tint = if (item.type == "PUNISHMENT") {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }

                RotatoCard(
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RotatoRadii.ListRow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = item.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${item.actorName} • ${fmt.format(Date(item.createdAt))}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Insights Light")
@Composable
private fun InsightsLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        InsightsScreen(
            members = listOf(
                GroupMember(uid = "u1", displayName = "Alex Rivera", completedCount = 5, totalPoints = 12),
                GroupMember(uid = "u2", displayName = "Maya Chen", completedCount = 4, totalPoints = 9),
                GroupMember(uid = "u3", displayName = "Liam Patel", completedCount = 3, totalPoints = 7),
                GroupMember(uid = "u4", displayName = "Zoe Brooks", completedCount = 2, totalPoints = 5)
            ),
            tasks = emptyList(),
            punishments = emptyList(),
            activity = listOf(
                ActivityItem("a1", "SHUFFLE", "Fair weighted shuffle redistributed 4 pending chores.", "Alex Rivera")
            ),
            onServePunishment = {}
        )
    }
}

@Preview(showBackground = true, name = "Insights Dark")
@Composable
private fun InsightsDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        InsightsScreen(
            members = listOf(
                GroupMember(uid = "u1", displayName = "Alex Rivera", completedCount = 5, totalPoints = 12),
                GroupMember(uid = "u2", displayName = "Maya Chen", completedCount = 4, totalPoints = 9)
            ),
            tasks = emptyList(),
            punishments = emptyList(),
            activity = emptyList(),
            onServePunishment = {}
        )
    }
}
