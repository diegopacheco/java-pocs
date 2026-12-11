package com.github.diegopacheco.javapocs.triage.rules;

import com.github.diegopacheco.javapocs.triage.decision.Decision;
import com.github.diegopacheco.javapocs.triage.patient.Patient;

import java.util.List;

public interface TriageEngine {
    Decision evaluate(Patient patient);

    List<RuleInfo> rules();
}
