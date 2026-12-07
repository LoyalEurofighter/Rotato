package com.rotato.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.data.model.GroupMember
import com.rotato.app.data.model.RotatoGroup
import com.rotato.app.ui.components.MemberAvatar
import com.rotato.app.ui.components.RotatoButton
import com.rotato.app.ui.components.RotatoCard
import com.rotato.app.ui.components.RotatoChip
import com.rotato.app.ui.components.RotatoOutlinedButton
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoSpacing
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode

/**
 * Fresh Meadow Group screen:
 * - Shareable invite code card with Copy, Share, and Rotate actions
 * - Per-device Theme setting (System / Light / Dark) persisted via DataStore
 * - Household member list with deterministic avatars & fairness points
 * - Switch group & Sign out actions
 */
@Composable
fun GroupScreen(
    group: RotatoGroup,
    members: List<GroupMember>,
    isDemoMode: Boolean,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onRegenerateInviteCode: () -> Unit,
    onCopyInviteCode: (String) -> Unit,
    onSimulateMemberJoin: (String) -> Unit,
    onSwitchGroup: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var showAddMemberDialog by remember { mutableStateOf(false) }

    val orderedMembers = remember(members) { members.sortedBy { it.joinedAt } }
    val rankedMembers = remember(orderedMembers) {
        orderedMembers.withIndex()
            .sortedByDescending { it.value.totalPoints }
    }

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
                    text = if (isDemoMode) "Interactive Demo Household" else "Household & Settings",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = group.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (group.description.isNotBlank()) {
                    Text(
                        text = group.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item(key = "invite_card") {
            RotatoCard(
                containerColor = RotatoTheme.colors.mintContainer,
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
                        Column {
                            Text(
                                text = "Invite code",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = group.inviteCode.ifBlank { "ROT-XXXXXX" },
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = onRegenerateInviteCode,
                            modifier = Modifier.size(RotatoSpacing.MinTouchTarget)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Rotate invite code",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Text(
                        text = "Invite unlimited household members with this code.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RotatoButton(
                            text = "Copy",
                            icon = Icons.Default.ContentCopy,
                            onClick = {
                                clipboard.setText(AnnotatedString(group.inviteCode))
                                onCopyInviteCode(group.inviteCode)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        RotatoOutlinedButton(
                            text = "Share",
                            icon = Icons.Default.Share,
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Join '${group.name}' on Rotato with invite code: ${group.inviteCode}"
                                    )
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(sendIntent, "Share invite code"))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (isDemoMode) {
                        RotatoOutlinedButton(
                            text = "Simulate member joining",
                            icon = Icons.Default.PersonAdd,
                            onClick = { showAddMemberDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        item(key = "theme_setting") {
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
                        text = "Appearance",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Choose Fresh Meadow light, dark, or follow your device setting.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            RotatoChip(
                                label = mode.label,
                                selected = themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item(key = "members_header") {
            Text(
                text = "Members (${members.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        itemsIndexed(rankedMembers, key = { _, pair -> pair.value.uid }) { rank, (joinIndex, member) ->
            RotatoCard(
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RotatoRadii.ListRow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MemberAvatar(
                        name = member.displayName,
                        memberIndex = joinIndex,
                        size = 42.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = member.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (member.role == "admin") {
                                Text(
                                    text = "• Admin",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text(
                            text = "${member.completedCount} done • ${member.missedCount} missed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${member.totalPoints} pts",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "#${rank + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item(key = "account_actions") {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RotatoOutlinedButton(
                    text = "Switch group",
                    icon = Icons.Default.SwapHoriz,
                    onClick = onSwitchGroup,
                    modifier = Modifier.weight(1f)
                )
                RotatoOutlinedButton(
                    text = "Sign out",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    onClick = onSignOut,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showAddMemberDialog) {
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddMemberDialog = false },
            title = { Text("Simulate invite join") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Member display name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                RotatoButton(
                    text = "Join group",
                    onClick = {
                        onSimulateMemberJoin(newName)
                        showAddMemberDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAddMemberDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Preview(showBackground = true, name = "Group Light")
@Composable
private fun GroupScreenLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        GroupScreen(
            group = RotatoGroup(id = "g1", name = "Maple St. House", inviteCode = "ROT-42FAIR"),
            members = listOf(
                GroupMember(uid = "1", displayName = "Alex Rivera", role = "admin", completedCount = 5, totalPoints = 12),
                GroupMember(uid = "2", displayName = "Maya Chen", completedCount = 4, totalPoints = 9)
            ),
            isDemoMode = true,
            themeMode = ThemeMode.SYSTEM,
            onThemeModeChange = {},
            onRegenerateInviteCode = {},
            onCopyInviteCode = {},
            onSimulateMemberJoin = {},
            onSwitchGroup = {},
            onSignOut = {}
        )
    }
}

@Preview(showBackground = true, name = "Group Dark")
@Composable
private fun GroupScreenDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        GroupScreen(
            group = RotatoGroup(id = "g1", name = "Maple St. House", inviteCode = "ROT-42FAIR"),
            members = listOf(
                GroupMember(uid = "1", displayName = "Alex Rivera", role = "admin", completedCount = 5, totalPoints = 12)
            ),
            isDemoMode = true,
            themeMode = ThemeMode.DARK,
            onThemeModeChange = {},
            onRegenerateInviteCode = {},
            onCopyInviteCode = {},
            onSimulateMemberJoin = {},
            onSwitchGroup = {},
            onSignOut = {}
        )
    }
}
