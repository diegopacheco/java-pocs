import { createFileRoute } from "@tanstack/react-router";
import { RuleSourceView } from "../features/rules/components/RuleSourceView";
import { RulesTable } from "../features/rules/components/RulesTable";
import { useRules } from "../features/rules/hooks";

type RulesSearch = { readonly rule?: string };

export const Route = createFileRoute("/rules")({
  validateSearch: (search: Record<string, unknown>): RulesSearch =>
    typeof search.rule === "string" ? { rule: search.rule } : {},
  component: RulesPage,
});

function RulesPage() {
  const { rule } = Route.useSearch();
  const navigate = Route.useNavigate();
  const { data } = useRules();
  const selected = data?.find((r) => r.name === rule);

  return (
    <div className="rules-layout">
      <section className="panel">
        <div className="panel-head">
          <h2>Rule catalog</h2>
        </div>
        <RulesTable selected={rule} onSelect={(name) => void navigate({ search: { rule: name } })} />
      </section>
      <RuleSourceView rule={selected} />
    </div>
  );
}
