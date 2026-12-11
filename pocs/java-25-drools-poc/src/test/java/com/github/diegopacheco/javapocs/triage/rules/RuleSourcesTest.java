package com.github.diegopacheco.javapocs.triage.rules;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RuleSourcesTest {
    private static final String DRL = """
            package triage;

            rule "First"
                @description("one")
            when
                Patient( age > 1 )
            then
                assessment.alert(Alert.ISOLATION);
            end

            rule "Second"
            when
            then
            end
            """;

    @Test
    void startLineMatchesTheFileSoTheUiShowsTheRealLineNumbers() {
        Map<String, RuleSource> rules = RuleSources.parse("rules/x.drl", DRL);
        assertThat(rules.get("First").startLine()).isEqualTo(3);
        assertThat(rules.get("Second").startLine()).isEqualTo(11);
    }

    @Test
    void sourceRunsFromRuleLineToEndLineAndNothingElse() {
        RuleSource first = RuleSources.parse("rules/x.drl", DRL).get("First");
        assertThat(first.text()).startsWith("rule \"First\"").endsWith("end");
        assertThat(first.text().lines()).hasSize(7);
        assertThat(first.text()).doesNotContain("Second");
    }

    @Test
    void ruleWithoutEndFailsLoudInsteadOfShowingHalfARule() {
        assertThatThrownBy(() -> RuleSources.parse("rules/x.drl", "rule \"Broken\"\nwhen\n"))
                .isInstanceOf(RulesCompilationException.class)
                .hasMessageContaining("Broken");
    }
}
