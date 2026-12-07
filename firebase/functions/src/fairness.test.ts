import test from "node:test";
import assert from "node:assert/strict";
import { computeFairShuffle, computeSelectionWeight, MemberStats } from "./fairness";
import { computeNextDueDate } from "./recurrence";

test("lighter workload member gets strictly higher selection weight", () => {
  const light: MemberStats = { uid: "a", displayName: "Alice", totalPoints: 1, missedCount: 0 };
  const heavy: MemberStats = { uid: "b", displayName: "Bob", totalPoints: 9, missedCount: 0 };

  const wLight = computeSelectionWeight(light, 0, 1, undefined, 2);
  const wHeavy = computeSelectionWeight(heavy, 0, 1, undefined, 2);

  assert.ok(wLight > wHeavy * 5);
});

test("fair weighted shuffle scales across 30 members", () => {
  const members: MemberStats[] = Array.from({ length: 30 }, (_, i) => ({
    uid: `u-${i}`,
    displayName: `Member ${i}`,
    totalPoints: 0,
    missedCount: 0,
  }));
  const tasks = Array.from({ length: 30 }, (_, i) => ({
    id: `t-${i}`,
    weight: 2,
  }));

  let seed = 1337;
  const rng = () => {
    seed = (seed * 16807) % 2147483647;
    return (seed - 1) / 2147483646;
  };

  const assignments = computeFairShuffle(tasks, members, new Map(), rng);
  assert.equal(assignments.length, 30);
  const uniqueAssignees = new Set(assignments.map((a) => a.assigneeId));
  assert.ok(uniqueAssignees.size >= 18, `Expected broad spread, got ${uniqueAssignees.size}`);
});

test("recurrence calculates next due dates accurately", () => {
  const base = new Date("2026-01-10T12:00:00.000Z");
  assert.equal(computeNextDueDate(base, "ONCE"), null);
  assert.equal(
    computeNextDueDate(base, "DAILY")?.toISOString(),
    "2026-01-11T12:00:00.000Z"
  );
  assert.equal(
    computeNextDueDate(base, "WEEKLY")?.toISOString(),
    "2026-01-17T12:00:00.000Z"
  );
  assert.equal(
    computeNextDueDate(base, "CUSTOM_DAYS", 4)?.toISOString(),
    "2026-01-14T12:00:00.000Z"
  );
});
