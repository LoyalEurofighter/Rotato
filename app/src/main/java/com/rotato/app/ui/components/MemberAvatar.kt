package com.rotato.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode

/**
 * Extracts 1-2 uppercase initials from a display name so member identity never relies on color alone.
 */
fun initialsForName(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}

/**
 * Deterministic member avatar with stable fill across light/dark themes and initials ink.
 * For groups with >8 members, adds a distinct outer ring accent.
 */
@Composable
fun MemberAvatar(
    name: String,
    memberIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val colors = RotatoTheme.colors
    val fill = colors.memberAvatarColor(memberIndex)
    val needsRing = colors.memberNeedsRingVariant(memberIndex)
    val initials = initialsForName(name)

    Box(
        modifier = modifier
            .size(size)
            .clip(RotatoRadii.Pill)
            .background(fill)
            .then(
                if (needsRing) {
                    Modifier.border(2.dp, colors.outlineStrong, RotatoRadii.Pill)
                } else {
                    Modifier.border(1.dp, MaterialTheme.colorScheme.surface, RotatoRadii.Pill)
                }
            )
            .semantics {
                contentDescription = name
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = if (size < 32.dp) 11.sp else 12.sp
            ),
            color = colors.avatarInk,
            maxLines = 1
        )
    }
}

/**
 * Compact overlapping row of member avatars with a "+N" overflow pill for large households.
 */
@Composable
fun AvatarStack(
    memberNames: List<String>,
    modifier: Modifier = Modifier,
    maxVisible: Int = 4,
    avatarSize: Dp = 32.dp
) {
    val visible = memberNames.take(maxVisible)
    val overflow = (memberNames.size - visible.size).coerceAtLeast(0)

    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "${memberNames.size} household members"
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        visible.forEachIndexed { idx, name ->
            MemberAvatar(
                name = name,
                memberIndex = idx,
                size = avatarSize,
                modifier = Modifier.offset(x = (-6 * idx).dp)
            )
        }
        if (overflow > 0) {
            Box(
                modifier = Modifier
                    .offset(x = (-6 * visible.size).dp)
                    .size(avatarSize)
                    .clip(RotatoRadii.Pill)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.surface, RotatoRadii.Pill),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+$overflow",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Avatars Light")
@Composable
private fun MemberAvatarLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MemberAvatar(name = "Maya Chen", memberIndex = 0)
            MemberAvatar(name = "Alex Rivera", memberIndex = 1)
            AvatarStack(listOf("Maya Chen", "Alex Rivera", "Liam Patel", "Zoe Brooks", "Noor Ali"))
        }
    }
}

@Preview(showBackground = true, name = "Avatars Dark")
@Composable
private fun MemberAvatarDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MemberAvatar(name = "Maya Chen", memberIndex = 0)
            MemberAvatar(name = "Alex Rivera", memberIndex = 1)
            AvatarStack(listOf("Maya Chen", "Alex Rivera", "Liam Patel", "Zoe Brooks", "Noor Ali"))
        }
    }
}
