package com.github.diegopacheco.rentalcar.logging;

import io.micrometer.context.integration.Slf4jThreadLocalAccessor;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter implements WebFilter {

    private static final String ANONYMOUS = "anonymous";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String id = Optional.ofNullable(exchange.getRequest().getHeaders().getFirst(CorrelationId.HEADER))
                .filter(value -> !value.isBlank())
                .orElseGet(() -> UUID.randomUUID().toString());
        exchange.getResponse().getHeaders().set(CorrelationId.HEADER, id);
        Map<String, String> mdc = Map.of(
                CorrelationId.KEY, id,
                CorrelationId.PATH, exchange.getRequest().getPath().value(),
                CorrelationId.USER, ANONYMOUS);
        return chain.filter(exchange).contextWrite(context -> context.put(Slf4jThreadLocalAccessor.KEY, mdc));
    }
}
