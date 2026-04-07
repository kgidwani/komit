package dev.kgidwani.komit.core.rules;

/**
 * Configuration for a single rule, specifying its severity, applicability, and an optional rule-specific value.
 */
public record RuleConfig(
        RuleSeverity severity,
        Applicability applicability,
        Object value
) {
    public RuleConfig(RuleSeverity severity, Applicability applicability) {
        this(severity, applicability, null);
    }

    public RuleConfig(RuleSeverity severity) {
        this(severity, Applicability.ALWAYS, null);
    }
}
