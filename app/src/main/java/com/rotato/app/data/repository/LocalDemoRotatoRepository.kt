package com.rotato.app.data.repository

import com.rotato.app.data.model.ActivityItem
import com.rotato.app.data.model.GroupMember
import com.rotato.app.data.model.Punishment
import com.rotato.app.data.model.PunishmentStatus
import com.rotato.app.data.model.PunishmentTemplate
import com.rotato.app.data.model.RecurrenceRule
import com.rotato.app.data.model.RotatoGroup
import com.rotato.app.data.model.RotatoTask
import com.rotato.app.data.model.RotatoUser
import com.rotato.app.data.model.TaskStatus
import com.rotato.app.domain.FairnessEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * Interactive local demo repository powered by [FairnessEngine].
 * Allows users who install the prebuilt debug APK to explore fair weighted shuffling,
 * recurrence, unlimited members via invite codes, and punishments immediately without
 * needing a configured Firebase project first.
 */
class LocalDemoRotatoRepository : RotatoRepository {

    override val isDemoMode: Boolean = true

    private val currentUser = MutableStateFlow<RotatoUser?>(null)
    private val groups = MutableStateFlow<List<RotatoGroup>>(emptyList())
    private val membersByGroup = MutableStateFlow<Map<String, List<GroupMember>>>(emptyMap())
    private val tasksByGroup = MutableStateFlow<Map<String, List<RotatoTask>>>(emptyMap())
    private val punishmentsByGroup = MutableStateFlow<Map<String, List<Punishment>>>(emptyMap())
    private val poolByGroup = MutableStateFlow<Map<String, List<PunishmentTemplate>>>(emptyMap())
    private val activityByGroup = MutableStateFlow<Map<String, List<ActivityItem>>>(emptyMap())

