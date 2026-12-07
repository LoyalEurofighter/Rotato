package com.rotato.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseApp
import com.rotato.app.data.model.ActivityItem
import com.rotato.app.data.model.GroupMember
import com.rotato.app.data.model.Punishment
import com.rotato.app.data.model.PunishmentTemplate
import com.rotato.app.data.model.RecurrenceRule
import com.rotato.app.data.model.RotatoGroup
import com.rotato.app.data.model.RotatoTask
import com.rotato.app.data.model.RotatoUser
import com.rotato.app.data.model.TaskStatus
import com.rotato.app.data.repository.FirebaseRotatoRepository
import com.rotato.app.data.repository.LocalDemoRotatoRepository
import com.rotato.app.data.repository.RotatoRepository
import com.rotato.app.data.repository.SettingsRepository
import com.rotato.app.domain.FairnessEngine
import com.rotato.app.ui.theme.ThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MemberOdds(
    val member: GroupMember,
    val memberIndex: Int,
    val probabilityPercent: Int,
    val totalWorkload: Int,
    val reason: String
)

data class ShuffleRevealItem(
    val task: RotatoTask,
    val pickedMember: GroupMember,
    val pickedMemberIndex: Int,
    val odds: List<MemberOdds>,
    val reasons: List<String>
)

data class RotatoUiState(
    val user: RotatoUser? = null,
    val isDemoMode: Boolean = false,
    val hasRealFirebaseConfig: Boolean = false,
    val isBusy: Boolean = false,
    val groups: List<RotatoGroup> = emptyList(),
    val selectedGroup: RotatoGroup? = null,
    val members: List<GroupMember> = emptyList(),
    val tasks: List<RotatoTask> = emptyList(),
    val punishments: List<Punishment> = emptyList(),
    val punishmentPool: List<PunishmentTemplate> = emptyList(),
    val activity: List<ActivityItem> = emptyList(),
    val lastShuffleReveal: List<ShuffleRevealItem> = emptyList(),
    val message: String? = null
)

class RotatoViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ThemeMode.SYSTEM
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    private val hasRealFirebase: Boolean = runCatching {
        val projectId = FirebaseApp.getInstance().options.projectId
        !projectId.isNullOrBlank() && projectId != "rotato-demo-placeholder"
    }.getOrDefault(false)

    private var repository: RotatoRepository =
        if (hasRealFirebase) FirebaseRotatoRepository() else LocalDemoRotatoRepository()

    private val _uiState = MutableStateFlow(
        RotatoUiState(
            isDemoMode = repository.isDemoMode,
            hasRealFirebaseConfig = hasRealFirebase
        )
    )
    val uiState: StateFlow<RotatoUiState> = _uiState.asStateFlow()

    private var authJob: Job? = null
    private var groupsJob: Job? = null
    private var groupDetailJobs: MutableList<Job> = mutableListOf()

    init {
        attachRepository(repository)
    }

    private fun attachRepository(repo: RotatoRepository) {
        authJob?.cancel()
        groupsJob?.cancel()
        cancelGroupDetailJobs()
        repository = repo
        _uiState.update {
            it.copy(
                isDemoMode = repo.isDemoMode,
                user = null,
                groups = emptyList(),
                selectedGroup = null,
                members = emptyList(),
                tasks = emptyList(),
                punishments = emptyList(),
                punishmentPool = emptyList(),
                activity = emptyList()
            )
        }
        authJob = viewModelScope.launch {
            repo.observeCurrentUser().collectLatest { user ->
                _uiState.update { it.copy(user = user) }
                if (user != null) {
                    observeGroups(user.uid)
                } else {
                    groupsJob?.cancel()
                    cancelGroupDetailJobs()
                    _uiState.update { it.copy(groups = emptyList(), selectedGroup = null) }
                }
            }
        }
    }

    private fun observeGroups(uid: String) {
        groupsJob?.cancel()
        groupsJob = viewModelScope.launch {
            repository.observeUserGroups(uid).collectLatest { groups ->
                val currentSelected = _uiState.value.selectedGroup
                val updatedSelected = currentSelected?.let { sel ->
                    groups.firstOrNull { it.id == sel.id }
                }
                _uiState.update { it.copy(groups = groups, selectedGroup = updatedSelected) }
            }
        }
    }

    private fun cancelGroupDetailJobs() {
        groupDetailJobs.forEach { it.cancel() }
        groupDetailJobs.clear()
    }

    fun selectGroup(group: RotatoGroup) {
        _uiState.update { it.copy(selectedGroup = group) }
        cancelGroupDetailJobs()
        groupDetailJobs += viewModelScope.launch {
            repository.observeMembers(group.id).collectLatest { list ->
                _uiState.update { it.copy(members = list) }
            }
        }
        groupDetailJobs += viewModelScope.launch {
            repository.observeTasks(group.id).collectLatest { list ->
                _uiState.update { it.copy(tasks = list) }
            }
        }
        groupDetailJobs += viewModelScope.launch {
            repository.observePunishments(group.id).collectLatest { list ->
                _uiState.update { it.copy(punishments = list) }
            }
        }
        groupDetailJobs += viewModelScope.launch {
            repository.observePunishmentPool(group.id).collectLatest { list ->
                _uiState.update { it.copy(punishmentPool = list) }
            }
        }
        groupDetailJobs += viewModelScope.launch {
            repository.observeActivity(group.id).collectLatest { list ->
                _uiState.update { it.copy(activity = list) }
            }
        }
    }

    fun clearSelectedGroup() {
        cancelGroupDetailJobs()
        _uiState.update { it.copy(selectedGroup = null) }
    }

    fun launchDemoMode(displayName: String = "Alex Rivera") {
        if (!repository.isDemoMode) {
            attachRepository(LocalDemoRotatoRepository())
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            repository.signInAnonymously(displayName)
                .onSuccess {
                    // Auto-select the seeded demo group for instant gratification
                    val firstGroup = _uiState.value.groups.firstOrNull()
                    if (firstGroup != null) selectGroup(firstGroup)
                }
                .onFailure { showMessage(it.message ?: "Demo sign-in failed") }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        if (repository.isDemoMode && hasRealFirebase) {
            attachRepository(FirebaseRotatoRepository())
        }
        runAction {
            repository.signInWithEmail(email, password).getOrThrow()
            "Welcome back!"
        }
    }

    fun signUpWithEmail(displayName: String, email: String, password: String) {
        if (repository.isDemoMode && hasRealFirebase) {
            attachRepository(FirebaseRotatoRepository())
        }
        runAction {
            repository.signUpWithEmail(displayName, email, password).getOrThrow()
            "Account created!"
        }
    }

    fun signInAsGuest(displayName: String) {
        runAction {
            repository.signInAnonymously(displayName).getOrThrow()
            "Signed in as guest"
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            clearSelectedGroup()
        }
    }

    fun createGroup(name: String, description: String) {
        if (name.isBlank()) {
            showMessage("Group name is required")
            return
        }
        runAction {
            val group = repository.createGroup(name, description).getOrThrow()
            selectGroup(group)
            "Created '${group.name}' (Invite: ${group.inviteCode})"
        }
    }

    fun joinGroupByInviteCode(code: String) {
        if (code.isBlank()) {
            showMessage("Enter an invite code")
            return
        }
        runAction {
            val group = repository.joinGroupByInviteCode(code).getOrThrow()
            selectGroup(group)
            "Joined '${group.name}'!"
        }
    }

    fun regenerateInviteCode() {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        runAction {
            val newCode = repository.regenerateInviteCode(groupId).getOrThrow()
            "New invite code: $newCode"
        }
    }

    fun createTask(
        title: String,
        description: String,
        weight: Int,
        recurrence: RecurrenceRule,
        customIntervalDays: Int,
        dueInDays: Int,
        punishmentTitle: String
    ) {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        if (title.isBlank()) {
            showMessage("Task title is required")
            return
        }
        val dueAt = System.currentTimeMillis() + (dueInDays.coerceAtLeast(1) * 86_400_000L)
        runAction {
            repository.createTask(
                groupId = groupId,
                title = title,
                description = description,
                weight = weight,
                recurrence = recurrence,
                customIntervalDays = customIntervalDays,
                dueAt = dueAt,
                punishmentTitle = punishmentTitle
            ).getOrThrow()
            "Task added and fairly assigned!"
        }
    }

    fun deleteTask(taskId: String) {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        runAction {
            repository.deleteTask(groupId, taskId).getOrThrow()
            "Task deleted"
        }
    }

    fun completeTask(taskId: String) {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        runAction {
            repository.completeTask(groupId, taskId).getOrThrow()
        }
    }

    fun markTaskMissed(taskId: String) {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        runAction {
            repository.markTaskMissed(groupId, taskId).getOrThrow()
        }
    }

    fun shuffleTasks() {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        val beforeTasks = _uiState.value.tasks
        val members = _uiState.value.members
        runAction {
            val resultMessage = repository.shuffleTasks(groupId).getOrThrow()
            val afterTasks = _uiState.value.tasks
            val reveal = computeShuffleReveal(beforeTasks, afterTasks, members)
            _uiState.update { it.copy(lastShuffleReveal = reveal) }
            resultMessage
        }
    }

    fun openRevealForPendingTasks() {
        val state = _uiState.value
        if (state.members.isEmpty()) return
        val reveal = computeShuffleReveal(state.tasks, state.tasks, state.members)
        _uiState.update { it.copy(lastShuffleReveal = reveal) }
    }

    fun clearShuffleReveal() {
        _uiState.update { it.copy(lastShuffleReveal = emptyList()) }
    }

    private fun computeShuffleReveal(
        beforeTasks: List<RotatoTask>,
        afterTasks: List<RotatoTask>,
        members: List<GroupMember>
    ): List<ShuffleRevealItem> {
        if (members.isEmpty()) return emptyList()
        val orderedMembers = members.sortedBy { it.joinedAt }
        val indexByUid = orderedMembers.withIndex().associate { (i, m) -> m.uid to i }
        val beforeById = beforeTasks.associateBy { it.id }

        val pendingAfter = afterTasks
            .filter { it.status == TaskStatus.PENDING }
            .sortedByDescending { it.weight }

        val runningPending = mutableMapOf<String, Int>()
        return pendingAfter.mapNotNull { task ->
            val picked = orderedMembers.firstOrNull { it.uid == task.assigneeId } ?: return@mapNotNull null
            val previousId = beforeById[task.id]?.assigneeId?.ifBlank { task.previousAssigneeId }
                ?: task.previousAssigneeId.ifBlank { null }

            val minWorkload = orderedMembers.minOf { it.totalPoints + (runningPending[it.uid] ?: 0) }
            val rawWeights = orderedMembers.map { m ->
                FairnessEngine.computeSelectionWeight(
                    member = m,
                    pendingPoints = runningPending[m.uid] ?: 0,
                    minWorkload = minWorkload,
                    previousAssigneeId = previousId,
                    memberCount = orderedMembers.size
                )
            }
            val totalWeight = rawWeights.sum().coerceAtLeast(0.0001)
            val odds = orderedMembers.mapIndexed { idx, m ->
                val pct = ((rawWeights[idx] / totalWeight) * 100.0).toInt().coerceIn(1, 99)
                val workload = m.totalPoints + (runningPending[m.uid] ?: 0)
                val reason = buildMemberReason(
                    member = m,
                    workload = workload,
                    minWorkload = minWorkload,
                    isPrevious = orderedMembers.size > 1 && m.uid == previousId
                )
                MemberOdds(
                    member = m,
                    memberIndex = indexByUid[m.uid] ?: idx,
                    probabilityPercent = pct,
                    totalWorkload = workload,
                    reason = reason
                )
            }.sortedByDescending { it.probabilityPercent }

            val pickedOdds = odds.firstOrNull { it.member.uid == picked.uid }
            val reasons = buildList {
                val pickedWorkload = picked.totalPoints + (runningPending[picked.uid] ?: 0)
                if (pickedWorkload == minWorkload) {
                    add("Lowest current workload ($pickedWorkload pts) gave ${picked.displayName} the highest draw weight.")
                } else {
                    val delta = pickedWorkload - minWorkload
                    add("Workload was $pickedWorkload pts (+$delta above lightest member), yielding ${pickedOdds?.probabilityPercent ?: 0}% odds.")
                }
                if (!previousId.isNullOrBlank() && previousId != picked.uid) {
                    val prevName = orderedMembers.firstOrNull { it.uid == previousId }?.displayName ?: "previous assignee"
                    add("Repeat-assignee penalty lowered $prevName's chance so chores rotate cleanly.")
                }
                if (picked.missedCount > 0) {
                    add("Accountability boost (+${picked.missedCount * 15}%) applied from ${picked.missedCount} missed chore(s).")
                }
            }

            runningPending[picked.uid] = (runningPending[picked.uid] ?: 0) + task.weight
            ShuffleRevealItem(
                task = task,
                pickedMember = picked,
                pickedMemberIndex = indexByUid[picked.uid] ?: 0,
                odds = odds,
                reasons = reasons
            )
        }
    }

    private fun buildMemberReason(
        member: GroupMember,
        workload: Int,
        minWorkload: Int,
        isPrevious: Boolean
    ): String {
        val parts = mutableListOf<String>()
        if (workload == minWorkload) {
            parts += "Lightest load ($workload pts)"
        } else {
            parts += "$workload pts (+${workload - minWorkload})"
        }
        if (isPrevious) parts += "had it last"
        if (member.missedCount > 0) parts += "+${member.missedCount * 15}% nudge"
        return parts.joinToString(" • ")
    }

    fun addPunishmentTemplate(title: String, description: String, severity: Int) {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        if (title.isBlank()) {
            showMessage("Punishment title is required")
            return
        }
        runAction {
            repository.addPunishmentTemplate(groupId, title, description, severity).getOrThrow()
            "Added to punishment pool"
        }
    }

    fun removePunishmentTemplate(templateId: String) {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        runAction {
            repository.removePunishmentTemplate(groupId, templateId).getOrThrow()
            "Removed from pool"
        }
    }

    fun assignPunishment(memberId: String, title: String, description: String) {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        runAction {
            repository.assignPunishment(groupId, memberId, title, description).getOrThrow()
            "Punishment assigned!"
        }
    }

    fun servePunishment(punishmentId: String) {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        runAction {
            repository.servePunishment(groupId, punishmentId).getOrThrow()
            "Punishment marked as served!"
        }
    }

    fun simulateMemberJoin(name: String) {
        val groupId = _uiState.value.selectedGroup?.id ?: return
        runAction {
            repository.simulateMemberJoin(groupId, name).getOrThrow()
            "$name joined the group!"
        }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private fun showMessage(msg: String) {
        _uiState.update { it.copy(message = msg) }
    }

    private fun runAction(block: suspend () -> String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            runCatching { block() }
                .onSuccess { msg -> showMessage(msg) }
                .onFailure { err -> showMessage(err.message ?: "Action failed") }
            _uiState.update { it.copy(isBusy = false) }
        }
    }
}
