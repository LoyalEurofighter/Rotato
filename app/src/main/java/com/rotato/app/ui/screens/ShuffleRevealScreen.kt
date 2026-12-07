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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.data.model.GroupMember
import com.rotato.app.data.model.RotatoTask
import com.rotato.app.ui.MemberOdds
import com.rotato.app.ui.ShuffleRevealItem
import com.rotato.app.ui.components.DrawCard
import com.rotato.app.ui.components.OddsBar
import com.rotato.app.ui.components.OddsBarEntry
import com.rotato.app.ui.components.RotatoButton
import com.rotato.app.ui.components.RotatoCard
import com.rotato.app.ui.components.RotatoChip
import com.rotato.app.ui.components.RotatoOutlinedButton
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoSpacing
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode

/**
 * Shuffle Reveal screen explaining why each chore was assigned:
 * - DrawCard stack with flip/fade animation and live region
 * - Plain-language reason rows
 * - Member odds breakdown via OddsBar
 * - Keep assignment & Redraw controls
 */
@Composable
fun ShuffleRevealScreen(
    items: List<ShuffleRevealItem>,
    isBusy: Boolean,
    onRedraw: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedIdx by remember(items.size) { mutableIntStateOf(0) }
    var drawGeneration by remember { mutableIntStateOf(1) }
    val activeItem = items.getOrNull(selectedIdx)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onDone,
                modifier = Modifier.size(RotatoSpacing.MinTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Home",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column {
                Text(
                    text = "Why this person?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Inverse-workload odds & repeat-assignee fairness",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (activeItem == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(RotatoSpacing.ScreenHorizontal),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No pending chores to reveal",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                RotatoButton(
                    text = "Back to Home",
                    onClick = onDone,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
            return
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                horizontal = RotatoSpacing.ScreenHorizontal,
                vertical = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (items.size > 1) {
                item(key = "chore_selector") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(items) { idx, item ->
                            RotatoChip(
                                label = item.task.title.take(22),
                                selected = idx == selectedIdx,
                                onClick = {
                                    selectedIdx = idx
                                    drawGeneration++
                                }
                            )
                        }
                    }
                }
            }

            item(key = "draw_card") {
                val pickedOdds = activeItem.odds
                    .firstOrNull { it.member.uid == activeItem.pickedMember.uid }
                    ?.probabilityPercent ?: 0
                DrawCard(
                    taskTitle = activeItem.task.title,
                    pickedMemberName = activeItem.pickedMember.displayName,
                    pickedMemberIndex = activeItem.pickedMemberIndex,
                    pickedOddsPercent = pickedOdds,
                    weightPoints = activeItem.task.weight,
                    drawGeneration = drawGeneration
                )
            }

            item(key = "reasons") {
                RotatoCard(
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RotatoRadii.Card,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Fairness reasons",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        activeItem.reasons.forEach { reason ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(18.dp)
                                )
                                Text(
                                    text = reason,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            item(key = "odds") {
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
                            text = "Draw odds breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OddsBar(
                            entries = activeItem.odds.map {
                                OddsBarEntry(
                                    name = it.member.displayName,
                                    memberIndex = it.memberIndex,
                                    percent = it.probabilityPercent,
                                    detail = it.reason
                                )
                            }
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RotatoSpacing.ScreenHorizontal, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RotatoOutlinedButton(
                text = "Redraw",
                icon = Icons.Default.Refresh,
                enabled = !isBusy,
                onClick = {
                    drawGeneration++
                    onRedraw()
                },
                modifier = Modifier.weight(1f)
            )
            RotatoButton(
                text = "Keep assignment",
                icon = Icons.Default.Check,
                onClick = onDone,
                modifier = Modifier.weight(1.2f)
            )
        }
    }
}

private fun sampleReveal() = listOf(
    ShuffleRevealItem(
        task = RotatoTask(id = "t1", title = "Empty dishwasher & wipe counters", weight = 2),
        pickedMember = GroupMember(uid = "u4", displayName = "Zoe Brooks", totalPoints = 5),
        pickedMemberIndex = 3,
        odds = listOf(
            MemberOdds(GroupMember(uid = "u4", displayName = "Zoe Brooks", totalPoints = 5), 3, 48, 5, "Lightest load (5 pts)"),
            MemberOdds(GroupMember(uid = "u3", displayName = "Liam Patel", totalPoints = 7), 2, 28, 7, "7 pts (+2)"),
            MemberOdds(GroupMember(uid = "u2", displayName = "Maya Chen", totalPoints = 9), 0, 16, 9, "9 pts (+4)"),
            MemberOdds(GroupMember(uid = "u1", displayName = "Alex Rivera", totalPoints = 12), 1, 8, 12, "12 pts (+7)")
        ),
        reasons = listOf(
            "Lowest current workload (5 pts) gave Zoe Brooks the highest draw weight.",
            "Repeat-assignee penalty lowered Alex Rivera's chance so chores rotate cleanly."
        )
    )
)

@Preview(showBackground = true, name = "ShuffleReveal Light")
@Composable
private fun ShuffleRevealLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        ShuffleRevealScreen(items = sampleReveal(), isBusy = false, onRedraw = {}, onDone = {})
    }
}

@Preview(showBackground = true, name = "ShuffleReveal Dark")
@Composable
private fun ShuffleRevealDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        ShuffleRevealScreen(items = sampleReveal(), isBusy = false, onRedraw = {}, onDone = {})
    }
}
