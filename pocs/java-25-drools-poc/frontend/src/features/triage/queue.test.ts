import { describe, expect, test } from "bun:test";
import { label, millisLabel, toQueue, waitLabel } from "./queue";
import type { Priority, TriageDecision } from "./types";

function decision(id: string, priority: Priority, createdAt: string): TriageDecision {
  return {
    id,
    patientName: id,
    age: 40,
    complaint: "OTHER",
    priority,
    priorityLabel: priority,
    maxWaitMinutes: 0,
    careArea: "MAJORS",
    reasons: [],
    alerts: [],
    firedRules: [],
    engineMillis: 1.5,
    createdAt,
  };
}

describe("waiting queue order", () => {
  test("a red patient who arrived last is still seen first", () => {
    const queue = toQueue([
      decision("blue", "BLUE", "2026-12-10T08:00:00Z"),
      decision("green", "GREEN", "2026-12-10T08:05:00Z"),
      decision("red", "RED", "2026-12-10T09:00:00Z"),
    ]);
    expect(queue.map((d) => d.id)).toEqual(["red", "green", "blue"]);
  });

  test("patients with the same priority are seen in arrival order", () => {
    const queue = toQueue([
      decision("late", "YELLOW", "2026-12-10T09:30:00Z"),
      decision("early", "YELLOW", "2026-12-10T09:00:00Z"),
    ]);
    expect(queue.map((d) => d.id)).toEqual(["early", "late"]);
  });

  test("ordering does not mutate the server data held by the query cache", () => {
    const input = [decision("b", "BLUE", "2026-12-10T08:00:00Z"), decision("r", "RED", "2026-12-10T08:01:00Z")];
    toQueue(input);
    expect(input.map((d) => d.id)).toEqual(["b", "r"]);
  });
});

describe("labels", () => {
  test("enum names become readable words", () => {
    expect(label("FAST_TRACK")).toBe("Fast track");
    expect(label("CARDIAC_PATHWAY")).toBe("Cardiac pathway");
  });

  test("a zero minute wait reads as Now so red patients stand out", () => {
    expect(waitLabel(0)).toBe("Now");
    expect(waitLabel(10)).toBe("10 min");
    expect(waitLabel(240)).toBe("4 h");
  });

  test("drools time shows two decimals so sub millisecond runs are not shown as 0", () => {
    expect(millisLabel(0.4219)).toBe("0.42 ms");
    expect(millisLabel(12)).toBe("12.00 ms");
  });
});
