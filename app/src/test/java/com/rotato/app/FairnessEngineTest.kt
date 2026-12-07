package com.rotato.app

import com.rotato.app.data.model.GroupMember
import com.rotato.app.data.model.RecurrenceRule
import com.rotato.app.data.model.RotatoTask
import com.rotato.app.data.model.TaskStatus
import com.rotato.app.domain.FairnessEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FairnessEngineTest {

    @Test
    fun lowerWorkloadMemberGetsHigherSelectionWeight() {
        val light = GroupMember(uid = "a", displayName = "Alice", totalPoints = 2)
        val heavy = GroupMember(uid = "b", displayName = "Bob", totalPoints = 10)

        val wLight = FairnessEngine.computeSelectionWeight(light, 0, minWorkload = 2, previousAssigneeId = null, memberCount = 2)
        val wHeavy = FairnessEngine.computeSelectionWeight(heavy, 0, minWorkload = 2, previousAssigneeId = null, memberCount = 2)

        assertTrue("Lighter workload member should have strictly higher weight", wLight > wHeavy * 5.0)
    }

    @Test
    fun shuffleDistributesTasksAcrossLargeMemberList() {
        val members = (1..25).map { idx ->
            GroupMember(uid = "u-$idx", displayName = "Member $idx", totalPoints = 0)
        }
        val tasks = (1..25).map { idx ->
            RotatoTask(id = "t-$idx", title = "Chore $idx", weight = 2, status = TaskStatus.PENDING)
        }

        val shuffled = FairnessEngine.shufflePendingTasks(tasks, members, Random(42))
        val uniqueAssignees = shuffled.map { it.assigneeId }.toSet()

        assertTrue("Expected broad distribution across 25 members, got ${uniqueAssignees.size}", uniqueAssignees.size >= 15)
    }

    @Test
    fun recurrenceComputesNextDueTimestamp() {
        val base = 1_700_000_000_000L
        assertNull(FairnessEngine.nextDueTimestamp(base, RecurrenceRule.ONCE))

        val daily = FairnessEngine.nextDueTimestamp(base, RecurrenceRule.DAILY)
        assertNotNull(daily)
        assertEquals(base + 86_400_000L, daily)

        val weekly = FairnessEngine.nextDueTimestamp(base, RecurrenceRule.WEEKLY)
        assertEquals(base + 7 * 86_400_000L, weekly)

        val custom = FairnessEngine.nextDueTimestamp(base, RecurrenceRule.CUSTOM_DAYS, customIntervalDays = 5)
        assertEquals(base + 5 * 86_400_000L, custom)
    }
}
