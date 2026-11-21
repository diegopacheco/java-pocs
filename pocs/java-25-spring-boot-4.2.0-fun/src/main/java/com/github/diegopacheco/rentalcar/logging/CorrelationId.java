package com.github.diegopacheco.rentalcar.logging;

public final class CorrelationId {

    public static final String HEADER = "X-Correlation-Id";
    public static final String KEY = "correlationId";
    public static final String PATH = "requestPath";
    public static final String USER = "userId";

    private CorrelationId() {}
}
