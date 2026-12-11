import { createFileRoute } from "@tanstack/react-router";
import { RulesTable } from "../features/rules/components/RulesTable";

export const Route = createFileRoute("/rules")({
  component: RulesPage,
});

function RulesPage() {
  return (
    <section className="panel">
      <div className="panel-head">
        <h2>Rule catalog</h2>
      </div>
      <RulesTable />
    </section>
  );
}
