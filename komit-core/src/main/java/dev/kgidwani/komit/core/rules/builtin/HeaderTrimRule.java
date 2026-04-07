package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Enforces that the commit header has no leading or trailing whitespace.
 */
public final class HeaderTrimRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "header-trim"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "header must not have leading or trailing whitespace"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        if (config.applicability() == Applicability.NEVER) return new RuleResult.Pass(id());

        String[] lines = commit.rawMessage().split("\n", 2);
        String headerLine = lines.length > 0 ? lines[0] : "";

        if (headerLine.equals(headerLine.trim())) return new RuleResult.Pass(id());

        List<String> issues = new ArrayList<>();
        if (!headerLine.equals(headerLine.stripLeading())) issues.add("leading");
        if (!headerLine.equals(headerLine.stripTrailing())) issues.add("trailing");

        return new RuleResult.Violation(id(), config.severity(),
                "header must not have %s whitespace".formatted(String.join(" or ", issues)),
                "Remove %s whitespace from the header".formatted(String.join(" and ", issues)));
    }
}
