package com.github.diegopacheco.javapocs.triage.rules;

import com.github.diegopacheco.javapocs.triage.decision.Alert;
import com.github.diegopacheco.javapocs.triage.decision.CareArea;
import com.github.diegopacheco.javapocs.triage.decision.Priority;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class Assessment {
    private Priority priority = Priority.BLUE;
    private CareArea careArea = CareArea.FAST_TRACK;
    private final List<String> reasons = new ArrayList<>();
    private final Set<Alert> alerts = new LinkedHashSet<>();

    public void escalate(Priority candidate, String reason) {
        if (candidate.moreUrgentThan(priority)) {
            priority = candidate;
        }
        reasons.add(reason);
    }

    public void alert(Alert alert) {
        alerts.add(alert);
    }

    public void routeTo(CareArea area) {
        careArea = area;
    }

    public Priority getPriority() {
        return priority;
    }

    CareArea careArea() {
        return careArea;
    }

    List<String> reasons() {
        return List.copyOf(reasons);
    }

    List<Alert> alerts() {
        return List.copyOf(alerts);
    }
}
