package dev.kgidwani.komit.core.report;

import dev.kgidwani.komit.core.rules.RuleResult;
import dev.kgidwani.komit.core.rules.RuleSeverity;

/** Formats a {@link ValidationReport} into a human-readable, optionally ANSI-colored string for terminal output. */
public class ReportFormatter {

    private final boolean useColor;

    /**
     * @param useColor {@code true} to include ANSI color codes in the output
     */
    public ReportFormatter(boolean useColor) {
        this.useColor = useColor;
    }

    /** Creates a formatter with ANSI color output enabled. */
    public ReportFormatter() {
        this(true);
    }

    /**
     * Formats the validation report into a string showing the input, violations, and a summary.
     *
     * @param report the validation report to format
     * @return the formatted report string
     */
    public String format(ValidationReport report) {
        StringBuilder sb = new StringBuilder();

        if (report.parseError() != null) {
            sb.append(colored("\u2716 Failed to parse commit message", AnsiColor.RED)).append('\n');
            sb.append(colored("  " + report.parseError(), AnsiColor.RED)).append('\n');
            sb.append(formatHelp(report));
            return sb.toString();
        }

        String firstLine = report.input().lines().findFirst().orElse("");
        sb.append(colored("\u29D7 input: " + firstLine, AnsiColor.WHITE)).append('\n');
        sb.append('\n');

        for (var violation : report.errors()) {
            sb.append(formatViolation(violation)).append('\n');
        }
        for (var violation : report.warnings()) {
            sb.append(formatViolation(violation)).append('\n');
        }

        sb.append('\n');
        if (report.isValid() && report.warnings().isEmpty()) {
            sb.append(colored("\u2714 Found 0 problems, 0 warnings", AnsiColor.GREEN)).append('\n');
        } else {
            String summary = "\u2716 Found %d problem(s), %d warning(s)".formatted(
                    report.errorCount(), report.warningCount());
            AnsiColor color = report.errorCount() > 0 ? AnsiColor.RED : AnsiColor.YELLOW;
            sb.append(colored(summary, color)).append('\n');
        }

        if (!report.isValid()) {
            sb.append(formatHelp(report));
        }

        return sb.toString();
    }

    private String formatHelp(ValidationReport report) {
        StringBuilder sb = new StringBuilder();
        sb.append(colored("Commit messages must follow the Conventional Commits format:", AnsiColor.GRAY)).append('\n');
        sb.append(colored("  type(scope?): subject", AnsiColor.WHITE)).append('\n');

        // Show rule-specific hints based on which rules failed
        var failedRuleIds = report.errors().stream()
                .map(RuleResult.Violation::ruleId)
                .toList();

        if (failedRuleIds.contains("type-enum")) {
            // The suggestion from type-enum already lists allowed types
        } else if (report.parseError() != null || failedRuleIds.contains("type-empty")) {
            sb.append(colored("  Example: feat: add new feature", AnsiColor.GRAY)).append('\n');
            sb.append(colored("           fix(api): resolve null pointer issue", AnsiColor.GRAY)).append('\n');
            sb.append(colored("           docs: update README", AnsiColor.GRAY)).append('\n');
        }

        sb.append(colored("  See: https://www.conventionalcommits.org/", AnsiColor.GRAY)).append('\n');

        return sb.toString();
    }

    private String formatViolation(RuleResult.Violation violation) {
        String icon = switch (violation.severity()) {
            case ERROR -> colored("\u2716", AnsiColor.RED);
            case WARN -> colored("\u26A0", AnsiColor.YELLOW);
            case OFF -> "";
        };
        String message = "  %s %s %s".formatted(icon, violation.message(),
                colored("[%s]".formatted(violation.ruleId()), AnsiColor.GRAY));
        String suggestion = "";
        if (violation.suggestion() != null) {
            suggestion = "\n    " + colored("\u21B3 " + violation.suggestion(), AnsiColor.GRAY);
        }
        return message + suggestion;
    }

    private String colored(String text, AnsiColor color) {
        if (!useColor) return text;
        return color.code() + text + AnsiColor.RESET.code();
    }
}
