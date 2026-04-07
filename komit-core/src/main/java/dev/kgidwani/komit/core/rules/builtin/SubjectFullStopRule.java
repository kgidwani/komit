package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

/**
 * Enforces that the commit subject does not end with a specified stop character (defaults to {@code '.'}).
 */
public final class SubjectFullStopRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "subject-full-stop"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "subject must not end with full stop"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        String stopChar = config.value() instanceof String s ? s : ".";
        String subject = commit.header().description();
        if (subject.isBlank()) return new RuleResult.Pass(id());

        boolean endsWithStop = subject.endsWith(stopChar);
        boolean conditionMet = switch (config.applicability()) {
            case ALWAYS -> endsWithStop;
            case NEVER -> !endsWithStop;
        };

        if (conditionMet) return new RuleResult.Pass(id());

        String message = switch (config.applicability()) {
            case ALWAYS -> "subject must end with '%s'".formatted(stopChar);
            case NEVER -> "subject must not end with '%s'".formatted(stopChar);
        };
        return new RuleResult.Violation(id(), config.severity(), message);
    }
}
