import * as crypto from "crypto";
import * as admin from "firebase-admin";
import { onCall, HttpsError } from "firebase-functions/v2/https";
import { onSchedule } from "firebase-functions/v2/scheduler";
import {
  computeFairShuffle,
  MemberStats,
  selectFairAssignee,
  ShuffleTaskInput,
} from "./fairness";
import { computeNextDueDate } from "./recurrence";

admin.initializeApp();
const db = admin.firestore();

const INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

function generateInviteCode(): string {
  const bytes = crypto.randomBytes(6);
  let suffix = "";
  for (let i = 0; i < 6; i++) {
    suffix += INVITE_ALPHABET[bytes[i] % INVITE_ALPHABET.length];
  }
  return `ROT-${suffix}`;
}

async function generateUniqueInviteCode(): Promise<string> {
  for (let attempt = 0; attempt < 10; attempt++) {
    const code = generateInviteCode();
    const snap = await db.collection("inviteCodes").doc(code).get();
    if (!snap.exists) return code;
  }
  throw new HttpsError("internal", "Could not allocate a unique invite code.");
}

async function assertMember(groupId: string, uid: string): Promise<admin.firestore.DocumentData> {
  const memberSnap = await db
    .collection("groups")
    .doc(groupId)
    .collection("members")
    .doc(uid)
    .get();
  if (!memberSnap.exists) {
    throw new HttpsError("permission-denied", "You are not a member of this group.");
  }
  return memberSnap.data()!;
}

async function loadGroupMembers(groupId: string): Promise<MemberStats[]> {
  const snap = await db.collection("groups").doc(groupId).collection("members").get();
  return snap.docs.map((doc) => {
    const d = doc.data();
    return {
      uid: doc.id,
      displayName: (d.displayName as string) || "Member",
      totalPoints: Number(d.totalPoints || 0),
      missedCount: Number(d.missedCount || 0),
    };
  });
}

async function logActivity(
  groupId: string,
  type: string,
  message: string,
  actorName: string
): Promise<void> {
  await db.collection("groups").doc(groupId).collection("activity").add({
    type,
    message,
    actorName,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });
}

async function pickPunishmentFromPool(
  groupId: string,
  preferredTitle?: string
): Promise<{ title: string; description: string }> {
  if (preferredTitle && preferredTitle.trim().length > 0) {
    return {
      title: preferredTitle.trim(),
      description: "Task-specific punishment for missing the deadline.",
    };
  }
  const poolSnap = await db
    .collection("groups")
    .doc(groupId)
    .collection("punishmentPool")
    .get();
  if (poolSnap.empty) {
    return {
      title: "Buy coffee for the group",
      description: "Default Rotato punishment for a missed task.",
    };
  }
  const randomDoc = poolSnap.docs[crypto.randomInt(poolSnap.docs.length)];
  const d = randomDoc.data();
  return {
    title: (d.title as string) || "Buy coffee for the group",
    description: (d.description as string) || "",
  };
}

/**
 * Creates a new rotation group with a unique shareable invite code,
 * seeds a default punishment pool, and adds the creator as admin.
 */
export const createGroup = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Sign in to create a group.");
  }
  const uid = request.auth.uid;
  const name = String(request.data?.name || "").trim();
  const description = String(request.data?.description || "").trim();
  const displayName = String(
    request.data?.displayName || request.auth.token.name || "Member"
  ).trim();

  if (!name || name.length > 80) {
    throw new HttpsError("invalid-argument", "Group name must be 1–80 characters.");
  }

  const inviteCode = await generateUniqueInviteCode();
  const groupRef = db.collection("groups").doc();
  const now = admin.firestore.FieldValue.serverTimestamp();

  const batch = db.batch();
  batch.set(groupRef, {
    name,
    description,
    inviteCode,
    createdBy: uid,
    memberCount: 1,
    createdAt: now,
  });

  batch.set(db.collection("inviteCodes").doc(inviteCode), {
    groupId: groupRef.id,
    createdBy: uid,
    createdAt: now,
  });

  batch.set(groupRef.collection("members").doc(uid), {
    displayName,
    role: "admin",
    completedCount: 0,
    missedCount: 0,
    totalPoints: 0,
    activePunishments: 0,
    joinedAt: now,
    lastAssignedAt: null,
  });

  batch.set(db.collection("users").doc(uid).collection("groups").doc(groupRef.id), {
    name,
    description,
    inviteCode,
    createdBy: uid,
    memberCount: 1,
    joinedAt: now,
    createdAt: now,
  });

  const defaultPunishments = [
    {
      title: "Buy coffee for the group",
      description: "Treat everyone on the next coffee run.",
      severity: 1,
    },
    {
      title: "Bring snacks to next meetup",
      description: "Provide snacks and drinks for the crew.",
      severity: 2,
    },
    {
      title: "Take an extra chore",
      description: "Handle a bonus task in the next rotation.",
      severity: 2,
    },
  ];
  for (const item of defaultPunishments) {
    batch.set(groupRef.collection("punishmentPool").doc(), {
      ...item,
      createdAt: now,
    });
  }

  await batch.commit();
  await logActivity(
    groupRef.id,
    "INFO",
    `${displayName} created '${name}' (Invite: ${inviteCode}).`,
    displayName
  );

  return {
    groupId: groupRef.id,
    name,
    description,
    inviteCode,
    memberCount: 1,
  };
});

