import { http } from "../../http";
import { parseCounts, parseDecision, parseDecisions } from "./parse";
import type { PatientInput } from "./types";

export const triageApi = {
  triage: (input: PatientInput) => http.post("/triage", input, parseDecision),
  history: () => http.get("/triage", parseDecisions),
  stats: () => http.get("/triage/stats", parseCounts),
};
