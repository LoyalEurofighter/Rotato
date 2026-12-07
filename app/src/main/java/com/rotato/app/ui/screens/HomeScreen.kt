package com.rotato.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.data.model.GroupMember
import com.rotato.app.data.model.RecurrenceRule
import com.rotato.app.data.model.RotatoGroup
import com.rotato.app.data.model.RotatoTask
import com.rotato.app.data.model.TaskStatus
import com.rotato.app.ui.ShuffleRevealItem
import com.rotato.app.ui.components.AvatarStack
import com.rotato.app.ui.components.ChoreCard
import com.rotato.app.ui.components.RotatoButton
import com.rotato.app.ui.components.RotatoCard
import com.rotato.app.ui.components.RotatoChip
import com.rotato.app.ui.components.RotatoOutlinedButton
import com.rotato.app.ui.components.WeekDayItem
import com.rotato.app.ui.components.WeekStrip
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoSpacing
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private enum class HomeFilter(val label: String) {
    ALL("All"),
    MINE("Yours"),
    PENDING("Pending"),
    DONE("Done")
}

private fun dayStartMillis(offsetDays: Int): Long {
    return Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, offsetDays)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun buildWeekDays(tasks: List<RotatoTask>): List<WeekDayItem> {
    val shortFmt = SimpleDateFormat("EEE", Locale.getDefault())
    val dayNumFmt = SimpleDateFormat("d", Locale.getDefault())
    val fullFmt = SimpleDateFormat("EEEE MMM d", Locale.getDefault())
    val pending = tasks.filter { it.status == TaskStatus.PENDING }

    return (0..6).map { offset ->
        val start = dayStartMillis(offset)
        val end = start + 86_400_000L
        val count = pending.count { it.dueAt in start until end }
        val cal = Calendar.getInstance().apply { timeInMillis = start }
        WeekDayItem(
            dayIndex = offset,
            shortDayName = shortFmt.format(cal.time).take(3),
            dayOfMonth = dayNumFmt.format(cal.time),
            fullDateLabel = fullFmt.format(cal.time),
            choreCount = count,
            isToday = offset == 0
        )
    }
}

/**
 * Fresh Meadow Home screen:
 * - Week-first header with greeting and 7-day strip
 * - Household summary card with avatar stack and Fair Shuffle CTA
 * - Pastel chore cards with non-color cues
 * - Responsive two-pane layout on tablet/foldable widths (>= 600 dp)
 */
