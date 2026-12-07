package com.rotato.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.data.model.RecurrenceRule
import com.rotato.app.data.model.RotatoTask
import com.rotato.app.data.model.TaskStatus
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoSpacing
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun choreContainerColor(task: RotatoTask, isMine: Boolean): Color {
    val colors = RotatoTheme.colors
    if (task.status == TaskStatus.COMPLETED) return MaterialTheme.colorScheme.surface
    if (isMine) return colors.mintContainer
    return when (task.recurrence) {
        RecurrenceRule.DAILY -> colors.peachContainer
        RecurrenceRule.BIWEEKLY -> colors.lavenderContainer
        RecurrenceRule.MONTHLY -> colors.skyContainer
        RecurrenceRule.WEEKLY -> MaterialTheme.colorScheme.surface
        RecurrenceRule.CUSTOM_DAYS -> colors.skyContainer
        RecurrenceRule.ONCE -> MaterialTheme.colorScheme.surface
    }
}

fun formatRelativeDue(dueAt: Long, nowMillis: Long = System.currentTimeMillis()): String {
    val calNow = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val calDue = Calendar.getInstance().apply {
        timeInMillis = dueAt
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val diffDays = ((calDue.timeInMillis - calNow.timeInMillis) / 86_400_000L).toInt()
    return when {
        diffDays < 0 -> "Overdue"
        diffDays == 0 -> "Due today"
        diffDays == 1 -> "Due tomorrow"
        else -> {
            val fmt = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
            "Due ${fmt.format(Date(dueAt))}"
        }
    }
}

/**
 * Fresh Meadow chore card with pastel tint, 48 dp checkbox target, non-color badges,
 * and merged TalkBack semantics.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChoreCard(
    task: RotatoTask,
    isMine: Boolean,
    assigneeIndex: Int,
    onComplete: () -> Unit,
    onMiss: () -> Unit,
    onDelete: () -> Unit,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val haptic = LocalHapticFeedback.current
    val isDone = task.status == TaskStatus.COMPLETED
    val isPending = task.status == TaskStatus.PENDING
    val dueLabel = remember(task.dueAt) { formatRelativeDue(task.dueAt) }
    val containerColor = choreContainerColor(task, isMine)
    val recurrenceLabel = if (task.recurrence == RecurrenceRule.CUSTOM_DAYS) {
        "Every ${task.customIntervalDays}d"
    } else {
        task.recurrence.label
    }
    val statusText = when (task.status) {
        TaskStatus.COMPLETED -> "done"
        TaskStatus.MISSED -> "missed"
        TaskStatus.PENDING -> "not done"
    }
    val ownerText = if (isMine) "you" else task.assigneeName

    val checkScale by animateFloatAsState(
        targetValue = if (isDone) 1f else 0.94f,
        animationSpec = if (reduceMotion) tween(120) else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "chore_check_scale"
    )
    val checkBg by animateColorAsState(
        targetValue = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        animationSpec = tween(160),
        label = "chore_check_bg"
    )

    RotatoCard(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "${task.title}, assigned to $ownerText, $dueLabel, $statusText"
            },
        containerColor = containerColor,
        shape = RotatoRadii.Card,
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 48 dp accessible checkbox touch target
                Box(
                    modifier = Modifier
                        .size(RotatoSpacing.MinTouchTarget)
                        .clip(RotatoRadii.Pill)
                        .clickable(enabled = isPending) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onComplete()
                        }
                        .semantics {
                            role = Role.Checkbox
                            stateDescription = if (isDone) "Completed" else "Not completed"
                            contentDescription = "Mark ${task.title} complete"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .scale(checkScale)
                            .clip(RotatoRadii.Pill)
                            .background(checkBg)
                            .border(
                                width = 2.dp,
                                color = if (isDone) MaterialTheme.colorScheme.primary else RotatoTheme.colors.outlineStrong,
                                shape = RotatoRadii.Pill
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    if (task.description.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(RotatoSpacing.MinTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete ${task.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Non-color meta line: avatar + owner badge, recurrence, due date, weight
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetaPill(
                    text = if (isMine) "Yours" else task.assigneeName,
                    leadingContent = {
                        MemberAvatar(
                            name = task.assigneeName,
                            memberIndex = assigneeIndex,
                            size = 20.dp
                        )
                    }
                )
                MetaPill(
                    text = dueLabel,
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )
                MetaPill(
                    text = recurrenceLabel,
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )
                MetaPill(text = "${task.weight} pts")
            }

            if (task.punishmentTitle.isNotBlank() && isPending) {
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Gavel,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "If missed: ${task.punishmentTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (isPending) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RotatoButton(
                        text = "Complete",
                        icon = Icons.Default.Check,
                        onClick = onComplete,
                        modifier = Modifier.weight(1f)
                    )
                    RotatoOutlinedButton(
                        text = "Missed",
                        icon = Icons.Default.Gavel,
                        onClick = onMiss,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaPill(
    text: String,
    leadingContent: (@Composable () -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(RotatoRadii.Pill)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RotatoRadii.Pill)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        if (leadingContent != null) {
            leadingContent()
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true, name = "ChoreCard Light")
@Composable
private fun ChoreCardLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChoreCard(
                task = RotatoTask(
                    id = "1",
                    title = "Take out trash & recycling",
                    description = "Roll bins to the curb before 7 AM.",
                    weight = 3,
                    recurrence = RecurrenceRule.WEEKLY,
                    assigneeName = "Alex Rivera",
                    punishmentTitle = "Buy coffee for the group"
                ),
                isMine = true,
                assigneeIndex = 1,
                onComplete = {},
                onMiss = {},
                onDelete = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "ChoreCard Dark")
@Composable
private fun ChoreCardDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChoreCard(
                task = RotatoTask(
                    id = "2",
                    title = "Deep-clean living room",
                    weight = 4,
                    recurrence = RecurrenceRule.BIWEEKLY,
                    assigneeName = "Liam Patel"
                ),
                isMine = false,
                assigneeIndex = 2,
                onComplete = {},
                onMiss = {},
                onDelete = {}
            )
        }
    }
}
