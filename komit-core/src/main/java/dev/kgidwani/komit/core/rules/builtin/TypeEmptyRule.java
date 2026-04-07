package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

/**
 * Enforces that the commit type is non-empty, or empty when configured with {@code ALWAYS}.
 */
public final class TypeEmptyRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "type-empty"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "type must not be empty"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        boolean isEmpty = commit.header().type().isBlank();

        boolean conditionMet = switch (config.applicability()) {
            case ALWAYS -> isEmpty;
            case NEVER -> !isEmpty;
        };

        if (conditionMet) return new RuleResult.Pass(id());

        String message = switch (config.applicability()) {
            case ALWAYS -> "type must be empty";
            case NEVER -> "type must not be empty";
        };
        String suggestion = config.applicability() == Applicability.NEVER
                ? "Add a type such as feat, fix, docs, etc." : null;
        return new RuleResult.Violation(id(), config.severity(), message, suggestion);
    }
}
