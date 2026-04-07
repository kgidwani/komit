package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

/**
 * Enforces that the commit type conforms to a specified case convention (e.g. lower-case).
 */
public final class TypeCaseRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "type-case"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "type must be in specified case"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        if (!(config.value() instanceof String caseType)) return new RuleResult.Pass(id());
        String type = commit.header().type();
        if (type.isBlank()) return new RuleResult.Pass(id());

        boolean matches = CaseUtils.matchesCase(type, caseType);
        boolean conditionMet = switch (config.applicability()) {
            case ALWAYS -> matches;
            case NEVER -> !matches;
        };

        if (conditionMet) return new RuleResult.Pass(id());

        String caseName = CaseUtils.caseDisplayName(caseType);
        String message = switch (config.applicability()) {
            case ALWAYS -> "type '%s' must be in %s".formatted(type, caseName);
            case NEVER -> "type '%s' must not be in %s".formatted(type, caseName);
        };
        return new RuleResult.Violation(id(), config.severity(), message);
    }
}
