package dev.kgidwani.komit.core.config.presets;

import dev.kgidwani.komit.core.config.KomitConfig;
import dev.kgidwani.komit.core.rules.Applicability;
import dev.kgidwani.komit.core.rules.RuleConfig;
import dev.kgidwani.komit.core.rules.RuleSeverity;

import java.util.List;
import java.util.Map;

/**
 * Provides the default Conventional Commits rule preset, equivalent to {@code @commitlint/config-conventional}.
 */
public final class ConventionalPreset {

    private ConventionalPreset() {
    }

    /** Returns the conventional commits configuration with all standard rules pre-configured. */
    public static KomitConfig config() {
        return new KomitConfig(
                List.of(),
                Map.ofEntries(
                        Map.entry("type-enum", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS,
                                List.of("build", "chore", "ci", "docs", "feat", "fix", "perf", "refactor", "revert", "style", "test"))),
                        Map.entry("type-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER)),
                        Map.entry("type-case", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, "lower-case")),
                        Map.entry("scope-case", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, "lower-case")),
                        Map.entry("subject-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER)),
                        Map.entry("subject-case", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER,
                                List.of("sentence-case", "start-case", "pascal-case", "upper-case"))),
                        Map.entry("subject-full-stop", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER, ".")),
                        Map.entry("header-max-length", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 100)),
                        Map.entry("header-trim", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS)),
                        Map.entry("body-leading-blank", new RuleConfig(RuleSeverity.WARN, Applicability.ALWAYS)),
                        Map.entry("body-max-line-length", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 100)),
                        Map.entry("footer-leading-blank", new RuleConfig(RuleSeverity.WARN, Applicability.ALWAYS))
                ),
                null,
                Map.of()
        );
    }
}
