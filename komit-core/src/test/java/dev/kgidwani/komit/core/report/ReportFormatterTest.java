package dev.kgidwani.komit.core.report;

import dev.kgidwani.komit.core.rules.RuleResult;
import dev.kgidwani.komit.core.rules.RuleSeverity;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReportFormatterTest {

    @Test void formatsValidCommit() {
        var report = new ValidationReport("feat: test", List.of(new RuleResult.Pass("type-empty")));
        var output = new ReportFormatter(false).format(report);
        assertThat(output).contains("0 problems, 0 warnings");
    }

    @Test void formatsErrors() {
        var report = new ValidationReport("feat: test", List.of(
                new RuleResult.Violation("type-enum", RuleSeverity.ERROR, "bad type")));
        var output = new ReportFormatter(false).format(report);
        assertThat(output).contains("1 problem(s)");
        assertThat(output).contains("bad type");
        assertThat(output).contains("[type-enum]");
    }

    @Test void formatsWarnings() {
        var report = new ValidationReport("feat: test", List.of(
                new RuleResult.Violation("header-max-length", RuleSeverity.WARN, "too long")));
        var output = new ReportFormatter(false).format(report);
        assertThat(output).contains("0 problem(s), 1 warning(s)");
    }

    @Test void formatsParseError() {
        var report = new ValidationReport("bad", List.of(), "Invalid header");
        var output = new ReportFormatter(false).format(report);
        assertThat(output).contains("Failed to parse");
        assertThat(output).contains("Invalid header");
    }

    @Test void noColorDisablesAnsiCodes() {
        var report = new ValidationReport("feat: test", List.of(
                new RuleResult.Violation("type-enum", RuleSeverity.ERROR, "bad")));
        var output = new ReportFormatter(false).format(report);
        assertThat(output).doesNotContain("\u001B[");
    }

    @Test void colorEnablesAnsiCodes() {
        var report = new ValidationReport("feat: test", List.of(
                new RuleResult.Violation("type-enum", RuleSeverity.ERROR, "bad")));
        var output = new ReportFormatter(true).format(report);
        assertThat(output).contains("\u001B[");
    }

    @Test void formatsSuggestion() {
        var report = new ValidationReport("feat: test", List.of(
                new RuleResult.Violation("type-enum", RuleSeverity.ERROR, "bad", "Use feat or fix")));
        var output = new ReportFormatter(false).format(report);
        assertThat(output).contains("Use feat or fix");
    }

    @Test void showsFirstLineOfInput() {
        var report = new ValidationReport("feat: test\n\nBody text", List.of(new RuleResult.Pass("r1")));
        var output = new ReportFormatter(false).format(report);
        assertThat(output).contains("input: feat: test");
        assertThat(output).doesNotContain("Body text");
    }
}
