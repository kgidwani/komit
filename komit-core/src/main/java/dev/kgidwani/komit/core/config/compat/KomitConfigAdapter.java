package dev.kgidwani.komit.core.config.compat;

import dev.kgidwani.komit.core.config.HooksConfig;
import dev.kgidwani.komit.core.config.KomitConfig;

import java.util.List;
import java.util.Map;

/**
 * Parses native Komit configuration files ({@code .komit.yml}) into a {@link KomitConfig}.
 */
public final class KomitConfigAdapter {

    private KomitConfigAdapter() {
    }

    /**
     * Parses a Komit YAML configuration map into a {@link KomitConfig}.
     *
     * @param data the parsed YAML data from a {@code .komit.yml} file
     * @return the fully parsed configuration
     */
    @SuppressWarnings("unchecked")
    public static KomitConfig parse(Map<String, Object> data) {
        List<String> extends_ = parseExtends(data.get("extends"));

        var rules = CommitlintAdapter.parseRules(
                data.get("rules") instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of());

        HooksConfig hooks = parseHooks(
                data.get("hooks") instanceof Map<?, ?> m ? (Map<String, Object>) m : null);

        Map<String, List<String>> staged = LintStagedAdapter.parse(
                data.get("staged") instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of());

        return new KomitConfig(extends_, rules, hooks, staged);
    }

    private static List<String> parseExtends(Object value) {
        if (value instanceof String s) return List.of(s);
        if (value instanceof List<?> list) {
            return list.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .toList();
        }
        return List.of();
    }

    private static HooksConfig parseHooks(Map<String, Object> data) {
        if (data == null) return new HooksConfig();
        boolean commitMsg = data.get("commit-msg") instanceof Boolean b ? b : true;
        boolean preCommit = data.get("pre-commit") instanceof Boolean b ? b : true;
        return new HooksConfig(commitMsg, preCommit);
    }
}
