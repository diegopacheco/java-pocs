import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { logger } from "../../logger";
import { triageApi } from "./api";
import type { PatientInput } from "./types";

export const triageKeys = {
  all: ["triage"] as const,
  history: () => [...triageKeys.all, "history"] as const,
  stats: () => [...triageKeys.all, "stats"] as const,
};

export function useHistory() {
  return useQuery({ queryKey: triageKeys.history(), queryFn: triageApi.history });
}

export function useStats() {
  return useQuery({ queryKey: triageKeys.stats(), queryFn: triageApi.stats });
}

export function useTriage() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (input: PatientInput) => triageApi.triage(input),
    onSuccess: (decision) => {
      logger.info("patient triaged", { decisionId: decision.id, priority: decision.priority });
      return queryClient.invalidateQueries({ queryKey: triageKeys.all });
    },
  });
}
