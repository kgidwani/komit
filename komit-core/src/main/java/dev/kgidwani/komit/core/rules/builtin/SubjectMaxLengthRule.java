package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

/**
 * Enforces a maximum character length for the commit subject.
 */
public final class SubjectMaxLengthRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "subject-max-length"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "subject must not exceed maximum length"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        if (config.applicability() == Applicability.NEVER) return new RuleResult.Pass(id());

        Integer maxLength = RuleConfigUtils.extractInt(config.value());
        if (maxLength == null) return new RuleResult.Pass(id());

        String subject = commit.header().description();
        if (subject.length() <= maxLength) return new RuleResult.Pass(id());

        return new RuleResult.Violation(id(), config.severity(),
                "subject length %d exceeds maximum %d".formatted(subject.length(), maxLength),
                "Shorten the subject to at most %d characters".formatted(maxLength));
    }
}
