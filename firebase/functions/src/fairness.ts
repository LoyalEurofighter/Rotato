export interface MemberStats {
  uid: string;
  displayName: string;
  totalPoints: number;
  missedCount: number;
}

export interface ShuffleTaskInput {
  id: string;
  weight: number;
  assigneeId?: string;
  previousAssigneeId?: string;
}

export interface ShuffleAssignment {
  taskId: string;
  previousAssigneeId: string;
  assigneeId: string;
  assigneeName: string;
}

/**
 * Computes a member's fair selection weight inversely proportional to their
 * cumulative workload (completed points + pending assigned points), with a
 * repeat-assignee penalty and an accountability boost for missed tasks.
 */
export function computeSelectionWeight(
  member: MemberStats,
  pendingPoints: number,
  minWorkload: number,
  previousAssigneeId: string | undefined,
  memberCount: number
): number {
  const workload = member.totalPoints + pendingPoints;
  const delta = Math.max(0, workload - minWorkload);
  const baseWeight = 1 / Math.pow(1 + delta, 1.5);
  const accountabilityBoost = 1 + member.missedCount * 0.15;
  const repeatPenalty =
    memberCount > 1 && previousAssigneeId && member.uid === previousAssigneeId
      ? 0.2
      : 1.0;
  return Math.max(0.01, baseWeight * accountabilityBoost * repeatPenalty);
}

/**
 * Selects one assignee from an arbitrarily large group using weighted random sampling.
 */
export function selectFairAssignee(
  members: MemberStats[],
  pendingPointsByMember: Map<string, number>,
  previousAssigneeId?: string,
  rng: () => number = Math.random
): MemberStats | null {
  if (members.length === 0) return null;
  if (members.length === 1) return members[0];

  let minWorkload = Number.POSITIVE_INFINITY;
  for (const m of members) {
    const w = m.totalPoints + (pendingPointsByMember.get(m.uid) ?? 0);
    if (w < minWorkload) minWorkload = w;
  }

  const weights = members.map((m) =>
    computeSelectionWeight(
      m,
      pendingPointsByMember.get(m.uid) ?? 0,
      minWorkload,
      previousAssigneeId,
      members.length
    )
  );

  const totalWeight = weights.reduce((acc, w) => acc + w, 0);
  let target = rng() * totalWeight;
  for (let i = 0; i < members.length; i++) {
    target -= weights[i];
    if (target <= 0) {
      return members[i];
    }
  }
  return members[members.length - 1];
}

/**
 * Fairly assigns pending tasks across all members (heaviest tasks first).
 */
export function computeFairShuffle(
  tasks: ShuffleTaskInput[],
  members: MemberStats[],
  initialPendingPoints: Map<string, number> = new Map(),
  rng: () => number = Math.random
): ShuffleAssignment[] {
  if (members.length === 0 || tasks.length === 0) return [];

  const pendingPoints = new Map(initialPendingPoints);
  const sorted = [...tasks].sort((a, b) => b.weight - a.weight);
  const assignments: ShuffleAssignment[] = [];

  for (const task of sorted) {
    const prevId = task.assigneeId || task.previousAssigneeId || "";
    const chosen = selectFairAssignee(members, pendingPoints, prevId, rng);
    if (!chosen) continue;

    pendingPoints.set(chosen.uid, (pendingPoints.get(chosen.uid) ?? 0) + task.weight);
    assignments.push({
      taskId: task.id,
      previousAssigneeId: prevId,
      assigneeId: chosen.uid,
      assigneeName: chosen.displayName,
    });
  }

  return assignments;
}
