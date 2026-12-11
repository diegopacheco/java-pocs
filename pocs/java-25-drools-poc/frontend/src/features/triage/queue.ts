import { PRIORITIES, type TriageDecision } from "./types";

function rank(d: TriageDecision): number {
  return PRIORITIES.indexOf(d.priority);
}

export function toQueue(decisions: readonly TriageDecision[]): readonly TriageDecision[] {
  return [...decisions].sort((a, b) => rank(a) - rank(b) || a.createdAt.localeCompare(b.createdAt));
}

export function label(value: string): string {
  const words = value.toLowerCase().split("_").join(" ");
  return words.charAt(0).toUpperCase() + words.slice(1);
}

export function millisLabel(ms: number): string {
  return `${ms.toFixed(2)} ms`;
}

export function waitLabel(minutes: number): string {
  if (minutes === 0) return "Now";
  if (minutes < 60) return `${minutes} min`;
  return `${minutes / 60} h`;
}
