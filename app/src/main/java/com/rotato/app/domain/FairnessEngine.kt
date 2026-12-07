package com.rotato.app.domain

import com.rotato.app.data.model.GroupMember
import com.rotato.app.data.model.RecurrenceRule
import com.rotato.app.data.model.RotatoTask
import com.rotato.app.data.model.TaskStatus
import java.util.Calendar
import kotlin.math.max
import kotlin.random.Random

/**
 * Pure Kotlin fair weighted shuffling & recurrence engine.
 * Mirrors the exact fairness algorithm implemented in Firebase Cloud Functions
 * (`firebase/functions/src/fairness.ts` and `recurrence.ts`).
 */
object FairnessEngine {

    /**
     * Computes a member's selection weight for the next task assignment.
     *
     * Members with lower cumulative workload (completed points + currently assigned pending points)
     * receive exponentially higher selection probability. A recency penalty is applied if the
     * member was the immediate previous assignee of the same task (when other members exist).
     */
    fun computeSelectionWeight(
        member: GroupMember,
        pendingPoints: Int,
        minWorkload: Int,
        previousAssigneeId: String?,
        memberCount: Int
    ): Double {
        val workload = member.totalPoints + pendingPoints
        val delta = max(0, workload - minWorkload)
        // Base inverse-workload weight: 1 / (1 + delta)^1.5
        val baseWeight = 1.0 / Math.pow(1.0 + delta.toDouble(), 1.5)
        // Small fairness nudge for members who have missed tasks previously
        val accountabilityBoost = 1.0 + (member.missedCount * 0.15)
        // Penalize assigning the exact same task back-to-back to the same person
        val repeatPenalty = if (memberCount > 1 && member.uid == previousAssigneeId) 0.2 else 1.0
        return max(0.01, baseWeight * accountabilityBoost * repeatPenalty)
    }

    /**
     * Selects a single fair assignee from an arbitrarily large list of members using
     * weighted random sampling.
     */
    fun selectFairAssignee(
        members: List<GroupMember>,
        pendingPointsByMember: Map<String, Int>,
        previousAssigneeId: String? = null,
        random: Random = Random.Default
    ): GroupMember? {
        if (members.isEmpty()) return null
        if (members.size == 1) return members.first()

        val minWorkload = members.minOf { it.totalPoints + (pendingPointsByMember[it.uid] ?: 0) }
        val weights = members.map { member ->
            computeSelectionWeight(
                member = member,
                pendingPoints = pendingPointsByMember[member.uid] ?: 0,
                minWorkload = minWorkload,
                previousAssigneeId = previousAssigneeId,
                memberCount = members.size
            )
        }

        val totalWeight = weights.sum()
        var target = random.nextDouble() * totalWeight
        for (i in members.indices) {
            target -= weights[i]
            if (target <= 0.0) {
                return members[i]
            }
        }
        return members.last()
    }

    /**
     * Fairly redistributes all pending tasks across all group members.
     * Heavier tasks are assigned first so point totals balance cleanly.
     */
    fun shufflePendingTasks(
        tasks: List<RotatoTask>,
        members: List<GroupMember>,
        random: Random = Random.Default
    ): List<RotatoTask> {
        if (members.isEmpty()) return tasks

        val pendingPoints = mutableMapOf<String, Int>()
        val pendingTasks = tasks
            .filter { it.status == TaskStatus.PENDING }
            .sortedByDescending { it.weight }

        val updatedById = mutableMapOf<String, RotatoTask>()

        for (task in pendingTasks) {
            val previousId = task.assigneeId.ifBlank { task.previousAssigneeId }
            val chosen = selectFairAssignee(
                members = members,
                pendingPointsByMember = pendingPoints,
                previousAssigneeId = previousId,
                random = random
            ) ?: continue

            pendingPoints[chosen.uid] = (pendingPoints[chosen.uid] ?: 0) + task.weight
            updatedById[task.id] = task.copy(
                previousAssigneeId = previousId,
                assigneeId = chosen.uid,
                assigneeName = chosen.displayName
            )
        }

        return tasks.map { updatedById[it.id] ?: it }
    }

    /**
     * Computes the next due timestamp for a recurring task.
     */
    fun nextDueTimestamp(
        fromMillis: Long,
        recurrence: RecurrenceRule,
        customIntervalDays: Int = 3
    ): Long? {
        if (recurrence == RecurrenceRule.ONCE) return null
        val cal = Calendar.getInstance().apply { timeInMillis = fromMillis }
        when (recurrence) {
            RecurrenceRule.DAILY -> cal.add(Calendar.DAY_OF_YEAR, 1)
            RecurrenceRule.WEEKLY -> cal.add(Calendar.DAY_OF_YEAR, 7)
            RecurrenceRule.BIWEEKLY -> cal.add(Calendar.DAY_OF_YEAR, 14)
            RecurrenceRule.MONTHLY -> cal.add(Calendar.MONTH, 1)
            RecurrenceRule.CUSTOM_DAYS -> cal.add(Calendar.DAY_OF_YEAR, max(1, customIntervalDays))
            RecurrenceRule.ONCE -> return null
        }
        return cal.timeInMillis
    }
}