    private fun seedDemoData(user: RotatoUser) {
        if (groups.value.isNotEmpty()) return
        val groupId = "demo-house-1"
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L

        val demoGroup = RotatoGroup(
            id = groupId,
            name = "Maple St. House",
            description = "Shared chores, fair weighted rotation, zero drama.",
            inviteCode = "ROT-42FAIR",
            createdBy = user.uid,
            memberCount = 4,
            createdAt = now - 7 * dayMs
        )

        val demoMembers = listOf(
            GroupMember(
                uid = user.uid,
                displayName = user.displayName,
                role = "admin",
                completedCount = 5,
                missedCount = 0,
                totalPoints = 12,
                activePunishments = 0,
                joinedAt = now - 7 * dayMs
            ),
            GroupMember(
                uid = "member-maya",
                displayName = "Maya Chen",
                role = "member",
                completedCount = 4,
                missedCount = 1,
                totalPoints = 9,
                activePunishments = 1,
                joinedAt = now - 6 * dayMs
            ),
            GroupMember(
                uid = "member-liam",
                displayName = "Liam Patel",
                role = "member",
                completedCount = 3,
                missedCount = 0,
                totalPoints = 7,
                activePunishments = 0,
                joinedAt = now - 5 * dayMs
            ),
            GroupMember(
                uid = "member-zoe",
                displayName = "Zoe Brooks",
                role = "member",
                completedCount = 2,
                missedCount = 0,
                totalPoints = 5,
                activePunishments = 0,
                joinedAt = now - 3 * dayMs
            )
        )

        val demoTasks = listOf(
            RotatoTask(
                id = "task-1",
                groupId = groupId,
                title = "Empty dishwasher & wipe counters",
                description = "Run dishwasher if full and sanitize kitchen island.",
                weight = 2,
                recurrence = RecurrenceRule.DAILY,
                assigneeId = "member-zoe",
                assigneeName = "Zoe Brooks",
                previousAssigneeId = user.uid,
                status = TaskStatus.PENDING,
                dueAt = now + 2 * 3_600_000L,
                punishmentTitle = "Buy coffee for the group"
            ),
            RotatoTask(
                id = "task-2",
                groupId = groupId,
                title = "Take out trash & recycling",
                description = "Roll bins to the curb before 7 AM collection.",
                weight = 3,
                recurrence = RecurrenceRule.WEEKLY,
                assigneeId = user.uid,
                assigneeName = user.displayName,
                previousAssigneeId = "member-maya",
                status = TaskStatus.PENDING,
                dueAt = now + dayMs,
                punishmentTitle = "Cover next trash + recycling double shift"
            ),
            RotatoTask(
                id = "task-3",
                groupId = groupId,
                title = "Deep-clean living room & vacuum",
                description = "Vacuum rug, dust shelves, tidy throw blankets.",
                weight = 4,
                recurrence = RecurrenceRule.BIWEEKLY,
                assigneeId = "member-liam",
                assigneeName = "Liam Patel",
                previousAssigneeId = "member-zoe",
                status = TaskStatus.PENDING,
                dueAt = now + 3 * dayMs,
                punishmentTitle = "Bring snacks to movie night"
            ),
            RotatoTask(
                id = "task-4",
                groupId = groupId,
                title = "Restock shared household supplies",
                description = "Check paper towels, dish soap, and trash bags.",
                weight = 2,
                recurrence = RecurrenceRule.MONTHLY,
                assigneeId = "member-maya",
                assigneeName = "Maya Chen",
                previousAssigneeId = "member-liam",
                status = TaskStatus.PENDING,
                dueAt = now + 5 * dayMs,
                punishmentTitle = "Buy coffee for the group"
            ),
            RotatoTask(
                id = "task-5",
                groupId = groupId,
                title = "Wipe stove & microwave",
                description = "Quick kitchen refresh after Sunday dinner.",
                weight = 2,
                recurrence = RecurrenceRule.ONCE,
                assigneeId = user.uid,
                assigneeName = user.displayName,
                status = TaskStatus.COMPLETED,
                dueAt = now - dayMs,
                completedAt = now - 12 * 3_600_000L
            )
        )

        val demoPool = listOf(
            PunishmentTemplate("pool-1", "Buy coffee for the group", "Treat everyone on the next coffee run.", 1),
            PunishmentTemplate("pool-2", "Bring snacks to movie night", "Supply popcorn + drinks for the house.", 2),
            PunishmentTemplate("pool-3", "Do the next extra chore", "Pick up an extra task on the next shuffle.", 2),
            PunishmentTemplate("pool-4", "Cook group dinner", "Chef duty for the whole crew this weekend.", 3)
        )

        val demoPunishments = listOf(
            Punishment(
                id = "pun-1",
                groupId = groupId,
                memberId = "member-maya",
                memberName = "Maya Chen",
                taskId = "task-old-1",
                taskTitle = "Water patio plants",
                title = "Buy coffee for the group",
                description = "Auto-assigned for missing 'Water patio plants'.",
                status = PunishmentStatus.ACTIVE,
                createdAt = now - dayMs
            )
        )

        val demoActivity = listOf(
            ActivityItem("act-1", "PUNISHMENT", "Maya Chen received 'Buy coffee for the group' for missing Water patio plants.", "Rotato Bot", now - dayMs),
            ActivityItem("act-2", "SHUFFLE", "Fair weighted shuffle redistributed 4 pending tasks.", user.displayName, now - 2 * dayMs),
            ActivityItem("act-3", "MEMBER_JOINED", "Zoe Brooks joined Maple St. House via invite code ROT-42FAIR.", "Zoe Brooks", now - 3 * dayMs)
        )

        groups.value = listOf(demoGroup)
        membersByGroup.value = mapOf(groupId to demoMembers)
        tasksByGroup.value = mapOf(groupId to demoTasks)
        punishmentsByGroup.value = mapOf(groupId to demoPunishments)
        poolByGroup.value = mapOf(groupId to demoPool)
        activityByGroup.value = mapOf(groupId to demoActivity)
    }

    override fun observeCurrentUser(): Flow<RotatoUser?> = currentUser

    override suspend fun signInWithEmail(email: String, password: String): Result<RotatoUser> =
        signInAnonymously(email.substringBefore("@").ifBlank { "Alex Rivera" })

    override suspend fun signUpWithEmail(
        displayName: String,
        email: String,
        password: String
    ): Result<RotatoUser> = signInAnonymously(displayName.ifBlank { "Alex Rivera" })

