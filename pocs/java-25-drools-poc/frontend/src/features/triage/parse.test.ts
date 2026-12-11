import { describe, expect, test } from "bun:test";
import { ApiError } from "../../http";
import { parseCounts, parseDecision } from "./parse";

const valid = {
  id: "1",
  patientName: "Maria",
  age: 62,
  complaint: "CHEST_PAIN",
  priority: "ORANGE",
  priorityLabel: "Very urgent",
  maxWaitMinutes: 10,
  careArea: "MAJORS",
  reasons: ["Chest pain at age 62 needs an ECG within 10 minutes"],
  alerts: ["CARDIAC_PATHWAY"],
  firedRules: ["Cardiac chest pain", "Route to majors"],
  engineMillis: 0.84,
  createdAt: "2026-12-10T10:00:00Z",
};

describe("decision parser", () => {
  test("accepts a decision the backend sends", () => {
    expect(parseDecision(valid).priority).toBe("ORANGE");
  });

  test("rejects a priority the UI does not know, so no patient shows an unknown colour", () => {
    expect(() => parseDecision({ ...valid, priority: "PURPLE" })).toThrow(ApiError);
  });

  test("rejects an unknown alert instead of dropping it silently", () => {
    expect(() => parseDecision({ ...valid, alerts: ["FIRE"] })).toThrow(ApiError);
  });

  test("rejects a decision without the drools time", () => {
    const { engineMillis: _, ...missing } = valid;
    expect(() => parseDecision(missing)).toThrow(ApiError);
  });

  test("rejects a missing field", () => {
    const { careArea: _, ...missing } = valid;
    expect(() => parseDecision(missing)).toThrow(ApiError);
  });

  test("counts need every priority so the stats bar never shows a blank tile", () => {
    expect(parseCounts({ RED: 1, ORANGE: 0, YELLOW: 2, GREEN: 0, BLUE: 3 }).BLUE).toBe(3);
    expect(() => parseCounts({ RED: 1 })).toThrow(ApiError);
  });
});
