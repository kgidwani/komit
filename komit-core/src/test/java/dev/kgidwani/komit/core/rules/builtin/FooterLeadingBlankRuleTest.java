package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.FooterSeparator;
import dev.kgidwani.komit.core.rules.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.kgidwani.komit.core.rules.TestCommitFactory.commit;
import static dev.kgidwani.komit.core.rules.TestCommitFactory.footer;
import static org.assertj.core.api.Assertions.assertThat;

class FooterLeadingBlankRuleTest {
    private final FooterLeadingBlankRule rule = new FooterLeadingBlankRule();

    @Test void passesWhenNoFooters() {
        var config = new RuleConfig(RuleSeverity.WARN, Applicability.ALWAYS);
        assertThat(rule.validate(commit(), config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void passesWhenBlankLineBeforeFooter() {
        var config = new RuleConfig(RuleSeverity.WARN, Applicability.ALWAYS);
        var f = List.of(footer("Reviewed-by", "Alice", FooterSeparator.COLON_SPACE));
        var c = commit("feat", null, "add feature", false, "Body text", f);
        assertThat(rule.validate(c, config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void passesWithHashSeparator() {
        var config = new RuleConfig(RuleSeverity.WARN, Applicability.ALWAYS);
        var f = List.of(footer("Fixes", "123", FooterSeparator.SPACE_HASH));
        var c = commit("feat", null, "add feature", false, null, f);
        assertThat(rule.validate(c, config)).isInstanceOf(RuleResult.Pass.class);
    }
    @Test void hasCorrectId() {
        assertThat(rule.id()).isEqualTo("footer-leading-blank");
    }
}
