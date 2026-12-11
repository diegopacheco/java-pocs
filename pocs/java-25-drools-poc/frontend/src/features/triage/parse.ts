import { array, number, object, oneOf, string, strings } from "../../parse";
import { ALERTS, CARE_AREAS, COMPLAINTS, PRIORITIES, type PriorityCounts, type TriageDecision } from "./types";

export function parseDecision(raw: unknown): TriageDecision {
  const o = object(raw, "decision");
  return {
    id: string(o, "id"),
    patientName: string(o, "patientName"),
    age: number(o, "age"),
    complaint: oneOf(COMPLAINTS, o.complaint, "complaint"),
    priority: oneOf(PRIORITIES, o.priority, "priority"),
    priorityLabel: string(o, "priorityLabel"),
    maxWaitMinutes: number(o, "maxWaitMinutes"),
    careArea: oneOf(CARE_AREAS, o.careArea, "careArea"),
    reasons: strings(o, "reasons"),
    alerts: array(o.alerts, "alerts").map((a) => oneOf(ALERTS, a, "alert")),
    firedRules: strings(o, "firedRules"),
    engineMillis: number(o, "engineMillis"),
    createdAt: string(o, "createdAt"),
  };
}

export function parseDecisions(raw: unknown): readonly TriageDecision[] {
  return array(raw, "decisions").map(parseDecision);
}

export function parseCounts(raw: unknown): PriorityCounts {
  const o = object(raw, "counts");
  return {
    RED: number(o, "RED"),
    ORANGE: number(o, "ORANGE"),
    YELLOW: number(o, "YELLOW"),
    GREEN: number(o, "GREEN"),
    BLUE: number(o, "BLUE"),
  };
}
