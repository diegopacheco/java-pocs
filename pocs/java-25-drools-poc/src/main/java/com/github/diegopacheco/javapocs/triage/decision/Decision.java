package com.github.diegopacheco.javapocs.triage.decision;

import java.util.List;

public record Decision(
        Priority priority,
        CareArea careArea,
        List<String> reasons,
        List<Alert> alerts,
        List<String> firedRules,
        double engineMillis) {

    public int maxWaitMinutes() {
        return priority.maxWaitMinutes();
    }
}
