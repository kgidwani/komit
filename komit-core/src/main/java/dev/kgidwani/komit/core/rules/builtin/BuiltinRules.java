package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.rules.Rule;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Registry of all built-in commit lint rules.
 */
public final class BuiltinRules {

    private BuiltinRules() {
    }

    /**
     * Returns a list containing one instance of every built-in rule.
     */
    public static List<Rule> all() {
        return List.of(
                new TypeEnumRule(),
                new TypeEmptyRule(),
                new TypeCaseRule(),
                new ScopeEnumRule(),
                new ScopeCaseRule(),
                new SubjectEmptyRule(),
                new SubjectCaseRule(),
                new SubjectMaxLengthRule(),
                new SubjectMinLengthRule(),
                new SubjectFullStopRule(),
                new HeaderMaxLengthRule(),
                new HeaderTrimRule(),
                new BodyLeadingBlankRule(),
                new BodyMaxLineLengthRule(),
                new FooterLeadingBlankRule()
        );
    }

    /**
     * Returns a map of all built-in rules keyed by their rule id.
     */
    public static Map<String, Rule> byId() {
        return all().stream().collect(Collectors.toMap(Rule::id, r -> r));
    }
}
