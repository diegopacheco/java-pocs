import { http } from "../../http";
import { array, object, string } from "../../parse";
import type { RuleInfo } from "./types";

export function parseRules(raw: unknown): readonly RuleInfo[] {
  return array(raw, "rules").map((r) => {
    const o = object(r, "rule");
    return { name: string(o, "name"), stage: string(o, "stage"), description: string(o, "description") };
  });
}

export const rulesApi = {
  list: () => http.get("/rules", parseRules),
};
