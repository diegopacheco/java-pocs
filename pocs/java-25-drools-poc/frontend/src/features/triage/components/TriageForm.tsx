import { useForm } from "@tanstack/react-form";
import { ApiError } from "../../../http";
import { useTriage } from "../hooks";
import { label } from "../queue";
import { EMPTY_PATIENT, PRESETS } from "../presets";
import { COMPLAINTS, CONSCIOUSNESS, type PatientInput } from "../types";
import { DecisionCard } from "./DecisionCard";

type NumericField = {
  [K in keyof PatientInput]: PatientInput[K] extends number ? K : never;
}[keyof PatientInput];

type NumericSpec = {
  readonly name: NumericField;
  readonly title: string;
  readonly unit: string;
  readonly min: number;
  readonly max: number;
  readonly step: number;
};

const VITALS: readonly NumericSpec[] = [
  { name: "heartRate", title: "Heart rate", unit: "bpm", min: 20, max: 250, step: 1 },
  { name: "systolicBp", title: "Systolic pressure", unit: "mmHg", min: 40, max: 260, step: 1 },
  { name: "respiratoryRate", title: "Respiratory rate", unit: "/min", min: 4, max: 60, step: 1 },
  { name: "oxygenSaturation", title: "Oxygen saturation", unit: "%", min: 50, max: 100, step: 1 },
  { name: "temperature", title: "Temperature", unit: "C", min: 30, max: 43, step: 0.1 },
  { name: "painScore", title: "Pain score", unit: "0 to 10", min: 0, max: 10, step: 1 },
];

export function TriageForm() {
  const triage = useTriage();
  const form = useForm({
    defaultValues: EMPTY_PATIENT,
    onSubmit: ({ value }) => triage.mutate(value),
  });
  const fieldErrors = triage.error instanceof ApiError ? triage.error.fields : {};

  return (
    <div className="triage-layout">
      <form
        className="panel"
        onSubmit={(e) => {
          e.preventDefault();
          void form.handleSubmit();
        }}
      >
        <div className="panel-head">
          <h2>New patient</h2>
          <div className="presets">
            <span>Fill with:</span>
            {PRESETS.map((p) => (
              <button key={p.title} type="button" className="chip-button" onClick={() => form.reset(p.patient)}>
                {p.title}
              </button>
            ))}
          </div>
        </div>

        <div className="grid two">
          <form.Field name="name">
            {(field) => (
              <label>
                Patient name
                <input value={field.state.value} onChange={(e) => field.handleChange(e.target.value)} required maxLength={120} />
                <small className="error">{fieldErrors.name}</small>
              </label>
            )}
          </form.Field>
          <form.Field name="age">
            {(field) => (
              <label>
                Age
                <input type="number" min={0} max={120} value={field.state.value} onChange={(e) => field.handleChange(e.target.valueAsNumber)} required />
                <small className="error">{fieldErrors.age}</small>
              </label>
            )}
          </form.Field>
          <form.Field name="complaint">
            {(field) => (
              <label>
                Main complaint
                <select
                  value={field.state.value}
                  onChange={(e) => {
                    const picked = COMPLAINTS.find((c) => c === e.target.value);
                    if (picked) field.handleChange(picked);
                  }}
                >
                  {COMPLAINTS.map((c) => (
                    <option key={c} value={c}>
                      {label(c)}
                    </option>
                  ))}
                </select>
              </label>
            )}
          </form.Field>
          <form.Field name="consciousness">
            {(field) => (
              <label>
                Responds to (AVPU)
                <select
                  value={field.state.value}
                  onChange={(e) => {
                    const picked = CONSCIOUSNESS.find((c) => c === e.target.value);
                    if (picked) field.handleChange(picked);
                  }}
                >
                  {CONSCIOUSNESS.map((c) => (
                    <option key={c} value={c}>
                      {label(c)}
                    </option>
                  ))}
                </select>
              </label>
            )}
          </form.Field>
        </div>

        <h3>Vital signs</h3>
        <div className="grid three">
          {VITALS.map((spec) => (
            <form.Field key={spec.name} name={spec.name}>
              {(field) => (
                <label>
                  {spec.title} <span className="unit">{spec.unit}</span>
                  <input
                    type="number"
                    min={spec.min}
                    max={spec.max}
                    step={spec.step}
                    value={field.state.value}
                    onChange={(e) => field.handleChange(e.target.valueAsNumber)}
                    required
                  />
                  <small className="error">{fieldErrors[spec.name]}</small>
                </label>
              )}
            </form.Field>
          ))}
        </div>

        <div className="actions">
          <button type="submit" className="primary" disabled={triage.isPending}>
            {triage.isPending ? "Running the rules..." : "Decide priority"}
          </button>
          {triage.error && <span className="error">{triage.error.message}</span>}
        </div>
      </form>

      <DecisionCard decision={triage.data} pending={triage.isPending} />
    </div>
  );
}
