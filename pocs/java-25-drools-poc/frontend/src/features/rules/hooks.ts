import { useQuery } from "@tanstack/react-query";
import { rulesApi } from "./api";

export const ruleKeys = {
  all: ["rules"] as const,
};

export function useRules() {
  return useQuery({ queryKey: ruleKeys.all, queryFn: rulesApi.list, staleTime: Infinity });
}
