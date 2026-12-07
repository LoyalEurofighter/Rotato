package com.rotato.app.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.functions.FirebaseFunctions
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
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Production repository backed by Firebase Auth, Cloud Firestore, and Cloud Functions.
 */
class FirebaseRotatoRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val functions: FirebaseFunctions = FirebaseFunctions.getInstance()
) : RotatoRepository {

    override val isDemoMode: Boolean = false

    override fun observeCurrentUser(): Flow<RotatoUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val u = firebaseAuth.currentUser
            trySend(
                u?.let {
                    RotatoUser(
                        uid = it.uid,
                        displayName = it.displayName?.takeIf { n -> n.isNotBlank() }
                            ?: it.email?.substringBefore("@")
                            ?: "Rotato Member",
                        email = it.email.orEmpty(),
                        isAnonymous = it.isAnonymous
                    )
                }
            )
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun signInWithEmail(email: String, password: String): Result<RotatoUser> =
        runCatching {
            val res = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val u = res.user ?: error("Authentication failed")
            RotatoUser(
                uid = u.uid,
                displayName = u.displayName ?: email.substringBefore("@"),
                email = u.email.orEmpty(),
                isAnonymous = false
            )
        }

    override suspend fun signUpWithEmail(
        displayName: String,
        email: String,
        password: String
    ): Result<RotatoUser> = runCatching {
        val res = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val u = res.user ?: error("Sign-up failed")
        u.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(displayName.trim()).build())
            .await()
        RotatoUser(
            uid = u.uid,
            displayName = displayName.trim(),
            email = u.email.orEmpty(),
            isAnonymous = false
        )
    }

    override suspend fun signInAnonymously(displayName: String): Result<RotatoUser> = runCatching {
        val res = auth.signInAnonymously().await()
        val u = res.user ?: error("Guest sign-in failed")
        val name = displayName.trim().ifBlank { "Guest ${u.uid.take(4).uppercase()}" }
        u.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name).build()).await()
        RotatoUser(
            uid = u.uid,
            displayName = name,
            email = "",
            isAnonymous = true
        )
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    override fun observeUserGroups(uid: String): Flow<List<RotatoGroup>> = callbackFlow {
        val registration = db.collection("users")
            .document(uid)
            .collection("groups")
            .orderBy("joinedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val groups = snapshot.documents.map { doc ->
                    RotatoGroup(
                        id = doc.id,
                        name = doc.getString("name").orEmpty(),
                        description = doc.getString("description").orEmpty(),
                        inviteCode = doc.getString("inviteCode").orEmpty(),
                        createdBy = doc.getString("createdBy").orEmpty(),
                        memberCount = (doc.getLong("memberCount") ?: 1L).toInt(),
                        createdAt = doc.getTimestamp("createdAt")?.toDate()?.time
                            ?: System.currentTimeMillis()
                    )
                }
                trySend(groups)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun createGroup(name: String, description: String): Result<RotatoGroup> =
        runCatching {
            val payload = hashMapOf(
                "name" to name.trim(),
                "description" to description.trim(),
                "displayName" to (auth.currentUser?.displayName ?: "Member")
            )
            val result = functions.getHttpsCallable("createGroup").call(payload).await()
            @Suppress("UNCHECKED_CAST")
            val data = result.getData() as? Map<String, Any?> ?: error("Invalid createGroup response")
            RotatoGroup(
                id = data["groupId"] as? String ?: "",
                name = data["name"] as? String ?: name,
                description = data["description"] as? String ?: description,
                inviteCode = data["inviteCode"] as? String ?: "",
                createdBy = auth.currentUser?.uid.orEmpty(),
                memberCount = 1
            )
        }

    override suspend fun joinGroupByInviteCode(inviteCode: String): Result<RotatoGroup> =
        runCatching {
            val payload = hashMapOf(
                "inviteCode" to inviteCode.trim().uppercase(),
                "displayName" to (auth.currentUser?.displayName ?: "Member")
            )
            val result = functions.getHttpsCallable("joinGroupByInviteCode").call(payload).await()
            @Suppress("UNCHECKED_CAST")
            val data = result.getData() as? Map<String, Any?> ?: error("Invalid join response")
            RotatoGroup(
                id = data["groupId"] as? String ?: "",
                name = data["name"] as? String ?: "",
                description = data["description"] as? String ?: "",
                inviteCode = data["inviteCode"] as? String ?: inviteCode.trim().uppercase(),
                memberCount = (data["memberCount"] as? Number)?.toInt() ?: 1
            )
        }

    override suspend fun regenerateInviteCode(groupId: String): Result<String> = runCatching {
        val result = functions.getHttpsCallable("regenerateInviteCode")
            .call(hashMapOf("groupId" to groupId))
            .await()
        @Suppress("UNCHECKED_CAST")
        val data = result.getData() as? Map<String, Any?> ?: error("Invalid response")
        data["inviteCode"] as? String ?: error("Missing inviteCode")
    }

    override fun observeMembers(groupId: String): Flow<List<GroupMember>> = callbackFlow {
        val registration = db.collection("groups")
            .document(groupId)
            .collection("members")
            .orderBy("totalPoints", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val members = snapshot.documents.map { doc ->
                    GroupMember(
                        uid = doc.id,
                        displayName = doc.getString("displayName") ?: "Member",
                        role = doc.getString("role") ?: "member",
                        completedCount = (doc.getLong("completedCount") ?: 0L).toInt(),
                        missedCount = (doc.getLong("missedCount") ?: 0L).toInt(),
                        totalPoints = (doc.getLong("totalPoints") ?: 0L).toInt(),
                        activePunishments = (doc.getLong("activePunishments") ?: 0L).toInt(),
                        joinedAt = doc.getTimestamp("joinedAt")?.toDate()?.time ?: 0L,
                        lastAssignedAt = doc.getTimestamp("lastAssignedAt")?.toDate()?.time ?: 0L
                    )
                }
                trySend(members)
            }
        awaitClose { registration.remove() }
    }

    override fun observeTasks(groupId: String): Flow<List<RotatoTask>> = callbackFlow {
        val registration = db.collection("groups")
            .document(groupId)
            .collection("tasks")
            .orderBy("dueAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val tasks = snapshot.documents.map { doc ->
                    RotatoTask(
                        id = doc.id,
                        groupId = groupId,
                        title = doc.getString("title").orEmpty(),
                        description = doc.getString("description").orEmpty(),
                        weight = (doc.getLong("weight") ?: 1L).toInt(),
                        recurrence = RecurrenceRule.fromString(doc.getString("recurrence")),
                        customIntervalDays = (doc.getLong("customIntervalDays") ?: 3L).toInt(),
                        assigneeId = doc.getString("assigneeId").orEmpty(),
                        assigneeName = doc.getString("assigneeName") ?: "Unassigned",
                        previousAssigneeId = doc.getString("previousAssigneeId").orEmpty(),
                        status = TaskStatus.fromString(doc.getString("status")),
                        dueAt = doc.getTimestamp("dueAt")?.toDate()?.time
                            ?: System.currentTimeMillis(),
                        punishmentTitle = doc.getString("punishmentTitle").orEmpty(),
                        createdAt = doc.getTimestamp("createdAt")?.toDate()?.time
                            ?: System.currentTimeMillis(),
                        completedAt = doc.getTimestamp("completedAt")?.toDate()?.time
                    )
                }
                trySend(tasks)
            }
        awaitClose { registration.remove() }
    }

    override fun observePunishments(groupId: String): Flow<List<Punishment>> = callbackFlow {
        val registration = db.collection("groups")
            .document(groupId)
            .collection("punishments")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot.documents.map { doc ->
                    Punishment(
                        id = doc.id,
                        groupId = groupId,
                        memberId = doc.getString("memberId").orEmpty(),
                        memberName = doc.getString("memberName").orEmpty(),
                        taskId = doc.getString("taskId").orEmpty(),
                        taskTitle = doc.getString("taskTitle").orEmpty(),
                        title = doc.getString("title").orEmpty(),
                        description = doc.getString("description").orEmpty(),
                        status = PunishmentStatus.fromString(doc.getString("status")),
                        createdAt = doc.getTimestamp("createdAt")?.toDate()?.time
                            ?: System.currentTimeMillis(),
                        servedAt = doc.getTimestamp("servedAt")?.toDate()?.time
                    )
                }
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    override fun observePunishmentPool(groupId: String): Flow<List<PunishmentTemplate>> =
        callbackFlow {
            val registration = db.collection("groups")
                .document(groupId)
                .collection("punishmentPool")
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snapshot.documents.map { doc ->
                        PunishmentTemplate(
                            id = doc.id,
                            title = doc.getString("title").orEmpty(),
                            description = doc.getString("description").orEmpty(),
                            severity = (doc.getLong("severity") ?: 1L).toInt()
                        )
                    }
                    trySend(list)
                }
            awaitClose { registration.remove() }
        }

    override fun observeActivity(groupId: String): Flow<List<ActivityItem>> = callbackFlow {
        val registration = db.collection("groups")
            .document(groupId)
            .collection("activity")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot.documents.map { doc ->
                    ActivityItem(
                        id = doc.id,
                        type = doc.getString("type") ?: "INFO",
                        message = doc.getString("message").orEmpty(),
                        actorName = doc.getString("actorName").orEmpty(),
                        createdAt = doc.getTimestamp("createdAt")?.toDate()?.time
                            ?: System.currentTimeMillis()
                    )
                }
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun createTask(
        groupId: String,
        title: String,
        description: String,
        weight: Int,
        recurrence: RecurrenceRule,
        customIntervalDays: Int,
        dueAt: Long,
        punishmentTitle: String
    ): Result<Unit> = runCatching {
        val taskData = hashMapOf(
            "title" to title.trim(),
            "description" to description.trim(),
            "weight" to weight.coerceIn(1, 5),
            "recurrence" to recurrence.name,
            "customIntervalDays" to customIntervalDays.coerceAtLeast(1),
            "assigneeId" to "",
            "assigneeName" to "Unassigned",
            "previousAssigneeId" to "",
            "status" to TaskStatus.PENDING.name,
            "dueAt" to Timestamp(java.util.Date(dueAt)),
            "punishmentTitle" to punishmentTitle.trim(),
            "createdAt" to Timestamp.now(),
            "createdBy" to (auth.currentUser?.uid ?: "")
        )
        db.collection("groups").document(groupId).collection("tasks").add(taskData).await()
        // Automatically fair-assign newly added task via Cloud Function
        functions.getHttpsCallable("shuffleAssignments")
            .call(hashMapOf("groupId" to groupId, "onlyUnassigned" to true))
            .await()
    }

    override suspend fun deleteTask(groupId: String, taskId: String): Result<Unit> = runCatching {
        db.collection("groups").document(groupId).collection("tasks").document(taskId).delete().await()
    }

    override suspend fun completeTask(groupId: String, taskId: String): Result<String> = runCatching {
        val result = functions.getHttpsCallable("completeTask")
            .call(hashMapOf("groupId" to groupId, "taskId" to taskId))
            .await()
        @Suppress("UNCHECKED_CAST")
        val data = result.getData() as? Map<String, Any?>
        data?.get("message") as? String ?: "Task completed!"
    }

    override suspend fun markTaskMissed(groupId: String, taskId: String): Result<String> =
        runCatching {
            val result = functions.getHttpsCallable("assignPunishment")
                .call(hashMapOf("groupId" to groupId, "taskId" to taskId))
                .await()
            @Suppress("UNCHECKED_CAST")
            val data = result.getData() as? Map<String, Any?>
            data?.get("message") as? String ?: "Punishment assigned!"
        }

    override suspend fun shuffleTasks(groupId: String): Result<String> = runCatching {
        val result = functions.getHttpsCallable("shuffleAssignments")
            .call(hashMapOf("groupId" to groupId, "onlyUnassigned" to false))
            .await()
        @Suppress("UNCHECKED_CAST")
        val data = result.getData() as? Map<String, Any?>
        data?.get("message") as? String ?: "Fair weighted shuffle complete!"
    }

    override suspend fun addPunishmentTemplate(
        groupId: String,
        title: String,
        description: String,
        severity: Int
    ): Result<Unit> = runCatching {
        db.collection("groups").document(groupId).collection("punishmentPool").add(
            hashMapOf(
                "title" to title.trim(),
                "description" to description.trim(),
                "severity" to severity.coerceIn(1, 3),
                "createdAt" to Timestamp.now()
            )
        ).await()
    }

    override suspend fun removePunishmentTemplate(groupId: String, templateId: String): Result<Unit> =
        runCatching {
            db.collection("groups").document(groupId)
                .collection("punishmentPool").document(templateId).delete().await()
        }

    override suspend fun assignPunishment(
        groupId: String,
        memberId: String,
        title: String,
        description: String,
        taskId: String,
        taskTitle: String
    ): Result<Unit> = runCatching {
        functions.getHttpsCallable("assignPunishment").call(
            hashMapOf(
                "groupId" to groupId,
                "memberId" to memberId,
                "title" to title.trim(),
                "description" to description.trim(),
                "taskId" to taskId,
                "taskTitle" to taskTitle
            )
        ).await()
    }

    override suspend fun servePunishment(groupId: String, punishmentId: String): Result<Unit> =
        runCatching {
            functions.getHttpsCallable("servePunishment")
                .call(hashMapOf("groupId" to groupId, "punishmentId" to punishmentId))
                .await()
        }
}
