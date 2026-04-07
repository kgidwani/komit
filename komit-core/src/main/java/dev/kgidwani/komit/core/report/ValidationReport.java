package dev.kgidwani.komit.core.report;

import dev.kgidwani.komit.core.rules.RuleResult;
import dev.kgidwani.komit.core.rules.RuleSeverity;

import java.util.List;

/** Holds the results of validating a commit message, including rule results and any parse error. */
public record ValidationReport(
        String input,
        List<RuleResult> results,
        String parseError
) {
    public ValidationReport {
        results = List.copyOf(results);
    }

    public ValidationReport(String input, List<RuleResult> results) {
        this(input, results, null);
    }

    /** Returns {@code true} if the commit message parsed successfully and has no errors. */
    public boolean isValid() {
        return parseError == null && errors().isEmpty();
    }

    /** Returns the list of error-severity violations. */
    public List<RuleResult.Violation> errors() {
        return results.stream()
                .filter(RuleResult.Violation.class::isInstance)
                .map(RuleResult.Violation.class::cast)
                .filter(v -> v.severity() == RuleSeverity.ERROR)
                .toList();
    }

    /** Returns the list of warning-severity violations. */
    public List<RuleResult.Violation> warnings() {
        return results.stream()
                .filter(RuleResult.Violation.class::isInstance)
                .map(RuleResult.Violation.class::cast)
                .filter(v -> v.severity() == RuleSeverity.WARN)
                .toList();
    }

    /** Returns the list of rules that passed. */
    public List<RuleResult.Pass> passes() {
        return results.stream()
                .filter(RuleResult.Pass.class::isInstance)
                .map(RuleResult.Pass.class::cast)
                .toList();
    }

    /** Returns the number of errors. */
    public int errorCount() {
        return errors().size();
    }

    /** Returns the number of warnings. */
    public int warningCount() {
        return warnings().size();
    }

    /** Returns the number of rules that passed. */
    public int passCount() {
        return passes().size();
    }
}
