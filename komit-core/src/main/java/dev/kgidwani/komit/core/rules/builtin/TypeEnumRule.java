package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

import java.util.List;

/**
 * Enforces that the commit type is one of a configured set of allowed values (e.g. feat, fix, docs).
 */
public final class TypeEnumRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "type-enum"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "type must be one of the allowed values"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        List<String> allowedTypes = RuleConfigUtils.extractStringList(config.value());
        if (allowedTypes == null) return new RuleResult.Pass(id());

        String type = commit.header().type();
        boolean isInList = allowedTypes.contains(type);

        boolean conditionMet = switch (config.applicability()) {
            case ALWAYS -> isInList;
            case NEVER -> !isInList;
        };

        if (conditionMet) return new RuleResult.Pass(id());

        String joined = String.join(", ", allowedTypes);
        String message = switch (config.applicability()) {
            case ALWAYS -> "type '%s' must be one of: %s".formatted(type, joined);
            case NEVER -> "type '%s' must not be one of: %s".formatted(type, joined);
        };
        String suggestion = config.applicability() == Applicability.ALWAYS
                ? "Use one of: " + joined : null;
        return new RuleResult.Violation(id(), config.severity(), message, suggestion);
    }
}
