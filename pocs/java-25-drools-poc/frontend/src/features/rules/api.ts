import { http } from "../../http";
import { array, number, object, string } from "../../parse";
import type { RuleInfo } from "./types";

export function parseRules(raw: unknown): readonly RuleInfo[] {
  return array(raw, "rules").map((r) => {
    const o = object(r, "rule");
    return {
      name: string(o, "name"),
      stage: string(o, "stage"),
      description: string(o, "description"),
      file: string(o, "file"),
      startLine: number(o, "startLine"),
      source: string(o, "source"),
    };
  });
}

export const rulesApi = {
  list: () => http.get("/rules", parseRules),
};
