package com.github.diegopacheco.javapocs.triage.service;

import com.github.diegopacheco.javapocs.triage.config.TriageProperties;
import com.github.diegopacheco.javapocs.triage.decision.Decision;
import com.github.diegopacheco.javapocs.triage.decision.DecisionStore;
import com.github.diegopacheco.javapocs.triage.decision.Priority;
import com.github.diegopacheco.javapocs.triage.decision.TriageDecision;
import com.github.diegopacheco.javapocs.triage.logging.AppLogger;
import com.github.diegopacheco.javapocs.triage.patient.Patient;
import com.github.diegopacheco.javapocs.triage.rules.RuleInfo;
import com.github.diegopacheco.javapocs.triage.rules.TriageEngine;
import org.springframework.stereotype.Service;
import org.springframework.util.IdGenerator;

import java.time.Clock;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TriageService {
    private static final AppLogger log = AppLogger.of(TriageService.class);

    private final TriageEngine engine;
    private final DecisionStore store;
    private final Clock clock;
    private final IdGenerator ids;
    private final TriageProperties properties;

    public TriageService(TriageEngine engine, DecisionStore store, Clock clock, IdGenerator ids, TriageProperties properties) {
        this.engine = engine;
        this.store = store;
        this.clock = clock;
        this.ids = ids;
        this.properties = properties;
    }

    public TriageDecision triage(Patient patient) {
        Decision decision = engine.evaluate(patient);
        TriageDecision saved = store.insert(new TriageDecision(ids.generateId(), patient.name(), patient.age(),
                patient.complaint(), decision.priority(), decision.maxWaitMinutes(), decision.careArea(),
                decision.reasons(), decision.alerts(), decision.firedRules(), decision.engineMillis(), clock.instant()));
        log.info("patient triaged", Map.of("decisionId", saved.id(), "priority", saved.priority(),
                "careArea", saved.careArea(), "firedRules", saved.firedRules().size(), "engineMillis", saved.engineMillis()));
        return saved;
    }

    public List<TriageDecision> history() {
        return store.latest(properties.historyLimit());
    }

    public Map<Priority, Long> countsByPriority() {
        Map<Priority, Long> counts = new LinkedHashMap<>();
        Arrays.stream(Priority.values()).forEach(p -> counts.put(p, store.countBy(p)));
        return Map.copyOf(counts);
    }

    public List<RuleInfo> rules() {
        return engine.rules();
    }
}
