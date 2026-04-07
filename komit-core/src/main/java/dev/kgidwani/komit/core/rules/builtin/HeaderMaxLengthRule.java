package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

/**
 * Enforces a maximum character length for the commit header line.
 */
public final class HeaderMaxLengthRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "header-max-length"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "header must not exceed maximum length"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        if (config.applicability() == Applicability.NEVER) return new RuleResult.Pass(id());

        Integer maxLength = RuleConfigUtils.extractInt(config.value());
        if (maxLength == null) return new RuleResult.Pass(id());

        String[] lines = commit.rawMessage().split("\n", 2);
        String headerLine = lines.length > 0 ? lines[0] : "";

        if (headerLine.length() <= maxLength) return new RuleResult.Pass(id());

        return new RuleResult.Violation(id(), config.severity(),
                "header length %d exceeds maximum %d".formatted(headerLine.length(), maxLength),
                "Shorten the header to at most %d characters".formatted(maxLength));
    }
}
