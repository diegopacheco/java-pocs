import type { Priority } from "../features/triage/types";

type PriorityBadgeProps = { readonly priority: Priority; readonly text: string };

export function PriorityBadge({ priority, text }: PriorityBadgeProps) {
  return <span className={`badge badge-${priority.toLowerCase()}`}>{text}</span>;
}
