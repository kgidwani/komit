package dev.kgidwani.komit.core.config.compat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapts lint-staged configuration format into a glob-to-commands mapping for staged file tasks.
 */
public final class LintStagedAdapter {

    private LintStagedAdapter() {
    }

    /**
     * Parses a lint-staged configuration map into a glob-to-commands mapping.
     *
     * @param data the parsed YAML/JSON data where keys are glob patterns and values are commands
     * @return an immutable map of glob patterns to their associated command lists
     */
    public static Map<String, List<String>> parse(Map<String, Object> data) {
        Map<String, List<String>> result = new HashMap<>();
        for (var entry : data.entrySet()) {
            String glob = entry.getKey();
            Object value = entry.getValue();
            if (value instanceof String s) {
                result.put(glob, List.of(s));
            } else if (value instanceof List<?> list) {
                result.put(glob, list.stream()
                        .filter(String.class::isInstance)
                        .map(String.class::cast)
                        .toList());
            }
        }
        return Map.copyOf(result);
    }
}
