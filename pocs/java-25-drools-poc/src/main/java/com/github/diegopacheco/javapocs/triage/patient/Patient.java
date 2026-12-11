package com.github.diegopacheco.javapocs.triage.patient;

public record Patient(
        String name,
        int age,
        Complaint complaint,
        Consciousness consciousness,
        int heartRate,
        int systolicBp,
        int respiratoryRate,
        int oxygenSaturation,
        double temperature,
        int painScore) {
}