/**
 * Joins an existing group using its invite code.
 * Supports unlimited members by storing memberships in `groups/{groupId}/members/{uid}`.
 */
export const joinGroupByInviteCode = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Sign in to join a group.");
  }
  const uid = request.auth.uid;
  const inviteCode = String(request.data?.inviteCode || "")
    .trim()
    .toUpperCase();
  const displayName = String(
    request.data?.displayName || request.auth.token.name || "Member"
  ).trim();

  if (!inviteCode) {
    throw new HttpsError("invalid-argument", "Invite code is required.");
  }

  const codeSnap = await db.collection("inviteCodes").doc(inviteCode).get();
  if (!codeSnap.exists) {
    throw new HttpsError("not-found", "Invalid or expired invite code.");
  }
  const groupId = codeSnap.data()!.groupId as string;
  const groupRef = db.collection("groups").doc(groupId);
  const memberRef = groupRef.collection("members").doc(uid);

  const result = await db.runTransaction(async (tx) => {
    const groupSnap = await tx.get(groupRef);
    if (!groupSnap.exists) {
      throw new HttpsError("not-found", "Group no longer exists.");
    }
    const groupData = groupSnap.data()!;
    const existingMember = await tx.get(memberRef);
    const now = admin.firestore.FieldValue.serverTimestamp();

    let newCount = Number(groupData.memberCount || 1);
    if (!existingMember.exists) {
      newCount += 1;
      tx.set(memberRef, {
        displayName,
        role: "member",
        completedCount: 0,
        missedCount: 0,
        totalPoints: 0,
        activePunishments: 0,
        joinedAt: now,
        lastAssignedAt: null,
      });
      tx.update(groupRef, {
        memberCount: admin.firestore.FieldValue.increment(1),
      });
    }

    tx.set(
      db.collection("users").doc(uid).collection("groups").doc(groupId),
      {
        name: groupData.name || "",
        description: groupData.description || "",
        inviteCode: groupData.inviteCode || inviteCode,
        createdBy: groupData.createdBy || "",
        memberCount: newCount,
        joinedAt: now,
        createdAt: groupData.createdAt || now,
      },
      { merge: true }
    );

    return {
      groupId,
      name: groupData.name || "",
      description: groupData.description || "",
      inviteCode: groupData.inviteCode || inviteCode,
      memberCount: newCount,
      newlyJoined: !existingMember.exists,
    };
  });

  if (result.newlyJoined) {
    await logActivity(
      groupId,
      "MEMBER_JOINED",
      `${displayName} joined via invite code ${inviteCode}.`,
      displayName
    );
  }

  return result;
});

/**
 * Rotates a group's invite code (admin only).
 */
export const regenerateInviteCode = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Sign in required.");
  }
  const groupId = String(request.data?.groupId || "");
  if (!groupId) throw new HttpsError("invalid-argument", "groupId is required.");

  const member = await assertMember(groupId, request.auth.uid);
  if (member.role !== "admin") {
    throw new HttpsError("permission-denied", "Only group admins can rotate the invite code.");
  }

  const groupRef = db.collection("groups").doc(groupId);
  const groupSnap = await groupRef.get();
  if (!groupSnap.exists) throw new HttpsError("not-found", "Group not found.");

  const oldCode = groupSnap.data()!.inviteCode as string;
  const newCode = await generateUniqueInviteCode();

  const batch = db.batch();
  if (oldCode) {
    batch.delete(db.collection("inviteCodes").doc(oldCode));
  }
  batch.set(db.collection("inviteCodes").doc(newCode), {
    groupId,
    createdBy: request.auth.uid,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });
  batch.update(groupRef, { inviteCode: newCode });
  batch.set(
    db.collection("users").doc(request.auth.uid).collection("groups").doc(groupId),
    { inviteCode: newCode },
    { merge: true }
  );
  await batch.commit();

  await logActivity(
    groupId,
    "INFO",
    `Invite code rotated to ${newCode}.`,
    (member.displayName as string) || "Admin"
  );

  return { inviteCode: newCode };
});

