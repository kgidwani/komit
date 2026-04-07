package dev.kgidwani.komit.core.config.compat;

import dev.kgidwani.komit.core.rules.Applicability;
import dev.kgidwani.komit.core.rules.RuleSeverity;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CommitlintAdapterTest {

    @Test void parsesArrayRuleWithSeverityApplicabilityValue() {
        var data = Map.<String, Object>of("rules", Map.of("type-enum", List.of(2, "always", List.of("feat", "fix"))));
        var config = CommitlintAdapter.parse(data);
        var rule = config.rules().get("type-enum");
        assertThat(rule.severity()).isEqualTo(RuleSeverity.ERROR);
        assertThat(rule.applicability()).isEqualTo(Applicability.ALWAYS);
        assertThat(rule.value()).isEqualTo(List.of("feat", "fix"));
    }

    @Test void parsesOffSeverity() {
        var rules = Map.<String, Object>of("type-empty", List.of(0, "always"));
        var result = CommitlintAdapter.parseRules(rules);
        assertThat(result.get("type-empty").severity()).isEqualTo(RuleSeverity.OFF);
    }

    @Test void parsesWarnSeverity() {
        var rules = Map.<String, Object>of("body-leading-blank", List.of(1, "always"));
        var result = CommitlintAdapter.parseRules(rules);
        assertThat(result.get("body-leading-blank").severity()).isEqualTo(RuleSeverity.WARN);
    }

    @Test void parsesNeverApplicability() {
        var rules = Map.<String, Object>of("type-empty", List.of(2, "never"));
        var result = CommitlintAdapter.parseRules(rules);
        assertThat(result.get("type-empty").applicability()).isEqualTo(Applicability.NEVER);
    }

    @Test void parsesExtendsSingleString() {
        var data = Map.<String, Object>of("extends", "@commitlint/config-conventional");
        var config = CommitlintAdapter.parse(data);
        assertThat(config.extends_()).containsExactly("conventional");
    }

    @Test void parsesExtendsList() {
        var data = Map.<String, Object>of("extends", List.of("@commitlint/config-conventional"));
        var config = CommitlintAdapter.parse(data);
        assertThat(config.extends_()).containsExactly("conventional");
    }

    @Test void handlesEmptyRules() {
        var data = Map.<String, Object>of();
        var config = CommitlintAdapter.parse(data);
        assertThat(config.rules()).isEmpty();
    }
}