    override suspend fun signInAnonymously(displayName: String): Result<RotatoUser> {
        val user = RotatoUser(
            uid = "demo-user-1",
            displayName = displayName.trim().ifBlank { "Alex Rivera" },
            email = "demo@rotato.app",
            isAnonymous = true
        )
        currentUser.value = user
        seedDemoData(user)
        return Result.success(user)
    }

    override suspend fun signOut() {
        currentUser.value = null
    }

    override fun observeUserGroups(uid: String): Flow<List<RotatoGroup>> = groups

    override suspend fun createGroup(name: String, description: String): Result<RotatoGroup> {
        val user = currentUser.value ?: return Result.failure(IllegalStateException("Not signed in"))
        val groupId = "group-${UUID.randomUUID().toString().take(8)}"
        val code = generateInviteCode()
        val group = RotatoGroup(
            id = groupId,
            name = name.trim(),
            description = description.trim(),
            inviteCode = code,
            createdBy = user.uid,
            memberCount = 1
        )
        groups.update { listOf(group) + it }
        membersByGroup.update {
            it + (groupId to listOf(
                GroupMember(uid = user.uid, displayName = user.displayName, role = "admin")
            ))
        }
        poolByGroup.update {
            it + (groupId to listOf(
                PunishmentTemplate("pool-${UUID.randomUUID().toString().take(6)}", "Buy coffee for the group", "Treat everyone on the next coffee run.", 1),
                PunishmentTemplate("pool-${UUID.randomUUID().toString().take(6)}", "Take an extra chore", "Handle a bonus task next rotation.", 2)
            ))
        }
        tasksByGroup.update { it + (groupId to emptyList()) }
        punishmentsByGroup.update { it + (groupId to emptyList()) }
        logActivity(groupId, "INFO", "${user.displayName} created '${group.name}' (Invite: $code).", user.displayName)
        return Result.success(group)
    }

    override suspend fun joinGroupByInviteCode(inviteCode: String): Result<RotatoGroup> {
        val normalized = inviteCode.trim().uppercase()
        val existing = groups.value.firstOrNull { it.inviteCode.equals(normalized, ignoreCase = true) }
        if (existing != null) return Result.success(existing)
        // In demo mode, allow joining any non-blank code by creating a simulated remote group
        if (normalized.length < 4) return Result.failure(IllegalArgumentException("Enter a valid invite code"))
        val user = currentUser.value ?: return Result.failure(IllegalStateException("Not signed in"))
        val groupId = "joined-${UUID.randomUUID().toString().take(8)}"
        val joined = RotatoGroup(
            id = groupId,
            name = "Crew $normalized",
            description = "Joined via invite code $normalized",
            inviteCode = normalized,
            createdBy = "host-1",
            memberCount = 2
        )
        groups.update { listOf(joined) + it }
        membersByGroup.update {
            it + (groupId to listOf(
                GroupMember(uid = "host-1", displayName = "Samira (Host)", role = "admin", completedCount = 3, totalPoints = 6),
                GroupMember(uid = user.uid, displayName = user.displayName, role = "member")
            ))
        }
        tasksByGroup.update { it + (groupId to emptyList()) }
        punishmentsByGroup.update { it + (groupId to emptyList()) }
        poolByGroup.update {
            it + (groupId to listOf(
                PunishmentTemplate("pool-j1", "Buy coffee for the group", "Next round is on you.", 1)
            ))
        }
        logActivity(groupId, "MEMBER_JOINED", "${user.displayName} joined via invite code $normalized.", user.displayName)
        return Result.success(joined)
    }

    override suspend fun regenerateInviteCode(groupId: String): Result<String> {
        val newCode = generateInviteCode()
        groups.update { list ->
            list.map { if (it.id == groupId) it.copy(inviteCode = newCode) else it }
        }
        logActivity(groupId, "INFO", "Invite code rotated to $newCode.", currentUser.value?.displayName ?: "Admin")
        return Result.success(newCode)
    }

    override fun observeMembers(groupId: String): Flow<List<GroupMember>> =
        membersByGroup.map { it[groupId].orEmpty() }

    override fun observeTasks(groupId: String): Flow<List<RotatoTask>> =
        tasksByGroup.map { it[groupId].orEmpty() }

