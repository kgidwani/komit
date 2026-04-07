package dev.kgidwani.komit.core.report;

import dev.kgidwani.komit.core.rules.RuleResult;
import dev.kgidwani.komit.core.rules.RuleSeverity;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ValidationReportTest {

    @Test void isValidWhenAllPass() {
        var report = new ValidationReport("feat: test", List.of(new RuleResult.Pass("type-empty")));
        assertThat(report.isValid()).isTrue();
    }

    @Test void isNotValidWithErrors() {
        var report = new ValidationReport("feat: test", List.of(
                new RuleResult.Violation("type-enum", RuleSeverity.ERROR, "bad type")));
        assertThat(report.isValid()).isFalse();
    }

    @Test void isValidWithWarningsOnly() {
        var report = new ValidationReport("feat: test", List.of(
                new RuleResult.Violation("header-max-length", RuleSeverity.WARN, "too long")));
        assertThat(report.isValid()).isTrue();
    }

    @Test void isNotValidWithParseError() {
        var report = new ValidationReport("bad", List.of(), "parse failed");
        assertThat(report.isValid()).isFalse();
    }

    @Test void countsErrorsCorrectly() {
        var report = new ValidationReport("feat: test", List.of(
                new RuleResult.Violation("r1", RuleSeverity.ERROR, "e1"),
                new RuleResult.Violation("r2", RuleSeverity.ERROR, "e2"),
                new RuleResult.Pass("r3")));
        assertThat(report.errorCount()).isEqualTo(2);
        assertThat(report.passCount()).isEqualTo(1);
    }

    @Test void countsWarningsCorrectly() {
        var report = new ValidationReport("feat: test", List.of(
                new RuleResult.Violation("r1", RuleSeverity.WARN, "w1"),
                new RuleResult.Violation("r2", RuleSeverity.ERROR, "e1")));
        assertThat(report.warningCount()).isEqualTo(1);
        assertThat(report.errorCount()).isEqualTo(1);
    }

    @Test void emptyResultsAreValid() {
        var report = new ValidationReport("feat: test", List.of());
        assertThat(report.isValid()).isTrue();
        assertThat(report.errorCount()).isZero();
    }
}
