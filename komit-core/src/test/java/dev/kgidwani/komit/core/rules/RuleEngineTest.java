package dev.kgidwani.komit.core.rules;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class RuleEngineTest {

    @Test
    void shouldSkipRulesWithNoConfigEntry() {
        var engine = RuleEngine.withBuiltinRules();
        var results = engine.validate(commit(), Map.of());
        assertThat(results).isEmpty();
    }

    @Test
    void shouldSkipRulesWithOffSeverity() {
        var engine = RuleEngine.withBuiltinRules();
        var configs = Map.of("type-empty", new RuleConfig(RuleSeverity.OFF, Applicability.NEVER));
        var results = engine.validate(commit(), configs);
        assertThat(results).isEmpty();
    }

    @Test
    void shouldRunConfiguredRulesAndReturnResults() {
        var engine = RuleEngine.withBuiltinRules();
        var configs = Map.of(
                "type-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER),
                "subject-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER)
        );
        var results = engine.validate(commit(), configs);
        assertThat(results).hasSize(2);
        assertThat(results).allMatch(r -> r instanceof RuleResult.Pass);
    }

    @Test
    void shouldReturnViolationsForFailingRules() {
        var engine = RuleEngine.withBuiltinRules();
        var configs = Map.of(
                "type-enum", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS,
                        List.of("fix", "docs"))
        );
        var results = engine.validate(commit("feat"), configs);
        assertThat(results).hasSize(1);
        assertThat(results.get(0)).isInstanceOf(RuleResult.Violation.class);
    }

    @Test
    void shouldHandleMixOfPassAndFail() {
        var engine = RuleEngine.withBuiltinRules();
        var configs = Map.of(
                "type-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER),
                "header-max-length", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 10)
        );
        var commit = commit("feat", null, "a very long description", false, null, List.of());
        var results = engine.validate(commit, configs);
        assertThat(results).hasSize(2);
        var passes = results.stream().filter(RuleResult.Pass.class::isInstance).toList();
        var violations = results.stream().filter(RuleResult.Violation.class::isInstance).toList();
        assertThat(passes).hasSize(1);
        assertThat(violations).hasSize(1);
    }

    @Test
    void withBuiltinRulesShouldIncludeAll15Rules() {
        var engine = RuleEngine.withBuiltinRules();
        var allConfigs = Map.ofEntries(
                Map.entry("type-enum", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, List.of("feat"))),
                Map.entry("type-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER)),
                Map.entry("type-case", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, "lower-case")),
                Map.entry("scope-enum", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, List.of("api"))),
                Map.entry("scope-case", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, "lower-case")),
                Map.entry("subject-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER)),
                Map.entry("subject-case", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, List.of("sentence-case"))),
                Map.entry("subject-max-length", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 200)),
                Map.entry("subject-min-length", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 1)),
                Map.entry("subject-full-stop", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, ".")),
                Map.entry("header-max-length", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 200)),
                Map.entry("header-trim", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS)),
                Map.entry("body-leading-blank", new RuleConfig(RuleSeverity.WARN, Applicability.ALWAYS)),
                Map.entry("body-max-line-length", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 200)),
                Map.entry("footer-leading-blank", new RuleConfig(RuleSeverity.WARN, Applicability.ALWAYS))
        );
        var results = engine.validate(commit("feat", "api", "add feature"), allConfigs);
        assertThat(results).hasSize(15);
    }
}
