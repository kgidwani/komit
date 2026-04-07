package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class HeaderTrimRuleTest {
    private final HeaderTrimRule rule = new HeaderTrimRule();

    @Test void passesWhenHeaderIsTrimmed() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenHeaderHasLeadingWhitespace() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS);
        var c = commit("feat", null, "add feature", false, null, List.of(), "  feat: add feature");
        var result = rule.validate(c, config);
        assertThat(result).isInstanceOf(RuleResult.Violation.class);
        assertThat(((RuleResult.Violation) result).message()).contains("leading");
    }
    @Test void failsWhenHeaderHasTrailingWhitespace() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS);
        var c = commit("feat", null, "add feature", false, null, List.of(), "feat: add feature  ");
        var result = rule.validate(c, config);
        assertThat(result).isInstanceOf(RuleResult.Violation.class);
        assertThat(((RuleResult.Violation) result).message()).contains("trailing");
    }
    @Test void passesWithNever() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("header-trim");
    }
}
