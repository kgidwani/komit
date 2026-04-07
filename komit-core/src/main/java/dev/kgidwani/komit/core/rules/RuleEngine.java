package dev.kgidwani.komit.core.rules;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.builtin.BuiltinRules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Executes a set of validation rules against a conventional commit message.
 * Rules are only applied if a matching configuration exists and the severity is not {@link RuleSeverity#OFF}.
 */
public final class RuleEngine {

    private final List<Rule> rules;

    /**
     * Creates a rule engine with the given rules.
     *
     * @param rules the rules to apply during validation; defensively copied
     */
    public RuleEngine(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }

    /**
     * Validates the given commit against all configured rules.
     *
     * @param commit  the parsed conventional commit to validate
     * @param configs a map of rule ID to configuration; rules without an entry are skipped
     * @return an unmodifiable list of results for each applied rule
     */
    public List<RuleResult> validate(ConventionalCommit commit, Map<String, RuleConfig> configs) {
        List<RuleResult> results = new ArrayList<>();
        for (Rule rule : rules) {
            RuleConfig config = configs.get(rule.id());
            if (config == null) continue;
            if (config.severity() == RuleSeverity.OFF) continue;
            results.add(rule.validate(commit, config));
        }
        return Collections.unmodifiableList(results);
    }

    /** Creates a {@link RuleEngine} pre-loaded with all built-in rules. */
    public static RuleEngine withBuiltinRules() {
        return new RuleEngine(BuiltinRules.all());
    }
}
