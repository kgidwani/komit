package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

import java.util.List;

/**
 * Enforces that the commit scope is one of a configured set of allowed values.
 */
public final class ScopeEnumRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "scope-enum"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "scope must be one of the allowed values"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        List<String> allowedScopes = RuleConfigUtils.extractStringList(config.value());
        if (allowedScopes == null) return new RuleResult.Pass(id());

        String scope = commit.header().scope();
        if (scope == null) return new RuleResult.Pass(id());

        boolean isInList = allowedScopes.contains(scope);
        boolean conditionMet = switch (config.applicability()) {
            case ALWAYS -> isInList;
            case NEVER -> !isInList;
        };

        if (conditionMet) return new RuleResult.Pass(id());

        String joined = String.join(", ", allowedScopes);
        String message = switch (config.applicability()) {
            case ALWAYS -> "scope '%s' must be one of: %s".formatted(scope, joined);
            case NEVER -> "scope '%s' must not be one of: %s".formatted(scope, joined);
        };
        String suggestion = config.applicability() == Applicability.ALWAYS
                ? "Use one of: " + joined : null;
        return new RuleResult.Violation(id(), config.severity(), message, suggestion);
    }
}
