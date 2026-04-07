package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class ScopeCaseRuleTest {
    private final ScopeCaseRule rule = new ScopeCaseRule();

    @Test void passesWhenScopeMatchesCase() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, "lower-case");
        assertThat(rule.validate(commit("feat", "api", "desc"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenScopeDoesNotMatchCase() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, "lower-case");
        assertThat(rule.validate(commit("feat", "API", "desc"), config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void passesWhenScopeIsNull() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, "lower-case");
        assertThat(rule.validate(commit("feat"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("scope-case");
    }
}
