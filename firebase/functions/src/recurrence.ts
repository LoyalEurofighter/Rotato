export type RecurrenceRule =
  | "ONCE"
  | "DAILY"
  | "WEEKLY"
  | "BIWEEKLY"
  | "MONTHLY"
  | "CUSTOM_DAYS";

const DAY_MS = 86_400_000;

/**
 * Computes the next due date for a recurring task, or null for one-time tasks.
 */
export function computeNextDueDate(
  fromDate: Date,
  recurrence: RecurrenceRule | string,
  customIntervalDays = 3
): Date | null {
  switch (recurrence) {
    case "ONCE":
      return null;
    case "DAILY":
      return new Date(fromDate.getTime() + DAY_MS);
    case "WEEKLY":
      return new Date(fromDate.getTime() + 7 * DAY_MS);
    case "BIWEEKLY":
      return new Date(fromDate.getTime() + 14 * DAY_MS);
    case "MONTHLY": {
      const next = new Date(fromDate.getTime());
      next.setUTCMonth(next.getUTCMonth() + 1);
      return next;
    }
    case "CUSTOM_DAYS": {
      const days = Math.max(1, Math.floor(customIntervalDays || 1));
      return new Date(fromDate.getTime() + days * DAY_MS);
    }
    default:
      return null;
  }
}
