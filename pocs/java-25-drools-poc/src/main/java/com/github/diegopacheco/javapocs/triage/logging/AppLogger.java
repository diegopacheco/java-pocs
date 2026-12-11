package com.github.diegopacheco.javapocs.triage.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.util.Map;

public final class AppLogger {
    private static final String SERVICE = "drools-triage";

    private final Logger log;

    private AppLogger(Class<?> owner) {
        this.log = LoggerFactory.getLogger(owner);
    }

    public static AppLogger of(Class<?> owner) {
        return new AppLogger(owner);
    }

    public void info(String event, Map<String, Object> fields) {
        log.atInfo().setMessage(event)
                .addKeyValue("service", SERVICE)
                .addKeyValue("correlationId", MDC.get(CorrelationId.KEY))
                .addKeyValue("requestPath", MDC.get(CorrelationId.PATH))
                .addKeyValue("fields", fields)
                .log();
    }

    public void error(String event, Throwable cause, Map<String, Object> fields) {
        log.atError().setMessage(event)
                .addKeyValue("service", SERVICE)
                .addKeyValue("correlationId", MDC.get(CorrelationId.KEY))
                .addKeyValue("requestPath", MDC.get(CorrelationId.PATH))
                .addKeyValue("fields", fields)
                .setCause(cause)
                .log();
    }
}
