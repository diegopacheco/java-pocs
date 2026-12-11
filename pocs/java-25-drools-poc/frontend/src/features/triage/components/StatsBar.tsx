import { PRIORITIES } from "../types";
import { useStats } from "../hooks";
import { label } from "../queue";

const LABELS = { RED: "Immediate", ORANGE: "Very urgent", YELLOW: "Urgent", GREEN: "Standard", BLUE: "Non urgent" } as const;

export function StatsBar() {
  const { data } = useStats();
  return (
    <div className="stats">
      {PRIORITIES.map((p) => (
        <div key={p} className={`stat stat-${p.toLowerCase()}`}>
          <span className="stat-value">{data ? data[p] : <span className="skeleton small" />}</span>
          <span className="stat-label">
            {label(p)} : {LABELS[p]}
          </span>
        </div>
      ))}
    </div>
  );
}
