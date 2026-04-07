package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class ScopeEnumRuleTest {
    private final ScopeEnumRule rule = new ScopeEnumRule();

    @Test void passesWhenScopeInAllowedList() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, List.of("api", "core"));
        assertThat(rule.validate(commit("feat", "api", "desc"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenScopeNotInAllowedList() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, List.of("api", "core"));
        assertThat(rule.validate(commit("feat", "ui", "desc"), config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void passesWhenScopeIsNull() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, List.of("api"));
        assertThat(rule.validate(commit("feat"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void passesWhenNullValue() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("scope-enum");
    }
}
