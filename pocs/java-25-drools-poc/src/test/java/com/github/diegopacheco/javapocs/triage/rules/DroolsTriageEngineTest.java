package com.github.diegopacheco.javapocs.triage.rules;

import com.github.diegopacheco.javapocs.triage.decision.Alert;
import com.github.diegopacheco.javapocs.triage.decision.CareArea;
import com.github.diegopacheco.javapocs.triage.decision.Decision;
import com.github.diegopacheco.javapocs.triage.decision.Priority;
import com.github.diegopacheco.javapocs.triage.patient.Complaint;
import com.github.diegopacheco.javapocs.triage.patient.Consciousness;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.github.diegopacheco.javapocs.triage.rules.Patients.stable;
import static com.github.diegopacheco.javapocs.triage.rules.Patients.withConsciousness;
import static com.github.diegopacheco.javapocs.triage.rules.Patients.withOxygen;
import static com.github.diegopacheco.javapocs.triage.rules.Patients.withPain;
import static com.github.diegopacheco.javapocs.triage.rules.Patients.withVitals;
import static org.assertj.core.api.Assertions.assertThat;

class DroolsTriageEngineTest {
    private static final TriageEngine engine = new DroolsTriageEngine();

    @Test
    void minorInjuryWithLowPainIsNonUrgentFastTrackSoNursesFreeDoctors() {
        Decision d = engine.evaluate(stable(30, Complaint.MINOR_INJURY));
        assertThat(d.priority()).isEqualTo(Priority.BLUE);
        assertThat(d.careArea()).isEqualTo(CareArea.FAST_TRACK);
        assertThat(d.maxWaitMinutes()).isEqualTo(240);
        assertThat(d.firedRules()).containsExactly("Minor injury", "Route to fast track");
    }

    @Test
    void anyOtherComplaintNeedsADoctorEvenWithNormalVitals() {
        Decision d = engine.evaluate(stable(40, Complaint.ABDOMINAL_PAIN));
        assertThat(d.priority()).isEqualTo(Priority.GREEN);
        assertThat(d.careArea()).isEqualTo(CareArea.MINORS);
    }

    @Test
    void oxygenBelow90IsImmediateBecauseTheBrainIsAtRisk() {
        Decision d = engine.evaluate(withOxygen(stable(50, Complaint.BREATHING), 88));
        assertThat(d.priority()).isEqualTo(Priority.RED);
        assertThat(d.careArea()).isEqualTo(CareArea.RESUSCITATION);
        assertThat(d.maxWaitMinutes()).isZero();
        assertThat(d.firedRules()).contains("Critical hypoxia");
    }

    @Test
    void oxygenAt90IsUrgentNotImmediateSoTheBoundaryIsInclusive() {
        Decision at90 = engine.evaluate(withOxygen(stable(50, Complaint.BREATHING), 90));
        Decision at94 = engine.evaluate(withOxygen(stable(50, Complaint.BREATHING), 94));
        assertThat(at90.priority()).isEqualTo(Priority.YELLOW);
        assertThat(at90.firedRules()).contains("Low oxygen").doesNotContain("Critical hypoxia");
        assertThat(at94.priority()).isEqualTo(Priority.GREEN);
        assertThat(at94.firedRules()).doesNotContain("Low oxygen");
    }

    @Test
    void mostUrgentRuleWinsButEveryReasonIsKeptForTheClinician() {
        Decision d = engine.evaluate(withPain(withOxygen(stable(60, Complaint.CHEST_PAIN), 85), 9));
        assertThat(d.priority()).isEqualTo(Priority.RED);
        assertThat(d.firedRules()).contains("Critical hypoxia", "Cardiac chest pain", "Severe pain", "Standard assessment");
        assertThat(d.reasons()).hasSizeGreaterThanOrEqualTo(4);
        assertThat(d.alerts()).containsExactly(Alert.CARDIAC_PATHWAY);
    }

    @Test
    void lowerPriorityRuleNeverDowngradesAHigherOne() {
        Decision d = engine.evaluate(withPain(stable(40, Complaint.MINOR_INJURY), 9));
        assertThat(d.priority()).isEqualTo(Priority.ORANGE);
        assertThat(d.firedRules()).doesNotContain("Minor injury");
    }

    @Test
    void chestPainInAdultStartsCardiacPathwayAndGoesToMajors() {
        Decision d = engine.evaluate(stable(55, Complaint.CHEST_PAIN));
        assertThat(d.priority()).isEqualTo(Priority.ORANGE);
        assertThat(d.alerts()).containsExactly(Alert.CARDIAC_PATHWAY);
        assertThat(d.careArea()).isEqualTo(CareArea.MAJORS);
    }

