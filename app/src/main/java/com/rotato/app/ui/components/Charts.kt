package com.rotato.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode
import kotlin.math.abs

data class OddsBarEntry(
    val name: String,
    val memberIndex: Int,
    val percent: Int,
    val detail: String = ""
)

/**
 * Horizontal fairness odds breakdown.
 * Never relies on color alone: every member row displays avatar initials, name, exact percentage,
 * and plain-language detail alongside the bar.
 */
@Composable
fun OddsBar(
    entries: List<OddsBarEntry>,
    modifier: Modifier = Modifier
) {
    val colors = RotatoTheme.colors
    val scheme = MaterialTheme.colorScheme
    val maxPercent = entries.maxOfOrNull { it.percent }?.coerceAtLeast(1) ?: 100

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        entries.forEach { entry ->
            val fraction = (entry.percent.toFloat() / maxPercent.toFloat()).coerceIn(0.06f, 1f)
            val barColor = colors.memberChartColor(entry.memberIndex)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${entry.name}, ${entry.percent}% chance. ${entry.detail}"
                    },
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        MemberAvatar(
                            name = entry.name,
                            memberIndex = entry.memberIndex,
                            size = 24.dp
                        )
                        Column {
                            Text(
                                text = entry.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = scheme.onSurface
                            )
                            if (entry.detail.isNotBlank()) {
                                Text(
                                    text = entry.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Text(
                        text = "${entry.percent}%",
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RotatoRadii.Pill)
                        .background(scheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxHeight()
                            .clip(RotatoRadii.Pill)
                            .background(barColor)
                    )
                }
            }
        }
    }
}

data class WorkloadDivergingEntry(
    val name: String,
    val memberIndex: Int,
    val points: Int,
    val deltaFromAverage: Double
)

/**
 * Diverging workload bar chart centered on the household average.
 * Lighter-than-average members extend left; heavier-than-average extend right.
 * Always includes explicit numeric delta and total points labels.
 */
@Composable
fun DivergingBar(
    entries: List<WorkloadDivergingEntry>,
    averagePoints: Double,
    modifier: Modifier = Modifier
) {
    val colors = RotatoTheme.colors
    val scheme = MaterialTheme.colorScheme
    val maxAbsDelta = entries.maxOfOrNull { abs(it.deltaFromAverage) }?.coerceAtLeast(1.0) ?: 1.0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Lighter load",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant
            )
            Text(
                text = "Avg ${"%.1f".format(averagePoints)} pts",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurface
            )
            Text(
                text = "Heavier load",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant
            )
        }

        entries.forEach { entry ->
            val deltaRounded = entry.deltaFromAverage
            val deltaText = when {
                abs(deltaRounded) < 0.05 -> "Even"
                deltaRounded > 0 -> "+${"%.1f".format(deltaRounded)} pts"
                else -> "${"%.1f".format(deltaRounded)} pts"
            }
            val barFraction = (abs(deltaRounded) / maxAbsDelta).toFloat().coerceIn(0.08f, 1f)
            val barColor = colors.memberChartColor(entry.memberIndex)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${entry.name}, ${entry.points} points, $deltaText from average"
                    },
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MemberAvatar(
                            name = entry.name,
                            memberIndex = entry.memberIndex,
                            size = 24.dp
                        )
                        Text(
                            text = entry.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.onSurface
                        )
                    }
                    Text(
                        text = "${entry.points} pts ($deltaText)",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant
                    )
                }

                // Diverging bar track with center axis
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left half (below average)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RotatoRadii.Pill)
                            .background(scheme.surfaceVariant),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        if (deltaRounded < -0.05) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(barFraction)
                                    .fillMaxHeight()
                                    .clip(RotatoRadii.Pill)
                                    .background(barColor)
                            )
                        }
                    }

                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(colors.outlineStrong)
                    )
                    Spacer(Modifier.width(4.dp))

                    // Right half (above average)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RotatoRadii.Pill)
                            .background(scheme.surfaceVariant),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (deltaRounded > 0.05) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(barFraction)
                                    .fillMaxHeight()
                                    .clip(RotatoRadii.Pill)
                                    .background(barColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Charts Light")
@Composable
private fun ChartsLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            OddsBar(
                entries = listOf(
                    OddsBarEntry("Zoe Brooks", 3, 46, "Lightest load (5 pts)"),
                    OddsBarEntry("Liam Patel", 2, 29, "7 pts (+2)"),
                    OddsBarEntry("Maya Chen", 0, 17, "9 pts (+4)"),
                    OddsBarEntry("Alex Rivera", 1, 8, "12 pts (+7)")
                )
            )
            DivergingBar(
                entries = listOf(
                    WorkloadDivergingEntry("Alex Rivera", 1, 12, 3.75),
                    WorkloadDivergingEntry("Maya Chen", 0, 9, 0.75),
                    WorkloadDivergingEntry("Liam Patel", 2, 7, -1.25),
                    WorkloadDivergingEntry("Zoe Brooks", 3, 5, -3.25)
                ),
                averagePoints = 8.25
            )
        }
    }
}

@Preview(showBackground = true, name = "Charts Dark")
@Composable
private fun ChartsDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            OddsBar(
                entries = listOf(
                    OddsBarEntry("Zoe Brooks", 3, 46, "Lightest load (5 pts)"),
                    OddsBarEntry("Liam Patel", 2, 29, "7 pts (+2)")
                )
            )
        }
    }
}
