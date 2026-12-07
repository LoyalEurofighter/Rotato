package com.rotato.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rotato.app.ui.screens.ActivityScreen
import com.rotato.app.ui.screens.AuthScreen
import com.rotato.app.ui.screens.GroupLobbyScreen
import com.rotato.app.ui.screens.MembersScreen
import com.rotato.app.ui.screens.PunishmentsScreen
import com.rotato.app.ui.screens.TasksScreen

private data class NavTab(val label: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RotatoApp(viewModel: RotatoViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = remember {
        listOf(
            NavTab("Tasks", Icons.Default.Checklist),
            NavTab("Members", Icons.Default.Groups),
            NavTab("Punishments", Icons.Default.Gavel),
            NavTab("Activity", Icons.Default.History)
        )
    }

    LaunchedEffect(state.message) {
        val msg = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeMessage()
    }

    val user = state.user
    val group = state.selectedGroup

    if (user == null) {
        Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
            Box(Modifier.padding(padding)) {
                AuthScreen(
                    isBusy = state.isBusy,
                    hasRealFirebaseConfig = state.hasRealFirebaseConfig,
                    onSignIn = viewModel::signInWithEmail,
                    onSignUp = viewModel::signUpWithEmail,
                    onGuestSignIn = viewModel::signInAsGuest,
                    onLaunchDemo = viewModel::launchDemoMode
                )
            }
        }
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = group?.name ?: if (state.isDemoMode) "Rotato (Demo)" else "Rotato"
                    )
                },
                navigationIcon = {
                    if (group != null) {
                        IconButton(onClick = { viewModel.clearSelectedGroup() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to groups")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.signOut() }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out")
                    }
                }
            )
        },
        bottomBar = {
            if (group != null) {
                NavigationBar {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            if (group == null) {
                GroupLobbyScreen(
                    userName = user.displayName,
                    groups = state.groups,
                    onSelectGroup = {
                        selectedTab = 0
                        viewModel.selectGroup(it)
                    },
                    onCreateGroup = viewModel::createGroup,
                    onJoinGroup = viewModel::joinGroupByInviteCode
                )
            } else {
                when (selectedTab) {
                    0 -> TasksScreen(
                        currentUserId = user.uid,
                        tasks = state.tasks,
                        memberCount = state.members.size.coerceAtLeast(group.memberCount),
                        isBusy = state.isBusy,
                        onShuffle = viewModel::shuffleTasks,
                        onCompleteTask = viewModel::completeTask,
                        onMarkMissed = viewModel::markTaskMissed,
                        onDeleteTask = viewModel::deleteTask,
                        onCreateTask = viewModel::createTask
                    )
                    1 -> MembersScreen(
                        group = group,
                        members = state.members,
                        isDemoMode = state.isDemoMode,
                        onRegenerateInviteCode = viewModel::regenerateInviteCode,
                        onCopyInviteCode = { code ->
                            // Trigger snackbar feedback via copy confirmation
                            viewModel.consumeMessage()
                        },
                        onSimulateMemberJoin = viewModel::simulateMemberJoin
                    )
                    2 -> PunishmentsScreen(
                        punishments = state.punishments,
                        pool = state.punishmentPool,
                        members = state.members,
                        onServePunishment = viewModel::servePunishment,
                        onAddPoolTemplate = viewModel::addPunishmentTemplate,
                        onRemovePoolTemplate = viewModel::removePunishmentTemplate,
                        onAssignPunishment = viewModel::assignPunishment
                    )
                    else -> ActivityScreen(activity = state.activity)
                }
            }
        }
    }
}