/**
 * Fair weighted shuffle of pending tasks across all group members.
 */
export const shuffleAssignments = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Sign in required.");
  }
  const groupId = String(request.data?.groupId || "");
  const onlyUnassigned = Boolean(request.data?.onlyUnassigned);
  if (!groupId) throw new HttpsError("invalid-argument", "groupId is required.");

  const caller = await assertMember(groupId, request.auth.uid);
  const members = await loadGroupMembers(groupId);
  if (members.length === 0) {
    throw new HttpsError("failed-precondition", "No members in group.");
  }

  const pendingSnap = await db
    .collection("groups")
    .doc(groupId)
    .collection("tasks")
    .where("status", "==", "PENDING")
    .get();

  const initialPendingPoints = new Map<string, number>();
  const toShuffle: ShuffleTaskInput[] = [];

  for (const doc of pendingSnap.docs) {
    const d = doc.data();
    const weight = Number(d.weight || 1);
    const assigneeId = String(d.assigneeId || "");
    if (onlyUnassigned && assigneeId) {
      initialPendingPoints.set(
        assigneeId,
        (initialPendingPoints.get(assigneeId) ?? 0) + weight
      );
    } else {
      toShuffle.push({
        id: doc.id,
        weight,
        assigneeId,
        previousAssigneeId: String(d.previousAssigneeId || ""),
      });
    }
  }

  const assignments = computeFairShuffle(toShuffle, members, initialPendingPoints);

  // Commit in chunks of 450 to stay safely under Firestore's 500-op batch limit
  const tasksCol = db.collection("groups").doc(groupId).collection("tasks");
  for (let i = 0; i < assignments.length; i += 450) {
    const chunk = assignments.slice(i, i + 450);
    const batch = db.batch();
    for (const a of chunk) {
      batch.update(tasksCol.doc(a.taskId), {
        previousAssigneeId: a.previousAssigneeId,
        assigneeId: a.assigneeId,
        assigneeName: a.assigneeName,
      });
    }
    await batch.commit();
  }

  const msg = `Fair weighted shuffle assigned ${assignments.length} task(s) across ${members.length} members.`;
  if (!onlyUnassigned && assignments.length > 0) {
    await logActivity(groupId, "SHUFFLE", msg, (caller.displayName as string) || "Member");
  }

  return { updatedCount: assignments.length, message: msg };
});

/**
 * Completes a task, awards fairness points to the assignee, and if recurring,
 * schedules the next occurrence with a newly shuffled fair assignee.
 */
