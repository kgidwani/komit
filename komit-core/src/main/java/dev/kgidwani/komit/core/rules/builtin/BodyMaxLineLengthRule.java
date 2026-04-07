package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

/**
 * Enforces a maximum character length for each line in the commit body.
 */
public final class BodyMaxLineLengthRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "body-max-line-length"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "body lines must not exceed maximum length"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        if (config.applicability() == Applicability.NEVER) return new RuleResult.Pass(id());

        String body = commit.body();
        if (body == null) return new RuleResult.Pass(id());

        Integer maxLength = RuleConfigUtils.extractInt(config.value());
        if (maxLength == null) return new RuleResult.Pass(id());

        int longestLine = 0;
        for (String line : body.split("\n", -1)) {
            longestLine = Math.max(longestLine, line.length());
        }

        if (longestLine <= maxLength) return new RuleResult.Pass(id());

        return new RuleResult.Violation(id(), config.severity(),
                "body line length %d exceeds maximum %d".formatted(longestLine, maxLength),
                "Wrap body lines to at most %d characters".formatted(maxLength));
    }
}
