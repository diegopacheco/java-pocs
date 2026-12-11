package com.github.diegopacheco.javapocs.triage.decision;

import com.github.diegopacheco.javapocs.triage.patient.Complaint;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Table("triage_decisions")
public record TriageDecision(
        @Id UUID id,
        String patientName,
        int age,
        Complaint complaint,
        Priority priority,
        int maxWaitMinutes,
        CareArea careArea,
        List<String> reasons,
        List<Alert> alerts,
        List<String> firedRules,
        double engineMillis,
        Instant createdAt) {
}