    override fun observePunishments(groupId: String): Flow<List<Punishment>> =
        punishmentsByGroup.map { it[groupId].orEmpty() }

    override fun observePunishmentPool(groupId: String): Flow<List<PunishmentTemplate>> =
        poolByGroup.map { it[groupId].orEmpty() }

    override fun observeActivity(groupId: String): Flow<List<ActivityItem>> =
        activityByGroup.map { it[groupId].orEmpty() }

    override suspend fun createTask(
        groupId: String,
        title: String,
        description: String,
        weight: Int,
        recurrence: RecurrenceRule,
        customIntervalDays: Int,
        dueAt: Long,
        punishmentTitle: String
    ): Result<Unit> {
        val members = membersByGroup.value[groupId].orEmpty()
        val existingPending = tasksByGroup.value[groupId].orEmpty()
            .filter { it.status == TaskStatus.PENDING }
        val pendingPoints = existingPending.groupingBy { it.assigneeId }
            .fold(0) { acc, task -> acc + task.weight }
        val assignee = FairnessEngine.selectFairAssignee(members, pendingPoints)

        val task = RotatoTask(
            id = "task-${UUID.randomUUID().toString().take(8)}",
            groupId = groupId,
            title = title.trim(),
            description = description.trim(),
            weight = weight.coerceIn(1, 5),
            recurrence = recurrence,
            customIntervalDays = customIntervalDays.coerceAtLeast(1),
            assigneeId = assignee?.uid.orEmpty(),
            assigneeName = assignee?.displayName ?: "Unassigned",
            status = TaskStatus.PENDING,
            dueAt = dueAt,
            punishmentTitle = punishmentTitle.trim()
        )
        tasksByGroup.update { map ->
            map + (groupId to (map[groupId].orEmpty() + task))
        }
        logActivity(
            groupId,
            "TASK_CREATED",
            "Created '${task.title}' (${task.recurrence.label}) -> assigned fairly to ${task.assigneeName}.",
            currentUser.value?.displayName ?: "Member"
        )
        return Result.success(Unit)
    }

    override suspend fun deleteTask(groupId: String, taskId: String): Result<Unit> {
        tasksByGroup.update { map ->
            map + (groupId to map[groupId].orEmpty().filterNot { it.id == taskId })
        }
        return Result.success(Unit)
    }

    override suspend fun completeTask(groupId: String, taskId: String): Result<String> {
        val currentTasks = tasksByGroup.value[groupId].orEmpty()
        val task = currentTasks.firstOrNull { it.id == taskId }
            ?: return Result.failure(IllegalArgumentException("Task not found"))
        val now = System.currentTimeMillis()

        // Award points to assignee
        membersByGroup.update { map ->
            val updated = map[groupId].orEmpty().map { m ->
                if (m.uid == task.assigneeId) {
                    m.copy(
                        completedCount = m.completedCount + 1,
                        totalPoints = m.totalPoints + task.weight,
                        lastAssignedAt = now
                    )
                } else m
            }
            map + (groupId to updated)
        }

        val updatedMembers = membersByGroup.value[groupId].orEmpty()
        val nextDue = FairnessEngine.nextDueTimestamp(task.dueAt, task.recurrence, task.customIntervalDays)

        val message: String
        if (nextDue != null) {
            val pendingPoints = currentTasks
                .filter { it.status == TaskStatus.PENDING && it.id != taskId }
                .groupingBy { it.assigneeId }
                .fold(0) { acc, t -> acc + t.weight }
            val nextAssignee = FairnessEngine.selectFairAssignee(
                members = updatedMembers,
                pendingPointsByMember = pendingPoints,
                previousAssigneeId = task.assigneeId
            )
            val rotatedTask = task.copy(
                previousAssigneeId = task.assigneeId,
                assigneeId = nextAssignee?.uid.orEmpty(),
                assigneeName = nextAssignee?.displayName ?: "Unassigned",
                dueAt = nextDue,
                status = TaskStatus.PENDING,
                completedAt = now
            )
            tasksByGroup.update { map ->
                map + (groupId to currentTasks.map { if (it.id == taskId) rotatedTask else it })
            }
            message = "Completed! Next (${task.recurrence.label}) rotated to ${rotatedTask.assigneeName}."
        } else {
            tasksByGroup.update { map ->
                map + (groupId to currentTasks.map {
                    if (it.id == taskId) it.copy(status = TaskStatus.COMPLETED, completedAt = now) else it
                })
            }
            message = "Completed '${task.title}' (+${task.weight} pts)!"
        }

        logActivity(groupId, "TASK_COMPLETED", "${task.assigneeName} completed '${task.title}' (+${task.weight} pts).", task.assigneeName)
        return Result.success(message)
    }

