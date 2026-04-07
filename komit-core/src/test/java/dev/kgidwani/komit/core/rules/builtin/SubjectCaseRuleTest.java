package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class SubjectCaseRuleTest {
    private final SubjectCaseRule rule = new SubjectCaseRule();

    @Test void passesWhenSubjectMatchesCase() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, "lower-case");
        assertThat(rule.validate(commit("feat", null, "add feature"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenSubjectDoesNotMatchCase() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, "lower-case");
        assertThat(rule.validate(commit("feat", null, "Add Feature"), config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void passesWithNeverAndNonMatchingCase() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, List.of("sentence-case", "upper-case"));
        assertThat(rule.validate(commit("feat", null, "add feature"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void supportsStringValue() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, "sentence-case");
        assertThat(rule.validate(commit("feat", null, "Add feature"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("subject-case");
    }
}
