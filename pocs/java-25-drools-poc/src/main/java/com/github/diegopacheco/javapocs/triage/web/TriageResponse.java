package com.github.diegopacheco.javapocs.triage.web;

import com.github.diegopacheco.javapocs.triage.decision.Alert;
import com.github.diegopacheco.javapocs.triage.decision.CareArea;
import com.github.diegopacheco.javapocs.triage.decision.Priority;
import com.github.diegopacheco.javapocs.triage.decision.TriageDecision;
import com.github.diegopacheco.javapocs.triage.patient.Complaint;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TriageResponse(
        UUID id,
        String patientName,
        int age,
        Complaint complaint,
        Priority priority,
        String priorityLabel,
        int maxWaitMinutes,
        CareArea careArea,
        List<String> reasons,
        List<Alert> alerts,
        List<String> firedRules,
        double engineMillis,
        Instant createdAt) {

    public static TriageResponse from(TriageDecision d) {
        return new TriageResponse(d.id(), d.patientName(), d.age(), d.complaint(), d.priority(), d.priority().label(),
                d.maxWaitMinutes(), d.careArea(), d.reasons(), d.alerts(), d.firedRules(), d.engineMillis(), d.createdAt());
    }
}
