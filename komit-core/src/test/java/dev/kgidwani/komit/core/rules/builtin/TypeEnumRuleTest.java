package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class TypeEnumRuleTest {
    private final TypeEnumRule rule = new TypeEnumRule();

    @Test void passesWhenTypeInAllowedList() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, List.of("feat", "fix"));
        assertThat(rule.validate(commit("feat"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenTypeNotInAllowedList() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, List.of("fix", "docs"));
        var result = rule.validate(commit("feat"), config);
        assertThat(result).isInstanceOf(RuleResult.Violation.class);
        assertThat(((RuleResult.Violation) result).message()).contains("feat");
    }
    @Test void passesWhenTypeNotInListWithNever() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, List.of("fix", "docs"));
        assertThat(rule.validate(commit("feat"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenTypeInListWithNever() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, List.of("feat", "fix"));
        assertThat(rule.validate(commit("feat"), config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void passesWhenNullValue() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("type-enum");
    }
    @Test void violationHasSuggestion() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, List.of("fix", "docs"));
        var result = (RuleResult.Violation) rule.validate(commit("feat"), config);
        assertThat(result.suggestion()).isNotNull();
    }
}
