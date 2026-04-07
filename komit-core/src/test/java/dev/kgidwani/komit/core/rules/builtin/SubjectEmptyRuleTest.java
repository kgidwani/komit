package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class SubjectEmptyRuleTest {
    private final SubjectEmptyRule rule = new SubjectEmptyRule();

    @Test void passesWhenSubjectNotEmptyWithNever() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenSubjectNotEmptyWithAlways() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void passesWhenSubjectEmptyWithAlways() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS);
        var c = commit("feat", null, " ", false, null, List.of(), "feat:  ");
        assertThat(rule.validate(c, config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("subject-empty");
    }
}
