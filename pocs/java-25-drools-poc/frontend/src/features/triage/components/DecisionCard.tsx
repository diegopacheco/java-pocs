import { PriorityBadge } from "../../../components/PriorityBadge";
import { label, waitLabel } from "../queue";
import type { TriageDecision } from "../types";

type DecisionCardProps = { readonly decision: TriageDecision | undefined; readonly pending: boolean };

export function DecisionCard({ decision, pending }: DecisionCardProps) {
  if (pending) {
    return (
      <aside className="panel decision" aria-busy="true">
        <span className="skeleton tall" />
        <span className="skeleton" />
        <span className="skeleton" />
        <span className="skeleton" />
      </aside>
    );
  }
  if (!decision) {
    return (
      <aside className="panel decision empty">
        <h2>Decision</h2>
        <p>No decision yet. Fill in the patient and press "Decide priority" to run the Drools rules.</p>
      </aside>
    );
  }
  return (
    <aside className={`panel decision tone-${decision.priority.toLowerCase()}`}>
      <div className="decision-head">
        <PriorityBadge priority={decision.priority} text={`${decision.priority} ${decision.priorityLabel}`} />
        <span className="patient">
          {decision.patientName}, {decision.age}
        </span>
      </div>
      <dl className="facts">
        <div>
          <dt>See a clinician within</dt>
          <dd>{waitLabel(decision.maxWaitMinutes)}</dd>
        </div>
        <div>
          <dt>Care area</dt>
          <dd>{label(decision.careArea)}</dd>
        </div>
      </dl>
      {decision.alerts.length > 0 && (
        <div className="alerts">
          {decision.alerts.map((a) => (
            <span key={a} className="alert-chip">
              {label(a)}
            </span>
          ))}
        </div>
      )}
      <h3>Why</h3>
      <ul className="reasons">
        {decision.reasons.map((r) => (
          <li key={r}>{r}</li>
        ))}
      </ul>
      <h3>Rules fired, in order ({decision.firedRules.length})</h3>
      <ol className="fired">
        {decision.firedRules.map((r) => (
          <li key={r}>{r}</li>
        ))}
      </ol>
    </aside>
  );
}
