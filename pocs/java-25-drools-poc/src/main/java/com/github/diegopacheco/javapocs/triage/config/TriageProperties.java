package com.github.diegopacheco.javapocs.triage.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("triage")
public record TriageProperties(int historyLimit) {
}
