package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class TypeCaseRuleTest {
    private final TypeCaseRule rule = new TypeCaseRule();

    @Test void passesWhenTypeMatchesCase() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, "lower-case");
        assertThat(rule.validate(commit("feat"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenTypeDoesNotMatchCase() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, "upper-case");
        assertThat(rule.validate(commit("feat"), config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void passesWhenTypeDoesNotMatchCaseWithNever() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, "upper-case");
        assertThat(rule.validate(commit("feat"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void passesWhenNullValue() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("type-case");
    }
}
