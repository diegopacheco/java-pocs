package com.github.diegopacheco.javapocs.triage.service;

import com.github.diegopacheco.javapocs.triage.config.TriageProperties;
import com.github.diegopacheco.javapocs.triage.decision.DecisionStore;
import com.github.diegopacheco.javapocs.triage.decision.Priority;
import com.github.diegopacheco.javapocs.triage.decision.TriageDecision;
import com.github.diegopacheco.javapocs.triage.patient.Complaint;
import com.github.diegopacheco.javapocs.triage.patient.Consciousness;
import com.github.diegopacheco.javapocs.triage.patient.Patient;
import com.github.diegopacheco.javapocs.triage.rules.DroolsTriageEngine;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TriageServiceTest {
    private static final Instant NOW = Instant.parse("2026-12-10T10:00:00Z");
    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final FakeStore store = new FakeStore();
    private final TriageService service = new TriageService(new DroolsTriageEngine(), store,
            Clock.fixed(NOW, ZoneOffset.UTC), () -> ID, new TriageProperties(2));

    @Test
    void savesTheRulesDecisionWithClockTimeAndGeneratedId() {
        TriageDecision saved = service.triage(new Patient("Bob", 52, Complaint.CHEST_PAIN, Consciousness.ALERT,
                95, 130, 18, 97, 36.9, 6));
        assertThat(saved.id()).isEqualTo(ID);
        assertThat(saved.createdAt()).isEqualTo(NOW);
        assertThat(saved.priority()).isEqualTo(Priority.ORANGE);
        assertThat(saved.maxWaitMinutes()).isEqualTo(10);
        assertThat(store.saved).containsExactly(saved);
    }

    @Test
    void historyIsCappedByConfiguredLimitSoTheQueueStaysReadable() {
        for (int i = 0; i < 3; i++) {
            service.triage(new Patient("P" + i, 30, Complaint.MINOR_INJURY, Consciousness.ALERT, 80, 120, 16, 98, 36.8, 1));
        }
        assertThat(service.history()).hasSize(2);
    }

    @Test
    void countsCoverEveryPriorityEvenWhenZero() {
        service.triage(new Patient("Ann", 30, Complaint.MINOR_INJURY, Consciousness.ALERT, 80, 120, 16, 98, 36.8, 1));
        assertThat(service.countsByPriority()).hasSize(5).containsEntry(Priority.BLUE, 1L).containsEntry(Priority.RED, 0L);
    }

    private static final class FakeStore implements DecisionStore {
        private final List<TriageDecision> saved = new ArrayList<>();

        @Override
        public TriageDecision insert(TriageDecision decision) {
            saved.add(decision);
            return decision;
        }

        @Override
        public List<TriageDecision> latest(int limit) {
            return saved.stream().sorted(Comparator.comparing(TriageDecision::createdAt).reversed()).limit(limit).toList();
        }

        @Override
        public long countBy(Priority priority) {
            return saved.stream().filter(d -> d.priority() == priority).count();
        }
    }
}
