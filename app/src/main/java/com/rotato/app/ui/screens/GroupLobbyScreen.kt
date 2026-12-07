package com.rotato.app.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.data.model.RotatoGroup
import com.rotato.app.ui.components.RotatoButton
import com.rotato.app.ui.components.RotatoCard
import com.rotato.app.ui.components.RotatoOutlinedButton
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoSpacing
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode

/**
 * Fresh Meadow Join & Household Lobby screen with inline invite-code validation.
 */
@Composable
fun GroupLobbyScreen(
    userName: String,
    groups: List<RotatoGroup>,
    onSelectGroup: (RotatoGroup) -> Unit,
    onCreateGroup: (String, String) -> Unit,
    onJoinGroup: (String) -> Unit,
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            horizontal = RotatoSpacing.ScreenHorizontal,
            vertical = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(RotatoSpacing.CardGap)
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Your households",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Hi, ${userName.substringBefore(" ").ifBlank { "there" }}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.size(RotatoSpacing.MinTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign out",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        item(key = "actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RotatoButton(
                    text = "New group",
                    icon = Icons.Default.Add,
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.weight(1f)
                )
                RotatoOutlinedButton(
                    text = "Join code",
                    icon = Icons.Default.GroupAdd,
                    onClick = { showJoinDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (groups.isEmpty()) {
            item(key = "empty") {
                RotatoCard(
                    containerColor = RotatoTheme.colors.skyContainer,
                    shape = RotatoRadii.Card,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No households yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Create a rotation group or enter an invite code to join one.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(groups, key = { it.id }) { group ->
                RotatoCard(
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RotatoRadii.Card,
                    onClick = { onSelectGroup(group) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = group.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${group.memberCount} members",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (group.description.isNotBlank()) {
                            Text(
                                text = group.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Invite code: ${group.inviteCode}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var nameError by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create household") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameError = false
                        },
                        label = { Text("Household name") },
                        isError = nameError,
                        supportingText = if (nameError) ({ Text("Name is required") }) else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                RotatoButton(
                    text = "Create",
                    onClick = {
                        if (name.isBlank()) {
                            nameError = true
                        } else {
                            onCreateGroup(name, description)
                            showCreateDialog = false
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showJoinDialog) {
        var code by remember { mutableStateOf("") }
        var codeError by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showJoinDialog = false },
            title = { Text("Join via invite code") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter the household's ROT-XXXXXX invite code.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = code,
                        onValueChange = {
                            code = it.uppercase()
                            codeError = false
                        },
                        label = { Text("Invite code") },
                        placeholder = { Text("ROT-42FAIR") },
                        isError = codeError,
                        supportingText = if (codeError) {
                            { Text("Invite code must be at least 4 characters") }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                RotatoButton(
                    text = "Join",
                    onClick = {
                        if (code.trim().length < 4) {
                            codeError = true
                        } else {
                            onJoinGroup(code)
                            showJoinDialog = false
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showJoinDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Preview(showBackground = true, name = "GroupLobby Light")
@Composable
private fun GroupLobbyLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        GroupLobbyScreen(
            userName = "Alex Rivera",
            groups = listOf(
                RotatoGroup(
                    id = "g1",
                    name = "Maple St. House",
                    description = "Shared chores, fair weighted rotation.",
                    inviteCode = "ROT-42FAIR",
                    memberCount = 4
                )
            ),
            onSelectGroup = {},
            onCreateGroup = { _, _ -> },
            onJoinGroup = {}
        )
    }
}

@Preview(showBackground = true, name = "GroupLobby Dark")
@Composable
private fun GroupLobbyDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        GroupLobbyScreen(
            userName = "Alex Rivera",
            groups = emptyList(),
            onSelectGroup = {},
            onCreateGroup = { _, _ -> },
            onJoinGroup = {}
        )
    }
}
