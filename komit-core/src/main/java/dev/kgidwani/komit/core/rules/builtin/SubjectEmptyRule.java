package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

/**
 * Enforces that the commit subject (description) is non-empty, or empty when configured with {@code ALWAYS}.
 */
public final class SubjectEmptyRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "subject-empty"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "subject must not be empty"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        boolean isEmpty = commit.header().description().isBlank();

        boolean conditionMet = switch (config.applicability()) {
            case ALWAYS -> isEmpty;
            case NEVER -> !isEmpty;
        };

        if (conditionMet) return new RuleResult.Pass(id());

        String message = switch (config.applicability()) {
            case ALWAYS -> "subject must be empty";
            case NEVER -> "subject must not be empty";
        };
        String suggestion = config.applicability() == Applicability.NEVER
                ? "Add a short description after the type/scope prefix" : null;
        return new RuleResult.Violation(id(), config.severity(), message, suggestion);
    }
}
