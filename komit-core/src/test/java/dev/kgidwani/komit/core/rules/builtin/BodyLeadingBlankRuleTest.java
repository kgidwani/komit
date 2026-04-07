package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class BodyLeadingBlankRuleTest {
    private final BodyLeadingBlankRule rule = new BodyLeadingBlankRule();

    @Test void passesWhenNoBody() {
        var config = new RuleConfig(RuleSeverity.WARN, Applicability.ALWAYS);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void passesWhenBlankLinePresent() {
        var config = new RuleConfig(RuleSeverity.WARN, Applicability.ALWAYS);
        var c = commit("feat", null, "add feature", false, "Body text", List.of());
        assertThat(rule.validate(c, config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenNoBlankLineWithAlways() {
        var config = new RuleConfig(RuleSeverity.WARN, Applicability.ALWAYS);
        var c = commit("feat", null, "add feature", false, "Body text", List.of(),
                "feat: add feature\nBody text");
        assertThat(rule.validate(c, config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void passesWhenNoBlankLineWithNever() {
        var config = new RuleConfig(RuleSeverity.WARN, Applicability.NEVER);
        var c = commit("feat", null, "add feature", false, "Body text", List.of(),
                "feat: add feature\nBody text");
        assertThat(rule.validate(c, config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("body-leading-blank");
    }
}