    override suspend fun markTaskMissed(groupId: String, taskId: String): Result<String> {
        val currentTasks = tasksByGroup.value[groupId].orEmpty()
        val task = currentTasks.firstOrNull { it.id == taskId }
            ?: return Result.failure(IllegalArgumentException("Task not found"))
        val pool = poolByGroup.value[groupId].orEmpty()
        val chosenTemplate = pool.randomOrNull()
        val punishmentTitle = task.punishmentTitle.ifBlank {
            chosenTemplate?.title ?: "Buy coffee for the group"
        }
        val punishmentDesc = chosenTemplate?.description ?: "Assigned for missing '${task.title}'."

        val punishment = Punishment(
            id = "pun-${UUID.randomUUID().toString().take(8)}",
            groupId = groupId,
            memberId = task.assigneeId,
            memberName = task.assigneeName,
            taskId = task.id,
            taskTitle = task.title,
            title = punishmentTitle,
            description = punishmentDesc,
            status = PunishmentStatus.ACTIVE
        )
        punishmentsByGroup.update { map ->
            map + (groupId to (listOf(punishment) + map[groupId].orEmpty()))
        }
        membersByGroup.update { map ->
            map + (groupId to map[groupId].orEmpty().map { m ->
                if (m.uid == task.assigneeId) {
                    m.copy(
                        missedCount = m.missedCount + 1,
                        activePunishments = m.activePunishments + 1
                    )
                } else m
            })
        }

        // If recurring, rotate to next fair member; otherwise mark MISSED
        val nextDue = FairnessEngine.nextDueTimestamp(task.dueAt, task.recurrence, task.customIntervalDays)
        val members = membersByGroup.value[groupId].orEmpty()
        if (nextDue != null) {
            val nextAssignee = FairnessEngine.selectFairAssignee(
                members = members,
                pendingPointsByMember = emptyMap(),
                previousAssigneeId = task.assigneeId
            )
            tasksByGroup.update { map ->
                map + (groupId to currentTasks.map {
                    if (it.id == taskId) {
                        it.copy(
                            previousAssigneeId = task.assigneeId,
                            assigneeId = nextAssignee?.uid.orEmpty(),
                            assigneeName = nextAssignee?.displayName ?: "Unassigned",
                            dueAt = nextDue,
                            status = TaskStatus.PENDING
                        )
                    } else it
                })
            }
        } else {
            tasksByGroup.update { map ->
                map + (groupId to currentTasks.map {
                    if (it.id == taskId) it.copy(status = TaskStatus.MISSED) else it
                })
            }
        }

        val msg = "${task.assigneeName} missed '${task.title}' -> Punishment: $punishmentTitle"
        logActivity(groupId, "PUNISHMENT", msg, "Rotato Bot")
        return Result.success(msg)
    }

    override suspend fun shuffleTasks(groupId: String): Result<String> {
        val members = membersByGroup.value[groupId].orEmpty()
        val tasks = tasksByGroup.value[groupId].orEmpty()
        if (members.isEmpty()) return Result.failure(IllegalStateException("No members to shuffle"))
        val shuffled = FairnessEngine.shufflePendingTasks(tasks, members)
        tasksByGroup.update { it + (groupId to shuffled) }
        val pendingCount = shuffled.count { it.status == TaskStatus.PENDING }
        val msg = "Fair weighted shuffle reassigned $pendingCount pending tasks across ${members.size} members."
        logActivity(groupId, "SHUFFLE", msg, currentUser.value?.displayName ?: "Member")
        return Result.success(msg)
    }

