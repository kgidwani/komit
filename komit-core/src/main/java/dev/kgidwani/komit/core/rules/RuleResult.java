package dev.kgidwani.komit.core.rules;

/**
 * The outcome of applying a {@link Rule} to a commit, either a {@link Pass} or a {@link Violation}.
 */
public sealed interface RuleResult permits RuleResult.Pass, RuleResult.Violation {

    /** Indicates the commit satisfied the rule. */
    record Pass(String ruleId) implements RuleResult {
    }

    /** Indicates the commit violated the rule, with a message and optional suggestion for fixing. */
    record Violation(
            String ruleId,
            RuleSeverity severity,
            String message,
            String suggestion
    ) implements RuleResult {
        public Violation(String ruleId, RuleSeverity severity, String message) {
            this(ruleId, severity, message, null);
        }
    }
}
