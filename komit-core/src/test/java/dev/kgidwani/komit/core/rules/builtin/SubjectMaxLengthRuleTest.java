package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class SubjectMaxLengthRuleTest {
    private final SubjectMaxLengthRule rule = new SubjectMaxLengthRule();

    @Test void passesWhenSubjectWithinLimit() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 50);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenSubjectExceedsLimit() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 5);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void passesAtExactLimit() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 15);
        assertThat(rule.validate(commit("feat", null, "add new feature"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void passesWithNever() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, 1);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("subject-max-length");
    }
}
