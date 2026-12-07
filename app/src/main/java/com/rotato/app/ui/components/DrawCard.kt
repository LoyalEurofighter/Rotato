package com.rotato.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode

/**
 * Draw card stack for the Shuffle Reveal screen.
 * Performs a 300 ms flip animation with a haptic tick, or a calm fade when reduce-motion is enabled.
 * Announces the picked assignee via a polite TalkBack live region.
 */
@Composable
fun DrawCard(
    taskTitle: String,
    pickedMemberName: String,
    pickedMemberIndex: Int,
    pickedOddsPercent: Int,
    weightPoints: Int,
    drawGeneration: Int,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current.density

    LaunchedEffect(drawGeneration, pickedMemberName) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    val rotation by animateFloatAsState(
        targetValue = if (reduceMotion) 0f else (drawGeneration * 360f),
        animationSpec = tween(durationMillis = 300),
        label = "draw_card_flip"
    )

    Box(modifier = modifier.fillMaxWidth()) {
        // Subtle stacked card depth behind the active draw card
        RotatoCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(top = 12.dp)
                .height(176.dp),
            containerColor = RotatoTheme.colors.lavenderContainer,
            shape = RotatoRadii.Card
        ) {}

        val cardModifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                if (!reduceMotion) {
                    rotationY = rotation % 360f
                    cameraDistance = 12f * density
                }
            }
            .semantics(mergeDescendants = true) {
                liveRegion = LiveRegionMode.Polite
                contentDescription = "Drawn for $taskTitle: $pickedMemberName with $pickedOddsPercent percent odds"
            }

        AnimatedContent(
            targetState = Triple(taskTitle, pickedMemberName, pickedOddsPercent),
            transitionSpec = {
                fadeIn(tween(220)) togetherWith fadeOut(tween(150))
            },
            label = "draw_card_content"
        ) { (title, memberName, oddsPct) ->
            RotatoCard(
                modifier = cardModifier,
                containerColor = RotatoTheme.colors.mintContainer,
                shape = RotatoRadii.Card
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Fair Draw Result",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "$weightPoints pts • $oddsPct% odds",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MemberAvatar(
                            name = memberName,
                            memberIndex = pickedMemberIndex,
                            size = 46.dp
                        )
                        Column {
                            Text(
                                text = "Assigned to",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = memberName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "DrawCard Light")
@Composable
private fun DrawCardLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            DrawCard(
                taskTitle = "Empty dishwasher & wipe counters",
                pickedMemberName = "Zoe Brooks",
                pickedMemberIndex = 3,
                pickedOddsPercent = 46,
                weightPoints = 2,
                drawGeneration = 1
            )
        }
    }
}

@Preview(showBackground = true, name = "DrawCard Dark")
@Composable
private fun DrawCardDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            DrawCard(
                taskTitle = "Empty dishwasher & wipe counters",
                pickedMemberName = "Zoe Brooks",
                pickedMemberIndex = 3,
                pickedOddsPercent = 46,
                weightPoints = 2,
                drawGeneration = 1
            )
        }
    }
}
