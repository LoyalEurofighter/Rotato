package com.rotato.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rotato.app.ui.components.FloatingNavPill
import com.rotato.app.ui.components.RotatoNavDestination
import com.rotato.app.ui.components.RotatoNavRail
import com.rotato.app.ui.screens.AuthScreen
import com.rotato.app.ui.screens.GroupLobbyScreen
import com.rotato.app.ui.screens.GroupScreen
import com.rotato.app.ui.screens.HomeScreen
import com.rotato.app.ui.screens.InsightsScreen
import com.rotato.app.ui.screens.NewChoreScreen
import com.rotato.app.ui.screens.PunishmentsScreen
import com.rotato.app.ui.screens.ShuffleRevealScreen

/**
 * Root navigation host for Fresh Meadow Rotato:
 * - FloatingNavPill on compact phones (< 600 dp)
 * - RotatoNavRail + two-pane Home on tablets/foldables (>= 600 dp)
 * - Dedicated full-screen flows for Shuffle Reveal and New Chore
 */
@Composable
fun RotatoApp(viewModel: RotatoViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNewChore by remember { mutableStateOf(false) }

    val destinations = remember {
        listOf(
            RotatoNavDestination("home", "Home", Icons.Default.Home),
            RotatoNavDestination("insights", "Insights", Icons.Default.BarChart),
            RotatoNavDestination("punishments", "Punishments", Icons.Default.Gavel),
            RotatoNavDestination("group", "Group", Icons.Default.Groups)
        )
    }

    LaunchedEffect(state.message) {
        val msg = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeMessage()
    }

    val user = state.user
    val group = state.selectedGroup

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            when {
                user == null -> {
                    AuthScreen(
                        isBusy = state.isBusy,
                        hasRealFirebaseConfig = state.hasRealFirebaseConfig,
                        onSignIn = viewModel::signInWithEmail,
                        onSignUp = viewModel::signUpWithEmail,
                        onGuestSignIn = viewModel::signInAsGuest,
                        onLaunchDemo = viewModel::launchDemoMode
                    )
                }

                group == null -> {
                    GroupLobbyScreen(
                        userName = user.displayName,
                        groups = state.groups,
                        onSelectGroup = {
                            selectedTab = 0
                            showNewChore = false
                            viewModel.selectGroup(it)
                        },
                        onCreateGroup = viewModel::createGroup,
                        onJoinGroup = viewModel::joinGroupByInviteCode,
                        onSignOut = viewModel::signOut
                    )
                }

                showNewChore -> {
                    NewChoreScreen(
                        members = state.members,
                        punishmentPool = state.punishmentPool,
                        isBusy = state.isBusy,
                        onBack = { showNewChore = false },
                        onCreate = { title, desc, weight, recurrence, customDays, dueInDays, punishment ->
                            viewModel.createTask(
                                title = title,
                                description = desc,
                                weight = weight,
                                recurrence = recurrence,
                                customIntervalDays = customDays,
                                dueInDays = dueInDays,
                                punishmentTitle = punishment
                            )
                            showNewChore = false
                        }
                    )
                }

                state.lastShuffleReveal.isNotEmpty() -> {
                    ShuffleRevealScreen(
                        items = state.lastShuffleReveal,
                        isBusy = state.isBusy,
                        onRedraw = viewModel::shuffleTasks,
                        onDone = viewModel::clearShuffleReveal
                    )
                }

                else -> {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        val isExpanded = maxWidth >= 600.dp

                        if (isExpanded) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                RotatoNavRail(
                                    destinations = destinations,
                                    selectedIndex = selectedTab,
                                    onSelect = { selectedTab = it }
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    ActiveTabContent(
                                        selectedTab = selectedTab,
                                        isExpandedWidth = true,
                                        state = state,
                                        user = user,
                                        group = group,
                                        themeMode = themeMode,
                                        viewModel = viewModel,
                                        onOpenNewChore = { showNewChore = true }
                                    )
                                }
                            }
                        } else {
                            Box(modifier = Modifier.fillMaxSize()) {
                                ActiveTabContent(
                                    selectedTab = selectedTab,
                                    isExpandedWidth = false,
                                    state = state,
                                    user = user,
                                    group = group,
                                    themeMode = themeMode,
                                    viewModel = viewModel,
                                    onOpenNewChore = { showNewChore = true }
                                )
                                FloatingNavPill(
                                    destinations = destinations,
                                    selectedIndex = selectedTab,
                                    onSelect = { selectedTab = it },
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveTabContent(
    selectedTab: Int,
    isExpandedWidth: Boolean,
    state: RotatoUiState,
    user: com.rotato.app.data.model.RotatoUser,
    group: com.rotato.app.data.model.RotatoGroup,
    themeMode: com.rotato.app.ui.theme.ThemeMode,
    viewModel: RotatoViewModel,
    onOpenNewChore: () -> Unit
) {
    when (selectedTab) {
        0 -> HomeScreen(
            userName = user.displayName,
            currentUserId = user.uid,
            group = group,
            members = state.members,
            tasks = state.tasks,
            isBusy = state.isBusy,
            isExpandedWidth = isExpandedWidth,
            lastShuffleReveal = state.lastShuffleReveal,
            onShuffle = viewModel::shuffleTasks,
            onInspectFairness = viewModel::openRevealForPendingTasks,
            onCompleteTask = viewModel::completeTask,
            onMarkMissed = viewModel::markTaskMissed,
            onDeleteTask = viewModel::deleteTask,
            onOpenNewChore = onOpenNewChore
        )

        1 -> InsightsScreen(
            members = state.members,
            tasks = state.tasks,
            punishments = state.punishments,
            activity = state.activity,
            onServePunishment = viewModel::servePunishment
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

        else -> GroupScreen(
            group = group,
            members = state.members,
            isDemoMode = state.isDemoMode,
            themeMode = themeMode,
            onThemeModeChange = viewModel::setThemeMode,
            onRegenerateInviteCode = viewModel::regenerateInviteCode,
            onCopyInviteCode = { viewModel.consumeMessage() },
            onSimulateMemberJoin = viewModel::simulateMemberJoin,
            onSwitchGroup = viewModel::clearSelectedGroup,
            onSignOut = viewModel::signOut
        )
    }
}
