import type { PatientInput } from "./types";

export type Preset = { readonly title: string; readonly patient: PatientInput };

export const EMPTY_PATIENT: PatientInput = {
  name: "",
  age: 30,
  complaint: "OTHER",
  consciousness: "ALERT",
  heartRate: 80,
  systolicBp: 120,
  respiratoryRate: 16,
  oxygenSaturation: 98,
  temperature: 36.8,
  painScore: 0,
};

export const PRESETS: readonly Preset[] = [
  {
    title: "Chest pain, 62",
    patient: { ...EMPTY_PATIENT, name: "Maria Silva", age: 62, complaint: "CHEST_PAIN", heartRate: 104, systolicBp: 135, respiratoryRate: 22, oxygenSaturation: 95, painScore: 7 },
  },
  {
    title: "Child with fever",
    patient: { ...EMPTY_PATIENT, name: "Leo Costa", age: 6, complaint: "FEVER", heartRate: 112, respiratoryRate: 22, temperature: 38.6, painScore: 3 },
  },
  {
    title: "Short of breath",
    patient: { ...EMPTY_PATIENT, name: "Joao Lima", age: 71, complaint: "BREATHING", heartRate: 118, systolicBp: 98, respiratoryRate: 32, oxygenSaturation: 86, temperature: 38.9, painScore: 4 },
  },
  {
    title: "Sprained ankle",
    patient: { ...EMPTY_PATIENT, name: "Ana Souza", age: 24, complaint: "MINOR_INJURY", painScore: 3 },
  },
];