    @Test
    void chestPainInYoungPatientDoesNotStartCardiacPathway() {
        Decision d = engine.evaluate(stable(20, Complaint.CHEST_PAIN));
        assertThat(d.priority()).isEqualTo(Priority.GREEN);
        assertThat(d.alerts()).isEmpty();
    }

    @Test
    void strokeSymptomsStartStrokeProtocol() {
        Decision d = engine.evaluate(stable(70, Complaint.STROKE_SYMPTOMS));
        assertThat(d.priority()).isEqualTo(Priority.ORANGE);
        assertThat(d.alerts()).containsExactly(Alert.STROKE_PROTOCOL);
    }

    @Test
    void feverWithFastPulseAndBreathingTriggersSepsisScreen() {
        Decision d = engine.evaluate(withVitals(stable(45, Complaint.FEVER), 110, 24, 39.0));
        assertThat(d.priority()).isEqualTo(Priority.ORANGE);
        assertThat(d.alerts()).containsExactly(Alert.SEPSIS_SCREEN);
    }

    @Test
    void feverAloneIsOnlyUrgent() {
        Decision d = engine.evaluate(withVitals(stable(45, Complaint.FEVER), 85, 16, 38.5));
        assertThat(d.priority()).isEqualTo(Priority.YELLOW);
        assertThat(d.alerts()).isEmpty();
    }

    @Test
    void breathingComplaintWithFeverNeedsIsolation() {
        Decision d = engine.evaluate(withVitals(stable(35, Complaint.BREATHING), 85, 18, 38.2));
        assertThat(d.alerts()).containsExactly(Alert.ISOLATION);
    }

    @Test
    void childWithFeverGoesToPediatricsNotMajors() {
        Decision d = engine.evaluate(withVitals(stable(6, Complaint.FEVER), 100, 18, 38.4));
        assertThat(d.priority()).isEqualTo(Priority.YELLOW);
        assertThat(d.careArea()).isEqualTo(CareArea.PEDIATRICS);
    }

    @Test
    void babyWithFeverIsVeryUrgent() {
        Decision d = engine.evaluate(withVitals(stable(0, Complaint.FEVER), 140, 30, 38.1));
        assertThat(d.priority()).isEqualTo(Priority.RED);
        Decision calm = engine.evaluate(withVitals(stable(0, Complaint.FEVER), 120, 25, 38.1));
        assertThat(calm.priority()).isEqualTo(Priority.ORANGE);
        assertThat(calm.firedRules()).contains("Infant fever");
        assertThat(calm.careArea()).isEqualTo(CareArea.PEDIATRICS);
    }

    @Test
    void unresponsiveChildStillGoesToResuscitation() {
        Decision d = engine.evaluate(withConsciousness(stable(8, Complaint.TRAUMA), Consciousness.UNRESPONSIVE));
        assertThat(d.priority()).isEqualTo(Priority.RED);
        assertThat(d.careArea()).isEqualTo(CareArea.RESUSCITATION);
    }

    @Test
    void elderlyTraumaIsUrgent() {
        assertThat(engine.evaluate(stable(80, Complaint.TRAUMA)).priority()).isEqualTo(Priority.YELLOW);
        assertThat(engine.evaluate(stable(40, Complaint.TRAUMA)).priority()).isEqualTo(Priority.GREEN);
    }

    @Test
    void exactlyOneRoutingRuleFiresForEveryPatient() {
        List<Decision> decisions = List.of(
                engine.evaluate(stable(30, Complaint.MINOR_INJURY)),
                engine.evaluate(stable(10, Complaint.MINOR_INJURY)),
                engine.evaluate(withOxygen(stable(10, Complaint.BREATHING), 80)),
                engine.evaluate(stable(55, Complaint.CHEST_PAIN)));
        decisions.forEach(d -> assertThat(d.firedRules().stream().filter(r -> r.startsWith("Route to")).count()).isEqualTo(1));
    }

    @Test
    void catalogListsEveryRuleWithItsDescription() {
        List<RuleInfo> rules = engine.rules();
        assertThat(rules).hasSize(22);
        assertThat(rules).allSatisfy(r -> assertThat(r.description()).isNotBlank().doesNotStartWith("\""));
        assertThat(rules.getFirst().stage()).isEqualTo("triage");
    }

    @Test
    void everyRuleInTheKieBaseShowsItsOwnSourceFromTheDrlFile() {
        assertThat(engine.rules()).allSatisfy(r -> {
            assertThat(r.source()).startsWith("rule \"" + r.name() + "\"").endsWith("end");
            assertThat(r.file()).isEqualTo("rules/" + r.stage() + ".drl");
            assertThat(r.startLine()).isPositive();
        });
    }

    @Test
    void decisionReportsHowLongDroolsTook() {
        Decision d = engine.evaluate(stable(30, Complaint.MINOR_INJURY));
        assertThat(d.engineMillis()).isPositive().isLessThan(5_000);
    }
}
