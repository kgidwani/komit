package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class BodyMaxLineLengthRuleTest {
    private final BodyMaxLineLengthRule rule = new BodyMaxLineLengthRule();

    @Test void passesWhenNoBody() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 80);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void passesWhenBodyLinesWithinLimit() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 80);
        var c = commit("feat", null, "add feature", false, "Short body", List.of());
        assertThat(rule.validate(c, config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenBodyLineExceedsLimit() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 10);
        var c = commit("feat", null, "add feature", false, "This is a very long body line", List.of());
        assertThat(rule.validate(c, config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void passesWithNever() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, 1);
        var c = commit("feat", null, "add feature", false, "Long body", List.of());
        assertThat(rule.validate(c, config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("body-max-line-length");
    }
}
