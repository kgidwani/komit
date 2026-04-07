package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Enforces that the commit subject conforms to one or more specified case conventions.
 * The config value may be a single case type string or a list of acceptable case types.
 */
public final class SubjectCaseRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "subject-case"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "subject must be in specified case"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        List<String> caseTypes = extractCaseTypes(config);
        if (caseTypes == null) return new RuleResult.Pass(id());

        String subject = commit.header().description();
        if (subject.isBlank()) return new RuleResult.Pass(id());

        boolean matchesAny = caseTypes.stream().anyMatch(ct -> CaseUtils.matchesCase(subject, ct));

        boolean conditionMet = switch (config.applicability()) {
            case ALWAYS -> matchesAny;
            case NEVER -> !matchesAny;
        };

        if (conditionMet) return new RuleResult.Pass(id());

        String caseNames = caseTypes.stream()
                .map(CaseUtils::caseDisplayName)
                .collect(Collectors.joining(", "));
        String message = switch (config.applicability()) {
            case ALWAYS -> "subject '%s' must be in one of: %s".formatted(subject, caseNames);
            case NEVER -> "subject '%s' must not be in any of: %s".formatted(subject, caseNames);
        };
        return new RuleResult.Violation(id(), config.severity(), message);
    }

    private List<String> extractCaseTypes(RuleConfig config) {
        Object value = config.value();
        if (value instanceof List<?> list) {
            List<String> strings = list.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .toList();
            return strings.isEmpty() ? null : strings;
        }
        if (value instanceof String s) return List.of(s);
        return null;
    }
}
