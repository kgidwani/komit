package dev.kgidwani.komit.core.rules;

import dev.kgidwani.komit.core.parser.ConventionalCommit;

/**
 * A validation rule that checks a conventional commit message against a specific constraint.
 */
public interface Rule {

    /** Returns the unique identifier for this rule. */
    String id();

    /** Returns a human-readable description of what this rule checks. */
    String description();

    /**
     * Validates the given commit against this rule using the provided configuration.
     *
     * @param commit the parsed conventional commit to validate
     * @param config the configuration controlling severity and rule-specific parameters
     * @return a {@link RuleResult} indicating whether the commit passes or violates this rule
     */
    RuleResult validate(ConventionalCommit commit, RuleConfig config);
}
