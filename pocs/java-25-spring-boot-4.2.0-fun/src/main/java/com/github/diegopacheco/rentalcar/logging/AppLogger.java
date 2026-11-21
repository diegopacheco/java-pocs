package com.github.diegopacheco.rentalcar.logging;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.spi.LoggingEventBuilder;

public final class AppLogger {

    private static volatile String serviceName = "rental-car";

    private final Logger log;

    private AppLogger(Class<?> owner) {
        this.log = LoggerFactory.getLogger(owner);
    }

    public static AppLogger of(Class<?> owner) {
        return new AppLogger(owner);
    }

    static void serviceName(String name) {
        serviceName = name;
    }

    public void info(String event, Map<String, Object> fields) {
        withCommonFields(log.atInfo(), fields).setMessage(event).log();
    }

    public void warn(String event, Map<String, Object> fields) {
        withCommonFields(log.atWarn(), fields).setMessage(event).log();
    }

    public void error(String event, Throwable cause, Map<String, Object> fields) {
        withCommonFields(log.atError(), fields).setMessage(event).setCause(cause).log();
    }

    private static LoggingEventBuilder withCommonFields(LoggingEventBuilder builder, Map<String, Object> fields) {
        return builder.addKeyValue("service", serviceName)
                .addKeyValue(CorrelationId.KEY, MDC.get(CorrelationId.KEY))
                .addKeyValue(CorrelationId.PATH, MDC.get(CorrelationId.PATH))
                .addKeyValue(CorrelationId.USER, MDC.get(CorrelationId.USER))
                .addKeyValue("fields", fields);
    }
}