    override suspend fun addPunishmentTemplate(
        groupId: String,
        title: String,
        description: String,
        severity: Int
    ): Result<Unit> {
        val template = PunishmentTemplate(
            id = "pool-${UUID.randomUUID().toString().take(8)}",
            title = title.trim(),
            description = description.trim(),
            severity = severity.coerceIn(1, 3)
        )
        poolByGroup.update { map ->
            map + (groupId to (map[groupId].orEmpty() + template))
        }
        return Result.success(Unit)
    }

    override suspend fun removePunishmentTemplate(groupId: String, templateId: String): Result<Unit> {
        poolByGroup.update { map ->
            map + (groupId to map[groupId].orEmpty().filterNot { it.id == templateId })
        }
        return Result.success(Unit)
    }

    override suspend fun assignPunishment(
        groupId: String,
        memberId: String,
        title: String,
        description: String,
        taskId: String,
        taskTitle: String
    ): Result<Unit> {
        val member = membersByGroup.value[groupId].orEmpty().firstOrNull { it.uid == memberId }
            ?: return Result.failure(IllegalArgumentException("Member not found"))
        val punishment = Punishment(
            id = "pun-${UUID.randomUUID().toString().take(8)}",
            groupId = groupId,
            memberId = member.uid,
            memberName = member.displayName,
            taskId = taskId,
            taskTitle = taskTitle,
            title = title.trim(),
            description = description.trim(),
            status = PunishmentStatus.ACTIVE
        )
        punishmentsByGroup.update { map ->
            map + (groupId to (listOf(punishment) + map[groupId].orEmpty()))
        }
        membersByGroup.update { map ->
            map + (groupId to map[groupId].orEmpty().map {
                if (it.uid == memberId) it.copy(activePunishments = it.activePunishments + 1) else it
            })
        }
        logActivity(groupId, "PUNISHMENT", "Assigned '${punishment.title}' to ${member.displayName}.", currentUser.value?.displayName ?: "Member")
        return Result.success(Unit)
    }

    override suspend fun servePunishment(groupId: String, punishmentId: String): Result<Unit> {
        val target = punishmentsByGroup.value[groupId].orEmpty().firstOrNull { it.id == punishmentId }
            ?: return Result.failure(IllegalArgumentException("Punishment not found"))
        punishmentsByGroup.update { map ->
            map + (groupId to map[groupId].orEmpty().map {
                if (it.id == punishmentId) it.copy(
                    status = PunishmentStatus.SERVED,
                    servedAt = System.currentTimeMillis()
                ) else it
            })
        }
        membersByGroup.update { map ->
            map + (groupId to map[groupId].orEmpty().map {
                if (it.uid == target.memberId) it.copy(activePunishments = (it.activePunishments - 1).coerceAtLeast(0)) else it
            })
        }
        logActivity(groupId, "INFO", "${target.memberName} served punishment '${target.title}'.", target.memberName)
        return Result.success(Unit)
    }

    override suspend fun simulateMemberJoin(groupId: String, displayName: String): Result<Unit> {
        val cleanName = displayName.trim().ifBlank { return Result.failure(IllegalArgumentException("Enter a name")) }
        val newMember = GroupMember(
            uid = "member-${UUID.randomUUID().toString().take(8)}",
            displayName = cleanName,
            role = "member"
        )
        membersByGroup.update { map ->
            map + (groupId to (map[groupId].orEmpty() + newMember))
        }
        groups.update { list ->
            list.map { if (it.id == groupId) it.copy(memberCount = it.memberCount + 1) else it }
        }
        val code = groups.value.firstOrNull { it.id == groupId }?.inviteCode.orEmpty()
        logActivity(groupId, "MEMBER_JOINED", "$cleanName joined via invite code $code.", cleanName)
        return Result.success(Unit)
    }

    private fun logActivity(groupId: String, type: String, message: String, actorName: String) {
        val item = ActivityItem(
            id = "act-${UUID.randomUUID().toString().take(8)}",
            type = type,
            message = message,
            actorName = actorName
        )
        activityByGroup.update { map ->
            map + (groupId to (listOf(item) + map[groupId].orEmpty()).take(50))
        }
    }

    private fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val suffix = (1..6).map { chars.random() }.joinToString("")
        return "ROT-$suffix"
    }
}
