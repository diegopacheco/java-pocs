package com.github.diegopacheco.javapocs.triage.web;

import com.github.diegopacheco.javapocs.triage.patient.Complaint;
import com.github.diegopacheco.javapocs.triage.patient.Consciousness;
import com.github.diegopacheco.javapocs.triage.patient.Patient;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TriageRequest(
        @NotBlank @Size(max = 120) String name,
        @Min(0) @Max(120) int age,
        @NotNull Complaint complaint,
        @NotNull Consciousness consciousness,
        @Min(20) @Max(250) int heartRate,
        @Min(40) @Max(260) int systolicBp,
        @Min(4) @Max(60) int respiratoryRate,
        @Min(50) @Max(100) int oxygenSaturation,
        @DecimalMin("30.0") @DecimalMax("43.0") double temperature,
        @Min(0) @Max(10) int painScore) {

    public Patient toPatient() {
        return new Patient(name.strip(), age, complaint, consciousness, heartRate, systolicBp, respiratoryRate,
                oxygenSaturation, temperature, painScore);
    }
}
