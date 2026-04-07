package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

/**
 * Enforces that a blank line separates the commit header from the body.
 */
public final class BodyLeadingBlankRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "body-leading-blank"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "body must have a leading blank line"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        if (commit.body() == null) return new RuleResult.Pass(id());

        String[] lines = commit.rawMessage().split("\n", -1);
        boolean hasBlankLine = lines.length > 1 && lines[1].isBlank();

        boolean conditionMet = switch (config.applicability()) {
            case ALWAYS -> hasBlankLine;
            case NEVER -> !hasBlankLine;
        };

        if (conditionMet) return new RuleResult.Pass(id());

        String message = switch (config.applicability()) {
            case ALWAYS -> "body must have a leading blank line";
            case NEVER -> "body must not have a leading blank line";
        };
        String suggestion = config.applicability() == Applicability.ALWAYS
                ? "Add a blank line between the header and body" : null;
        return new RuleResult.Violation(id(), config.severity(), message, suggestion);
    }
}
