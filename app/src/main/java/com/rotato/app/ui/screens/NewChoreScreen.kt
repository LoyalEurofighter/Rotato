package com.rotato.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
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
import com.rotato.app.data.model.PunishmentTemplate
import com.rotato.app.data.model.RecurrenceRule
import com.rotato.app.domain.FairnessEngine
import com.rotato.app.ui.components.AvatarStack
import com.rotato.app.ui.components.RotatoButton
import com.rotato.app.ui.components.RotatoCard
import com.rotato.app.ui.components.RotatoChip
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoSpacing
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val primaryRecurrenceRules = listOf(
    RecurrenceRule.DAILY,
    RecurrenceRule.WEEKLY,
    RecurrenceRule.BIWEEKLY,
    RecurrenceRule.MONTHLY
)

private val moreRecurrenceRules = listOf(
    RecurrenceRule.ONCE,
    RecurrenceRule.CUSTOM_DAYS
)

/**
 * Computes the next up to 3 scheduled dates by delegating directly to [FairnessEngine.nextDueTimestamp].
 */
fun previewNextThreeDates(
    firstDueMillis: Long,
    recurrence: RecurrenceRule,
    customIntervalDays: Int
): List<Long> {
    val result = mutableListOf(firstDueMillis)
    var cursor = firstDueMillis
    repeat(2) {
        val next = FairnessEngine.nextDueTimestamp(cursor, recurrence, customIntervalDays)
            ?: return result
        result += next
        cursor = next
    }
    return result
}

/**
 * Fresh Meadow New Chore screen:
 * - Title & notes
 * - All 6 recurrence types (main 4 chips + More sheet/toggle for Once & Custom Days)
 * - Next-three-dates preview powered directly by FairnessEngine.nextDueTimestamp
 * - Difficulty / fairness weight slider (1..5 pts)
 * - Household member preview + optional punishment from pool
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewChoreScreen(
    members: List<GroupMember>,
    punishmentPool: List<PunishmentTemplate>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onCreate: (
        title: String,
        description: String,
        weight: Int,
        recurrence: RecurrenceRule,
        customIntervalDays: Int,
        dueInDays: Int,
        punishmentTitle: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var weight by remember { mutableFloatStateOf(2f) }
    var recurrence by remember { mutableStateOf(RecurrenceRule.WEEKLY) }
    var showMoreRecurrence by remember { mutableStateOf(false) }
    var customDaysText by remember { mutableStateOf("3") }
    var dueInDays by remember { mutableIntStateOf(1) }
    var punishmentTitle by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf(false) }

    val customDays = (customDaysText.toIntOrNull() ?: 3).coerceAtLeast(1)
    val baseDueMillis = remember(dueInDays) {
        System.currentTimeMillis() + (dueInDays.coerceAtLeast(1) * 86_400_000L)
    }
    val nextDates = remember(baseDueMillis, recurrence, customDays) {
        previewNextThreeDates(baseDueMillis, recurrence, customDays)
    }
    val dateFmt = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }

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
                onClick = onBack,
                modifier = Modifier.size(RotatoSpacing.MinTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Cancel new chore",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "New chore",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                horizontal = RotatoSpacing.ScreenHorizontal,
                vertical = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "basics") {
                RotatoCard(
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RotatoRadii.Card,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                                titleError = false
                            },
                            label = { Text("Chore title") },
                            placeholder = { Text("e.g. Empty dishwasher") },
                            isError = titleError,
                            supportingText = if (titleError) {
                                { Text("Enter a chore title") }
                            } else null,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Notes (optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item(key = "recurrence") {
                RotatoCard(
                    containerColor = RotatoTheme.colors.lavenderContainer,
                    shape = RotatoRadii.Card,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Schedule",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            primaryRecurrenceRules.forEach { rule ->
                                RotatoChip(
                                    label = rule.label,
                                    selected = recurrence == rule,
                                    onClick = { recurrence = rule }
                                )
                            }
                            RotatoChip(
                                label = if (showMoreRecurrence || recurrence in moreRecurrenceRules) {
                                    "Less"
                                } else {
                                    "More…"
                                },
                                selected = recurrence in moreRecurrenceRules,
                                onClick = { showMoreRecurrence = !showMoreRecurrence }
                            )
                        }

                        if (showMoreRecurrence || recurrence in moreRecurrenceRules) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                moreRecurrenceRules.forEach { rule ->
                                    RotatoChip(
                                        label = rule.label,
                                        selected = recurrence == rule,
                                        onClick = { recurrence = rule }
                                    )
                                }
                            }
                        }

                        if (recurrence == RecurrenceRule.CUSTOM_DAYS) {
                            OutlinedTextField(
                                value = customDaysText,
                                onValueChange = { customDaysText = it.filter(Char::isDigit).take(3) },
                                label = { Text("Repeat every N days") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Next dates: " + nextDates.joinToString(" -> ") {
                                    dateFmt.format(Date(it))
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item(key = "weight_and_members") {
                RotatoCard(
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RotatoRadii.Card,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Effort weight",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${weight.toInt()} pts",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = weight,
                            onValueChange = { weight = it },
                            valueRange = 1f..5f,
                            steps = 3
                        )
                        Text(
                            text = "Fairly assigned across ${members.size} household members based on lowest workload.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (members.isNotEmpty()) {
                            AvatarStack(
                                memberNames = members.map { it.displayName },
                                maxVisible = 6,
                                avatarSize = 30.dp
                            )
                        }
                    }
                }
            }

            item(key = "punishment") {
                RotatoCard(
                    containerColor = RotatoTheme.colors.peachContainer,
                    shape = RotatoRadii.Card,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "If missed (optional)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = punishmentTitle,
                            onValueChange = { punishmentTitle = it },
                            label = { Text("Leave blank for random from pool") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (punishmentPool.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                punishmentPool.take(4).forEach { tpl ->
                                    RotatoChip(
                                        label = tpl.title,
                                        selected = punishmentTitle == tpl.title,
                                        onClick = {
                                            punishmentTitle = if (punishmentTitle == tpl.title) "" else tpl.title
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        RotatoButton(
            text = "Add & fairly assign",
            icon = Icons.Default.Check,
            enabled = !isBusy,
            onClick = {
                if (title.isBlank()) {
                    titleError = true
                } else {
                    onCreate(
                        title.trim(),
                        description.trim(),
                        weight.toInt(),
                        recurrence,
                        customDays,
                        dueInDays,
                        punishmentTitle.trim()
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RotatoSpacing.ScreenHorizontal, vertical = 16.dp)
        )
    }
}

@Preview(showBackground = true, name = "NewChore Light")
@Composable
private fun NewChoreLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        NewChoreScreen(
            members = listOf(
                GroupMember(uid = "1", displayName = "Alex Rivera"),
                GroupMember(uid = "2", displayName = "Maya Chen")
            ),
            punishmentPool = listOf(
                PunishmentTemplate("p1", "Buy coffee for the group", "", 1)
            ),
            isBusy = false,
            onBack = {},
            onCreate = { _, _, _, _, _, _, _ -> }
        )
    }
}

@Preview(showBackground = true, name = "NewChore Dark")
@Composable
private fun NewChoreDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        NewChoreScreen(
            members = listOf(
                GroupMember(uid = "1", displayName = "Alex Rivera"),
                GroupMember(uid = "2", displayName = "Maya Chen")
            ),
            punishmentPool = emptyList(),
            isBusy = false,
            onBack = {},
            onCreate = { _, _, _, _, _, _, _ -> }
        )
    }
}
