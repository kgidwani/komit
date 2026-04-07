package dev.kgidwani.komit.core.config;

import dev.kgidwani.komit.core.rules.RuleConfig;

import java.util.List;
import java.util.Map;

/**
 * Immutable configuration for Komit, including presets to extend, validation rules, hook settings,
 * and staged file command mappings.
 */
public record KomitConfig(
        List<String> extends_,
        Map<String, RuleConfig> rules,
        HooksConfig hooks,
        Map<String, List<String>> staged
) {
    public KomitConfig {
        extends_ = List.copyOf(extends_);
        rules = Map.copyOf(rules);
        hooks = hooks != null ? hooks : new HooksConfig();
        staged = Map.copyOf(staged);
    }

    public KomitConfig() {
        this(List.of(), Map.of(), new HooksConfig(), Map.of());
    }

    /** Returns a new config with the given extends list. */
    public KomitConfig withExtends(List<String> extends_) {
        return new KomitConfig(extends_, this.rules, this.hooks, this.staged);
    }

    /** Returns a new config with the given rules. */
    public KomitConfig withRules(Map<String, RuleConfig> rules) {
        return new KomitConfig(this.extends_, rules, this.hooks, this.staged);
    }

    /** Returns a new config with the given hooks configuration. */
    public KomitConfig withHooks(HooksConfig hooks) {
        return new KomitConfig(this.extends_, this.rules, hooks, this.staged);
    }

    /** Returns a new config with the given staged file command mappings. */
    public KomitConfig withStaged(Map<String, List<String>> staged) {
        return new KomitConfig(this.extends_, this.rules, this.hooks, staged);
    }
}
