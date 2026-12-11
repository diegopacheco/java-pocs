package com.github.diegopacheco.javapocs.triage.decision;

import java.util.List;

public interface DecisionStore {
    TriageDecision insert(TriageDecision decision);

    List<TriageDecision> latest(int limit);

    long countBy(Priority priority);
}
