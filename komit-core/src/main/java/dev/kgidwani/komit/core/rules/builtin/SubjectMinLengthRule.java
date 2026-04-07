package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

/**
 * Enforces a minimum character length for the commit subject.
 */
public final class SubjectMinLengthRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "subject-min-length"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "subject must meet minimum length"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        if (config.applicability() == Applicability.NEVER) return new RuleResult.Pass(id());

        Integer minLength = RuleConfigUtils.extractInt(config.value());
        if (minLength == null) return new RuleResult.Pass(id());

        String subject = commit.header().description();
        if (subject.length() >= minLength) return new RuleResult.Pass(id());

        return new RuleResult.Violation(id(), config.severity(),
                "subject length %d is less than minimum %d".formatted(subject.length(), minLength),
                "Provide a more descriptive subject with at least %d characters".formatted(minLength));
    }
}
