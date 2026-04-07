package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class SubjectMinLengthRuleTest {
    private final SubjectMinLengthRule rule = new SubjectMinLengthRule();

    @Test void passesWhenSubjectMeetsMinLength() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 5);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenSubjectBelowMinLength() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 100);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void passesAtExactMinLength() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 15);
        assertThat(rule.validate(commit("feat", null, "add new feature"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void passesWithNever() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, 1000);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("subject-min-length");
    }
}
