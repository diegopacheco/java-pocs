export const PRIORITIES = ["RED", "ORANGE", "YELLOW", "GREEN", "BLUE"] as const;
export type Priority = (typeof PRIORITIES)[number];

export const COMPLAINTS = [
  "CHEST_PAIN",
  "BREATHING",
  "STROKE_SYMPTOMS",
  "FEVER",
  "TRAUMA",
  "ABDOMINAL_PAIN",
  "MINOR_INJURY",
  "OTHER",
] as const;
export type Complaint = (typeof COMPLAINTS)[number];

export const CONSCIOUSNESS = ["ALERT", "VOICE", "PAIN", "UNRESPONSIVE"] as const;
export type Consciousness = (typeof CONSCIOUSNESS)[number];

export const CARE_AREAS = ["RESUSCITATION", "MAJORS", "MINORS", "PEDIATRICS", "FAST_TRACK"] as const;
export type CareArea = (typeof CARE_AREAS)[number];

export const ALERTS = ["CARDIAC_PATHWAY", "STROKE_PROTOCOL", "SEPSIS_SCREEN", "ISOLATION"] as const;
export type Alert = (typeof ALERTS)[number];

export type PatientInput = {
  readonly name: string;
  readonly age: number;
  readonly complaint: Complaint;
  readonly consciousness: Consciousness;
  readonly heartRate: number;
  readonly systolicBp: number;
  readonly respiratoryRate: number;
  readonly oxygenSaturation: number;
  readonly temperature: number;
  readonly painScore: number;
};

export type TriageDecision = {
  readonly id: string;
  readonly patientName: string;
  readonly age: number;
  readonly complaint: Complaint;
  readonly priority: Priority;
  readonly priorityLabel: string;
  readonly maxWaitMinutes: number;
  readonly careArea: CareArea;
  readonly reasons: readonly string[];
  readonly alerts: readonly Alert[];
  readonly firedRules: readonly string[];
  readonly engineMillis: number;
  readonly createdAt: string;
};

export type PriorityCounts = Readonly<Record<Priority, number>>;
