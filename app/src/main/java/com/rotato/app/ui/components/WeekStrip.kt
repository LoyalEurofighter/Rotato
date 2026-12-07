package com.rotato.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode

data class WeekDayItem(
    val dayIndex: Int, // 0 = today, 1 = tomorrow, ...
    val shortDayName: String,
    val dayOfMonth: String,
    val fullDateLabel: String,
    val choreCount: Int,
    val isToday: Boolean = false
)

/**
 * Week-first 7-day strip for Home.
 * Each day pill meets >= 48 dp touch target and announces date, selected state, and chore count.
 */
@Composable
fun WeekStrip(
    days: List<WeekDayItem>,
    selectedDayIndex: Int?,
    onSelectDay: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        days.forEach { day ->
            DayPill(
                day = day,
                isSelected = selectedDayIndex == day.dayIndex,
                onClick = {
                    if (selectedDayIndex == day.dayIndex) onSelectDay(null)
                    else onSelectDay(day.dayIndex)
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun DayPill(
    day: WeekDayItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val isDark = RotatoTheme.colors.isDark
    val containerColor = if (isSelected) scheme.primary else scheme.surface
    val primaryText = if (isSelected) scheme.onPrimary else scheme.onSurface
    val secondaryText = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant
    val border = when {
        isSelected -> null
        day.isToday -> BorderStroke(1.5.dp, scheme.primary)
        isDark -> BorderStroke(1.dp, scheme.outline)
        else -> null
    }
    val choreLabel = when (day.choreCount) {
        0 -> "no chores"
        1 -> "1 chore"
        else -> "${day.choreCount} chores"
    }

    Surface(
        onClick = onClick,
        shape = RotatoRadii.Pill,
        color = containerColor,
        border = border,
        shadowElevation = if (isDark || isSelected) 0.dp else 2.dp,
        modifier = modifier
            .heightIn(min = 68.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Tab
                selected = isSelected
                contentDescription = "${day.fullDateLabel}, $choreLabel" +
                    if (day.isToday) ", today" else ""
            }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = day.shortDayName,
                style = MaterialTheme.typography.labelSmall,
                color = secondaryText,
                maxLines = 1
            )
            Text(
                text = day.dayOfMonth,
                style = MaterialTheme.typography.titleSmall,
                color = primaryText,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(RotatoRadii.Pill)
                    .background(
                        if (day.choreCount > 0) {
                            if (isSelected) scheme.onPrimary else scheme.primary
                        } else {
                            containerColor
                        }
                    )
            )
        }
    }
}

@Preview(showBackground = true, name = "WeekStrip Light")
@Composable
private fun WeekStripLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            WeekStrip(
                days = sampleWeekDays(),
                selectedDayIndex = 0,
                onSelectDay = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "WeekStrip Dark")
@Composable
private fun WeekStripDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            WeekStrip(
                days = sampleWeekDays(),
                selectedDayIndex = 2,
                onSelectDay = {}
            )
        }
    }
}

private fun sampleWeekDays() = listOf(
    WeekDayItem(0, "Mon", "7", "Monday Dec 7", 2, isToday = true),
    WeekDayItem(1, "Tue", "8", "Tuesday Dec 8", 1),
    WeekDayItem(2, "Wed", "9", "Wednesday Dec 9", 1),
    WeekDayItem(3, "Thu", "10", "Thursday Dec 10", 0),
    WeekDayItem(4, "Fri", "11", "Friday Dec 11", 1),
    WeekDayItem(5, "Sat", "12", "Saturday Dec 12", 1),
    WeekDayItem(6, "Sun", "13", "Sunday Dec 13", 0)
)
