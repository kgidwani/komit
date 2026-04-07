package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class HeaderMaxLengthRuleTest {
    private final HeaderMaxLengthRule rule = new HeaderMaxLengthRule();

    @Test void passesWhenHeaderWithinLimit() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 100);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenHeaderExceedsLimit() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 10);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void passesWithNever() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, 1);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void includesScopeInLength() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 20);
        var c = commit("feat", "very-long-scope", "add feature");
        assertThat(rule.validate(c, config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("header-max-length");
    }
}
