package com.github.diegopacheco.rentalcar.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app")
public record AppProperties(String serviceName) {}
