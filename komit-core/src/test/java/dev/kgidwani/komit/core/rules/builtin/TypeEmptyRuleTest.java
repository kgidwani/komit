package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static org.assertj.core.api.Assertions.assertThat;

class TypeEmptyRuleTest {
    private final TypeEmptyRule rule = new TypeEmptyRule();

    @Test void passesWhenTypeNotEmptyWithNever() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER);
        assertThat(rule.validate(commit("feat"), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void failsWhenTypeNotEmptyWithAlways() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS);
        assertThat(rule.validate(commit("feat"), config)).isInstanceOf(RuleResult.Violation.class);
    }
    @Test void passesWhenTypeEmptyWithAlways() {
        var config = new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS);
        var c = commit(" ", null, "description", false, null, List.of(), " : description");
        assertThat(rule.validate(c, config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("type-empty");
    }
}
