package com.github.diegopacheco.javapocs.triage.decision;

public enum Priority {
    RED("Immediate", 0),
    ORANGE("Very urgent", 10),
    YELLOW("Urgent", 60),
    GREEN("Standard", 120),
    BLUE("Non urgent", 240);

    private final String label;
    private final int maxWaitMinutes;

    Priority(String label, int maxWaitMinutes) {
        this.label = label;
        this.maxWaitMinutes = maxWaitMinutes;
    }

    public String label() {
        return label;
    }

    public int maxWaitMinutes() {
        return maxWaitMinutes;
    }

    public boolean moreUrgentThan(Priority other) {
        return ordinal() < other.ordinal();
    }
}
