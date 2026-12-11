import { createFileRoute } from "@tanstack/react-router";
import { QueueTable } from "../features/triage/components/QueueTable";
import { StatsBar } from "../features/triage/components/StatsBar";

export const Route = createFileRoute("/queue")({
  component: QueuePage,
});

function QueuePage() {
  return (
    <section className="panel">
      <div className="panel-head">
        <h2>Waiting queue</h2>
        <span className="muted">Most urgent first, then by arrival time</span>
      </div>
      <StatsBar />
      <QueueTable />
    </section>
  );
}
