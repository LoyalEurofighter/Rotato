package com.rotato.app.data.repository

import com.rotato.app.data.model.ActivityItem
import com.rotato.app.data.model.GroupMember
import com.rotato.app.data.model.Punishment
import com.rotato.app.data.model.PunishmentTemplate
import com.rotato.app.data.model.RecurrenceRule
import com.rotato.app.data.model.RotatoGroup
import com.rotato.app.data.model.RotatoTask
import com.rotato.app.data.model.RotatoUser
import kotlinx.coroutines.flow.Flow

interface RotatoRepository {
    val isDemoMode: Boolean

    fun observeCurrentUser(): Flow<RotatoUser?>
    suspend fun signInWithEmail(email: String, password: String): Result<RotatoUser>
    suspend fun signUpWithEmail(displayName: String, email: String, password: String): Result<RotatoUser>
    suspend fun signInAnonymously(displayName: String): Result<RotatoUser>
    suspend fun signOut()

    fun observeUserGroups(uid: String): Flow<List<RotatoGroup>>
    suspend fun createGroup(name: String, description: String): Result<RotatoGroup>
    suspend fun joinGroupByInviteCode(inviteCode: String): Result<RotatoGroup>
    suspend fun regenerateInviteCode(groupId: String): Result<String>

    fun observeMembers(groupId: String): Flow<List<GroupMember>>
    fun observeTasks(groupId: String): Flow<List<RotatoTask>>
    fun observePunishments(groupId: String): Flow<List<Punishment>>
    fun observePunishmentPool(groupId: String): Flow<List<PunishmentTemplate>>
    fun observeActivity(groupId: String): Flow<List<ActivityItem>>

    suspend fun createTask(
        groupId: String,
        title: String,
        description: String,
        weight: Int,
        recurrence: RecurrenceRule,
        customIntervalDays: Int,
        dueAt: Long,
        punishmentTitle: String
    ): Result<Unit>

    suspend fun deleteTask(groupId: String, taskId: String): Result<Unit>
    suspend fun completeTask(groupId: String, taskId: String): Result<String>
    suspend fun markTaskMissed(groupId: String, taskId: String): Result<String>
    suspend fun shuffleTasks(groupId: String): Result<String>

    suspend fun addPunishmentTemplate(
        groupId: String,
        title: String,
        description: String,
        severity: Int
    ): Result<Unit>

    suspend fun removePunishmentTemplate(groupId: String, templateId: String): Result<Unit>
    suspend fun assignPunishment(
        groupId: String,
        memberId: String,
        title: String,
        description: String,
        taskId: String = "",
        taskTitle: String = ""
    ): Result<Unit>

    suspend fun servePunishment(groupId: String, punishmentId: String): Result<Unit>

    /** Demo-only helper to simulate additional members joining via invite code */
    suspend fun simulateMemberJoin(groupId: String, displayName: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Use the invite code to join in live mode"))
}
