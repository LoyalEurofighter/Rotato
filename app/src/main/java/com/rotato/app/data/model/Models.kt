package com.rotato.app.data.model

data class RotatoUser(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val isAnonymous: Boolean = false
)

data class RotatoGroup(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val inviteCode: String = "",
    val createdBy: String = "",
    val memberCount: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)

data class GroupMember(
    val uid: String = "",
    val displayName: String = "",
    val role: String = "member", // "admin" or "member"
    val completedCount: Int = 0,
    val missedCount: Int = 0,
    val totalPoints: Int = 0,
    val activePunishments: Int = 0,
    val joinedAt: Long = System.currentTimeMillis(),
    val lastAssignedAt: Long = 0L
)

enum class RecurrenceRule(val label: String, val defaultDays: Int) {
    ONCE("One-time", 0),
    DAILY("Daily", 1),
    WEEKLY("Weekly", 7),
    BIWEEKLY("Every 2 weeks", 14),
    MONTHLY("Monthly", 30),
    CUSTOM_DAYS("Custom", 3);

    companion object {
        fun fromString(value: String?): RecurrenceRule =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: ONCE
    }
}

enum class TaskStatus {
    PENDING,
    COMPLETED,
    MISSED;

    companion object {
        fun fromString(value: String?): TaskStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PENDING
    }
}

data class RotatoTask(
    val id: String = "",
    val groupId: String = "",
    val title: String = "",
    val description: String = "",
    val weight: Int = 1, // 1..5 difficulty / fairness weight
    val recurrence: RecurrenceRule = RecurrenceRule.WEEKLY,
    val customIntervalDays: Int = 3,
    val assigneeId: String = "",
    val assigneeName: String = "Unassigned",
    val previousAssigneeId: String = "",
    val status: TaskStatus = TaskStatus.PENDING,
    val dueAt: Long = System.currentTimeMillis() + 86_400_000L,
    val punishmentTitle: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

enum class PunishmentStatus {
    ACTIVE,
    SERVED;

    companion object {
        fun fromString(value: String?): PunishmentStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: ACTIVE
    }
}

data class Punishment(
    val id: String = "",
    val groupId: String = "",
    val memberId: String = "",
    val memberName: String = "",
    val taskId: String = "",
    val taskTitle: String = "",
    val title: String = "",
    val description: String = "",
    val status: PunishmentStatus = PunishmentStatus.ACTIVE,
    val createdAt: Long = System.currentTimeMillis(),
    val servedAt: Long? = null
)

data class PunishmentTemplate(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val severity: Int = 1 // 1 = mild, 2 = medium, 3 = spicy
)

data class ActivityItem(
    val id: String = "",
    val type: String = "INFO", // TASK_COMPLETED, SHUFFLE, PUNISHMENT, MEMBER_JOINED, TASK_CREATED
    val message: String = "",
    val actorName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
