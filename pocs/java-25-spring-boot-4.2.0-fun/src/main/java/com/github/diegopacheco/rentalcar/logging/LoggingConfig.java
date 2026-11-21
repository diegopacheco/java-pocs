package com.github.diegopacheco.rentalcar.logging;

import com.github.diegopacheco.rentalcar.config.AppProperties;
import io.micrometer.context.ContextRegistry;
import io.micrometer.context.integration.Slf4jThreadLocalAccessor;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoggingConfig {

    public LoggingConfig(AppProperties properties) {
        AppLogger.serviceName(properties.serviceName());
        ContextRegistry.getInstance().registerThreadLocalAccessor(
                new Slf4jThreadLocalAccessor(CorrelationId.KEY, CorrelationId.PATH, CorrelationId.USER));
    }
}