@Composable
fun HomeScreen(
    userName: String,
    currentUserId: String,
    group: RotatoGroup,
    members: List<GroupMember>,
    tasks: List<RotatoTask>,
    isBusy: Boolean,
    isExpandedWidth: Boolean,
    lastShuffleReveal: List<ShuffleRevealItem>,
    onShuffle: () -> Unit,
    onInspectFairness: () -> Unit,
    onCompleteTask: (String) -> Unit,
    onMarkMissed: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenNewChore: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDayIndex by remember { mutableStateOf<Int?>(null) }
    var filter by remember { mutableStateOf(HomeFilter.ALL) }

    val orderedMembers = remember(members) { members.sortedBy { it.joinedAt } }
    val memberIndexByUid = remember(orderedMembers) {
        orderedMembers.withIndex().associate { (i, m) -> m.uid to i }
    }
    val weekDays = remember(tasks) { buildWeekDays(tasks) }

    val filteredTasks = remember(tasks, filter, selectedDayIndex, currentUserId) {
        tasks.filter { task ->
            val matchesFilter = when (filter) {
                HomeFilter.ALL -> true
                HomeFilter.MINE -> task.assigneeId == currentUserId
                HomeFilter.PENDING -> task.status == TaskStatus.PENDING
                HomeFilter.DONE -> task.status != TaskStatus.PENDING
            }
            val matchesDay = selectedDayIndex?.let { offset ->
                val start = dayStartMillis(offset)
                val end = start + 86_400_000L
                task.dueAt in start until end
            } ?: true
            matchesFilter && matchesDay
        }.sortedBy { it.dueAt }
    }

    val firstName = remember(userName) {
        userName.trim().substringBefore(" ").ifBlank { "there" }
    }
    val pendingCount = remember(tasks) { tasks.count { it.status == TaskStatus.PENDING } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (isExpandedWidth) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = RotatoSpacing.ScreenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1.15f),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(RotatoSpacing.CardGap)
                ) {
                    item(key = "header") {
                        GreetingHeader(firstName = firstName, groupName = group.name)
                    }
                    item(key = "week_strip") {
                        WeekStrip(
                            days = weekDays,
                            selectedDayIndex = selectedDayIndex,
                            onSelectDay = { selectedDayIndex = it }
                        )
                    }
                    item(key = "filters") {
                        FilterRow(
                            selected = filter,
                            onSelect = { filter = it },
                            hasDayFilter = selectedDayIndex != null,
                            onClearDay = { selectedDayIndex = null }
                        )
                    }
                    if (filteredTasks.isEmpty()) {
                        item(key = "empty") {
                            EmptyChoresCard(
                                hasFilters = filter != HomeFilter.ALL || selectedDayIndex != null,
                                onAddChore = onOpenNewChore,
                                onClearFilters = {
                                    filter = HomeFilter.ALL
                                    selectedDayIndex = null
                                }
                            )
                        }
                    } else {
                        items(filteredTasks, key = { it.id }) { task ->
                            ChoreCard(
                                task = task,
                                isMine = task.assigneeId == currentUserId,
                                assigneeIndex = memberIndexByUid[task.assigneeId] ?: 0,
                                onComplete = { onCompleteTask(task.id) },
                                onMiss = { onMarkMissed(task.id) },
                                onDelete = { onDeleteTask(task.id) },
                                onClick = onInspectFairness
                            )
                        }
                    }
                }

                // Right pane: household card + fairness preview
                LazyColumn(
                    modifier = Modifier.weight(0.85f),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(RotatoSpacing.CardGap)
                ) {
                    item(key = "household_pane") {
                        HouseholdSummaryCard(
                            group = group,
                            memberNames = orderedMembers.map { it.displayName },
                            pendingCount = pendingCount,
                            isBusy = isBusy,
                            onShuffle = onShuffle,
                            onInspectFairness = onInspectFairness
                        )
                    }
                    if (lastShuffleReveal.isNotEmpty()) {
                        item(key = "inline_reveal") {
                            val first = lastShuffleReveal.first()
                            RotatoCard(
                                containerColor = RotatoTheme.colors.lavenderContainer,
                                shape = RotatoRadii.Card
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Latest Fair Draw",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${first.task.title} -> ${first.pickedMember.displayName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    first.reasons.firstOrNull()?.let { reason ->
                                        Text(
                                            text = reason,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    RotatoOutlinedButton(
                                        text = "View full odds",
                                        onClick = onInspectFairness,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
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
                    GreetingHeader(firstName = firstName, groupName = group.name)
                }
                item(key = "week_strip") {
                    WeekStrip(
                        days = weekDays,
                        selectedDayIndex = selectedDayIndex,
                        onSelectDay = { selectedDayIndex = it }
                    )
                }
                item(key = "household") {
                    HouseholdSummaryCard(
                        group = group,
                        memberNames = orderedMembers.map { it.displayName },
                        pendingCount = pendingCount,
                        isBusy = isBusy,
                        onShuffle = onShuffle,
                        onInspectFairness = onInspectFairness
                    )
                }
                item(key = "filters") {
                    FilterRow(
                        selected = filter,
                        onSelect = { filter = it },
                        hasDayFilter = selectedDayIndex != null,
                        onClearDay = { selectedDayIndex = null }
                    )
                }
                if (filteredTasks.isEmpty()) {
                    item(key = "empty") {
                        EmptyChoresCard(
                            hasFilters = filter != HomeFilter.ALL || selectedDayIndex != null,
                            onAddChore = onOpenNewChore,
                            onClearFilters = {
                                filter = HomeFilter.ALL
                                selectedDayIndex = null
                            }
                        )
                    }
                } else {
                    items(filteredTasks, key = { it.id }) { task ->
                        ChoreCard(
                            task = task,
                            isMine = task.assigneeId == currentUserId,
                            assigneeIndex = memberIndexByUid[task.assigneeId] ?: 0,
                            onComplete = { onCompleteTask(task.id) },
                            onMiss = { onMarkMissed(task.id) },
                            onDelete = { onDeleteTask(task.id) },
                            onClick = onInspectFairness
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenNewChore,
            shape = RotatoRadii.Pill,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = RotatoSpacing.ScreenHorizontal, bottom = 92.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add new chore")
        }
    }
}

@Composable
private fun GreetingHeader(firstName: String, groupName: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = groupName,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Hi, $firstName",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun HouseholdSummaryCard(
    group: RotatoGroup,
    memberNames: List<String>,
    pendingCount: Int,
    isBusy: Boolean,
    onShuffle: () -> Unit,
    onInspectFairness: () -> Unit
) {
    RotatoCard(
        containerColor = RotatoTheme.colors.skyContainer,
        shape = RotatoRadii.Card,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Fair rotation ready",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$pendingCount pending chores across ${memberNames.size.coerceAtLeast(group.memberCount)} members",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (memberNames.isNotEmpty()) {
                    AvatarStack(memberNames = memberNames, maxVisible = 4, avatarSize = 30.dp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RotatoButton(
                    text = "Shuffle",
                    icon = Icons.Default.Shuffle,
                    enabled = !isBusy && pendingCount > 0,
                    onClick = onShuffle,
                    modifier = Modifier.weight(1f)
                )
                RotatoOutlinedButton(
                    text = "Odds",
                    icon = Icons.Default.AutoAwesome,
                    enabled = pendingCount > 0,
                    onClick = onInspectFairness,
                    modifier = Modifier.weight(0.85f)
                )
            }
        }
    }
}

@Composable
private fun FilterRow(
    selected: HomeFilter,
    onSelect: (HomeFilter) -> Unit,
    hasDayFilter: Boolean,
    onClearDay: () -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(HomeFilter.entries) { item ->
            RotatoChip(
                label = item.label,
                selected = selected == item,
                onClick = { onSelect(item) }
            )
        }
        if (hasDayFilter) {
            item {
                RotatoChip(
                    label = "All days",
                    selected = false,
                    onClick = onClearDay
                )
            }
        }
    }
}

@Composable
private fun EmptyChoresCard(
    hasFilters: Boolean,
    onAddChore: () -> Unit,
    onClearFilters: () -> Unit
) {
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircleOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = if (hasFilters) "No chores on this view" else "All clear for now",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (hasFilters) {
                    "Try clearing the day or status filter to see the rest of the week."
                } else {
                    "Add a rotating chore and Rotato will assign it fairly by workload."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            if (hasFilters) {
                RotatoOutlinedButton(text = "Show all chores", onClick = onClearFilters)
            } else {
                RotatoButton(text = "Add first chore", icon = Icons.Default.Add, onClick = onAddChore)
            }
        }
    }
}

@Preview(showBackground = true, name = "Home Light")
@Composable
private fun HomeScreenLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        HomeScreen(
            userName = "Alex Rivera",
            currentUserId = "u1",
            group = RotatoGroup(id = "g1", name = "Maple St. House", memberCount = 4),
            members = listOf(
                GroupMember(uid = "u1", displayName = "Alex Rivera", totalPoints = 12),
                GroupMember(uid = "u2", displayName = "Maya Chen", totalPoints = 9)
            ),
            tasks = listOf(
                RotatoTask(
                    id = "t1",
                    title = "Take out trash & recycling",
                    weight = 3,
                    recurrence = RecurrenceRule.WEEKLY,
                    assigneeId = "u1",
                    assigneeName = "Alex Rivera"
                )
            ),
            isBusy = false,
            isExpandedWidth = false,
            lastShuffleReveal = emptyList(),
            onShuffle = {},
            onInspectFairness = {},
            onCompleteTask = {},
            onMarkMissed = {},
            onDeleteTask = {},
            onOpenNewChore = {}
        )
    }
}

@Preview(showBackground = true, name = "Home Dark")
@Composable
private fun HomeScreenDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        HomeScreen(
            userName = "Alex Rivera",
            currentUserId = "u1",
            group = RotatoGroup(id = "g1", name = "Maple St. House", memberCount = 4),
            members = listOf(
                GroupMember(uid = "u1", displayName = "Alex Rivera", totalPoints = 12),
                GroupMember(uid = "u2", displayName = "Maya Chen", totalPoints = 9)
            ),
            tasks = listOf(
                RotatoTask(
                    id = "t1",
                    title = "Empty dishwasher",
                    weight = 2,
                    recurrence = RecurrenceRule.DAILY,
                    assigneeId = "u2",
                    assigneeName = "Maya Chen"
                )
            ),
            isBusy = false,
            isExpandedWidth = false,
            lastShuffleReveal = emptyList(),
            onShuffle = {},
            onInspectFairness = {},
            onCompleteTask = {},
            onMarkMissed = {},
            onDeleteTask = {},
            onOpenNewChore = {}
        )
    }
}
