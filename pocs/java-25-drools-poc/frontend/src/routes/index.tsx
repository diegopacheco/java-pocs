import { createFileRoute } from "@tanstack/react-router";
import { TriageForm } from "../features/triage/components/TriageForm";

export const Route = createFileRoute("/")({
  component: TriagePage,
});

function TriagePage() {
  return <TriageForm />;
}
