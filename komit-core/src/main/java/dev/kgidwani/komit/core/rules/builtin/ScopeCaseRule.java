package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

/**
 * Enforces that the commit scope conforms to a specified case convention (e.g. lower-case, kebab-case).
 */
public final class ScopeCaseRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "scope-case"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "scope must be in specified case"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        if (!(config.value() instanceof String caseType)) return new RuleResult.Pass(id());
        String scope = commit.header().scope();
        if (scope == null || scope.isBlank()) return new RuleResult.Pass(id());

        boolean matches = CaseUtils.matchesCase(scope, caseType);
        boolean conditionMet = switch (config.applicability()) {
            case ALWAYS -> matches;
            case NEVER -> !matches;
        };

        if (conditionMet) return new RuleResult.Pass(id());

        String caseName = CaseUtils.caseDisplayName(caseType);
        String message = switch (config.applicability()) {
            case ALWAYS -> "scope '%s' must be in %s".formatted(scope, caseName);
            case NEVER -> "scope '%s' must not be in %s".formatted(scope, caseName);
        };
        return new RuleResult.Violation(id(), config.severity(), message);
    }
}