export const completeTask = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Sign in required.");
  }
  const groupId = String(request.data?.groupId || "");
  const taskId = String(request.data?.taskId || "");
  if (!groupId || !taskId) {
    throw new HttpsError("invalid-argument", "groupId and taskId are required.");
  }

  await assertMember(groupId, request.auth.uid);
  const members = await loadGroupMembers(groupId);
  const taskRef = db.collection("groups").doc(groupId).collection("tasks").doc(taskId);
  const taskSnap = await taskRef.get();
  if (!taskSnap.exists) {
    throw new HttpsError("not-found", "Task not found.");
  }

  const task = taskSnap.data()!;
  const weight = Number(task.weight || 1);
  const assigneeId = String(task.assigneeId || request.auth.uid);
  const assigneeName = String(task.assigneeName || "Member");
  const dueDate =
    task.dueAt && typeof task.dueAt.toDate === "function"
      ? task.dueAt.toDate()
      : new Date();

  const nextDue = computeNextDueDate(
    dueDate,
    String(task.recurrence || "ONCE"),
    Number(task.customIntervalDays || 3)
  );

  // Update member stats in memory so the next recurring assignment reflects the newly earned points
  const updatedMembers = members.map((m) =>
    m.uid === assigneeId ? { ...m, totalPoints: m.totalPoints + weight } : m
  );

  const batch = db.batch();
  const memberRef = db
    .collection("groups")
    .doc(groupId)
    .collection("members")
    .doc(assigneeId);
  batch.update(memberRef, {
    completedCount: admin.firestore.FieldValue.increment(1),
    totalPoints: admin.firestore.FieldValue.increment(weight),
    lastAssignedAt: admin.firestore.FieldValue.serverTimestamp(),
  });

  let message: string;
  if (nextDue) {
    const nextAssignee = selectFairAssignee(updatedMembers, new Map(), assigneeId);
    batch.update(taskRef, {
      previousAssigneeId: assigneeId,
      assigneeId: nextAssignee?.uid || "",
      assigneeName: nextAssignee?.displayName || "Unassigned",
      dueAt: admin.firestore.Timestamp.fromDate(nextDue),
      status: "PENDING",
      completedAt: admin.firestore.FieldValue.serverTimestamp(),
    });
    message = `Completed! Next (${task.recurrence}) rotated to ${
      nextAssignee?.displayName || "Unassigned"
    }.`;
  } else {
    batch.update(taskRef, {
      status: "COMPLETED",
      completedAt: admin.firestore.FieldValue.serverTimestamp(),
    });
    message = `Completed '${task.title}' (+${weight} pts)!`;
  }

  await batch.commit();
  await logActivity(
    groupId,
    "TASK_COMPLETED",
    `${assigneeName} completed '${task.title}' (+${weight} pts).`,
    assigneeName
  );

  return { message };
});

/**
 * Assigns a punishment for a missed task (or manually to a member).
 */
export const assignPunishment = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Sign in required.");
  }
  const groupId = String(request.data?.groupId || "");
  const taskId = String(request.data?.taskId || "");
  if (!groupId) throw new HttpsError("invalid-argument", "groupId is required.");

  const caller = await assertMember(groupId, request.auth.uid);
  const members = await loadGroupMembers(groupId);

  let memberId = String(request.data?.memberId || "");
  let memberName = "";
  let taskTitle = String(request.data?.taskTitle || "");
  let title = String(request.data?.title || "");
  let description = String(request.data?.description || "");

  const batch = db.batch();

  if (taskId) {
    const taskRef = db.collection("groups").doc(groupId).collection("tasks").doc(taskId);
    const taskSnap = await taskRef.get();
    if (!taskSnap.exists) throw new HttpsError("not-found", "Task not found.");
    const task = taskSnap.data()!;
    memberId = String(task.assigneeId || memberId);
    memberName = String(task.assigneeName || "Member");
    taskTitle = String(task.title || "");

    const picked = await pickPunishmentFromPool(groupId, String(task.punishmentTitle || ""));
    title = title || picked.title;
    description = description || picked.description;

    const dueDate =
      task.dueAt && typeof task.dueAt.toDate === "function"
        ? task.dueAt.toDate()
        : new Date();
    const nextDue = computeNextDueDate(
      dueDate,
      String(task.recurrence || "ONCE"),
      Number(task.customIntervalDays || 3)
    );
    if (nextDue) {
      const nextAssignee = selectFairAssignee(members, new Map(), memberId);
      batch.update(taskRef, {
        previousAssigneeId: memberId,
        assigneeId: nextAssignee?.uid || "",
        assigneeName: nextAssignee?.displayName || "Unassigned",
        dueAt: admin.firestore.Timestamp.fromDate(nextDue),
        status: "PENDING",
      });
    } else {
      batch.update(taskRef, { status: "MISSED" });
    }
  } else {
    const picked = await pickPunishmentFromPool(groupId, title);
    title = picked.title;
    description = description || picked.description;
    const found = members.find((m) => m.uid === memberId);
    memberName = found?.displayName || "Member";
  }

  if (!memberId) {
    throw new HttpsError("invalid-argument", "Target memberId could not be determined.");
  }

  const punishmentRef = db
    .collection("groups")
    .doc(groupId)
    .collection("punishments")
    .doc();
  batch.set(punishmentRef, {
    groupId,
    memberId,
    memberName,
    taskId,
    taskTitle,
    title,
    description,
    status: "ACTIVE",
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
    servedAt: null,
  });

  const memberRef = db
    .collection("groups")
    .doc(groupId)
    .collection("members")
    .doc(memberId);
  batch.update(memberRef, {
    missedCount: admin.firestore.FieldValue.increment(taskId ? 1 : 0),
    activePunishments: admin.firestore.FieldValue.increment(1),
  });

  await batch.commit();

  const message = taskTitle
    ? `${memberName} missed '${taskTitle}' -> Punishment: ${title}`
    : `Assigned '${title}' to ${memberName}.`;
  await logActivity(groupId, "PUNISHMENT", message, (caller.displayName as string) || "Rotato Bot");

  return { punishmentId: punishmentRef.id, message };
});

