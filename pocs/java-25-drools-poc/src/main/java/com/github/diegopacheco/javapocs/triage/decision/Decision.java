package com.github.diegopacheco.javapocs.triage.decision;

import java.util.List;

public record Decision(
        Priority priority,
        CareArea careArea,
        List<String> reasons,
        List<Alert> alerts,
        List<String> firedRules) {

    public int maxWaitMinutes() {
        return priority.maxWaitMinutes();
    }
}
