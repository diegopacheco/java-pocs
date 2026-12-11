package com.github.diegopacheco.javapocs.triage.logging;

public final class CorrelationId {
    public static final String HEADER = "X-Correlation-Id";
    public static final String KEY = "correlationId";
    public static final String PATH = "requestPath";

    private CorrelationId() {
    }
}