/**
 * Marks an active punishment as served and decrements the member's active count.
 */
export const servePunishment = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Sign in required.");
  }
  const groupId = String(request.data?.groupId || "");
  const punishmentId = String(request.data?.punishmentId || "");
  if (!groupId || !punishmentId) {
    throw new HttpsError("invalid-argument", "groupId and punishmentId are required.");
  }

  await assertMember(groupId, request.auth.uid);
  const punRef = db
    .collection("groups")
    .doc(groupId)
    .collection("punishments")
    .doc(punishmentId);
  const punSnap = await punRef.get();
  if (!punSnap.exists) throw new HttpsError("not-found", "Punishment not found.");
  const pun = punSnap.data()!;
  if (pun.status === "SERVED") {
    return { message: "Already served." };
  }

  const batch = db.batch();
  batch.update(punRef, {
    status: "SERVED",
    servedAt: admin.firestore.FieldValue.serverTimestamp(),
  });
  if (pun.memberId) {
    batch.update(
      db.collection("groups").doc(groupId).collection("members").doc(String(pun.memberId)),
      {
        activePunishments: admin.firestore.FieldValue.increment(-1),
      }
    );
  }
  await batch.commit();

  await logActivity(
    groupId,
    "INFO",
    `${pun.memberName || "Member"} served punishment '${pun.title}'.`,
    String(pun.memberName || "Member")
  );

  return { message: "Punishment marked as served!" };
});

/**
 * Hourly scheduled job that detects overdue pending tasks across all groups,
 * issues a punishment to the assignee, and rotates recurring tasks to the next fair member.
 */
export const checkOverdueTasks = onSchedule("every 1 hours", async () => {
  const now = admin.firestore.Timestamp.now();
  const overdueSnap = await db
    .collectionGroup("tasks")
    .where("status", "==", "PENDING")
    .where("dueAt", "<", now)
    .limit(200)
    .get();

  for (const doc of overdueSnap.docs) {
    const task = doc.data();
    const groupRef = doc.ref.parent.parent;
    if (!groupRef) continue;
    const groupId = groupRef.id;
    const assigneeId = String(task.assigneeId || "");
    if (!assigneeId) continue;

    const members = await loadGroupMembers(groupId);
    const picked = await pickPunishmentFromPool(groupId, String(task.punishmentTitle || ""));
    const batch = db.batch();

    batch.set(groupRef.collection("punishments").doc(), {
      groupId,
      memberId: assigneeId,
      memberName: String(task.assigneeName || "Member"),
      taskId: doc.id,
      taskTitle: String(task.title || ""),
      title: picked.title,
      description: picked.description,
      status: "ACTIVE",
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
      servedAt: null,
    });

    batch.update(groupRef.collection("members").doc(assigneeId), {
      missedCount: admin.firestore.FieldValue.increment(1),
      activePunishments: admin.firestore.FieldValue.increment(1),
    });

    const dueDate =
      task.dueAt && typeof task.dueAt.toDate === "function"
        ? task.dueAt.toDate()
        : new Date();
    const nextDue = computeNextDueDate(
      dueDate,
      String(task.recurrence || "ONCE"),
      Number(task.customIntervalDays || 3)
    );

    if (nextDue) {
      const nextAssignee = selectFairAssignee(members, new Map(), assigneeId);
      batch.update(doc.ref, {
        previousAssigneeId: assigneeId,
        assigneeId: nextAssignee?.uid || "",
        assigneeName: nextAssignee?.displayName || "Unassigned",
        dueAt: admin.firestore.Timestamp.fromDate(nextDue),
        status: "PENDING",
      });
    } else {
      batch.update(doc.ref, { status: "MISSED" });
    }

    await batch.commit();
    await logActivity(
      groupId,
      "PUNISHMENT",
      `${task.assigneeName || "Member"} missed overdue task '${task.title}' -> Punishment: ${picked.title}.`,
      "Rotato Scheduler"
    );
  }
});
