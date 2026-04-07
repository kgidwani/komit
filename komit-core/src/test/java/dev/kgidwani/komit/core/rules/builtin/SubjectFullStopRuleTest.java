package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class SubjectFullStopRuleTest {
    private final SubjectFullStopRule rule = new SubjectFullStopRule();

    @Test void passesWhenNoFullStopWithNever() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, ".");
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenFullStopPresentWithNever() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, ".");
        assertThat(rule.validate(commit("feat", null, "add feature."), config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void passesWhenFullStopPresentWithAlways() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, ".");
        assertThat(rule.validate(commit("feat", null, "add feature."), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void supportsCustomStopChar() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, "!");
        assertThat(rule.validate(commit("feat", null, "add feature!"), config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("subject-full-stop");
    }
}
