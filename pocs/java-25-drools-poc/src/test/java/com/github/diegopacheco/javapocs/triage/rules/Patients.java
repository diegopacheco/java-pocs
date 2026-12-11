package com.github.diegopacheco.javapocs.triage.rules;

import com.github.diegopacheco.javapocs.triage.patient.Complaint;
import com.github.diegopacheco.javapocs.triage.patient.Consciousness;
import com.github.diegopacheco.javapocs.triage.patient.Patient;

final class Patients {
    private Patients() {
    }

    static Patient stable(int age, Complaint complaint) {
        return new Patient("Ana", age, complaint, Consciousness.ALERT, 80, 120, 16, 98, 36.8, 2);
    }

    static Patient withOxygen(Patient p, int oxygen) {
        return new Patient(p.name(), p.age(), p.complaint(), p.consciousness(), p.heartRate(), p.systolicBp(),
                p.respiratoryRate(), oxygen, p.temperature(), p.painScore());
    }

    static Patient withVitals(Patient p, int heartRate, int respiratoryRate, double temperature) {
        return new Patient(p.name(), p.age(), p.complaint(), p.consciousness(), heartRate, p.systolicBp(),
                respiratoryRate, p.oxygenSaturation(), temperature, p.painScore());
    }

    static Patient withPain(Patient p, int pain) {
        return new Patient(p.name(), p.age(), p.complaint(), p.consciousness(), p.heartRate(), p.systolicBp(),
                p.respiratoryRate(), p.oxygenSaturation(), p.temperature(), pain);
    }

    static Patient withConsciousness(Patient p, Consciousness c) {
        return new Patient(p.name(), p.age(), p.complaint(), c, p.heartRate(), p.systolicBp(),
                p.respiratoryRate(), p.oxygenSaturation(), p.temperature(), p.painScore());
    }
}
