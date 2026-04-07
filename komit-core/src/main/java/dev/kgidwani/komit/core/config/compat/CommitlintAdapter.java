package dev.kgidwani.komit.core.config.compat;

import dev.kgidwani.komit.core.config.KomitConfig;
import dev.kgidwani.komit.core.rules.Applicability;
import dev.kgidwani.komit.core.rules.RuleConfig;
import dev.kgidwani.komit.core.rules.RuleSeverity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapts commitlint configuration format ({@code .commitlintrc.yml/.json}) into a {@link KomitConfig}.
 */
public final class CommitlintAdapter {

    private CommitlintAdapter() {
    }

    /**
     * Parses a commitlint configuration map into a {@link KomitConfig}.
     *
     * @param data the parsed YAML/JSON data from a commitlint config file
     * @return the equivalent Komit configuration
     */
    @SuppressWarnings("unchecked")
    public static KomitConfig parse(Map<String, Object> data) {
        List<String> extends_ = parseExtends(data.get("extends"));
        Map<String, RuleConfig> rules = parseRules(
                data.get("rules") instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of());
        return new KomitConfig(extends_, rules, null, Map.of());
    }

    private static List<String> parseExtends(Object value) {
        if (value instanceof String s) return List.of(normalizePresetName(s));
        if (value instanceof List<?> list) {
            return list.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .map(CommitlintAdapter::normalizePresetName)
                    .toList();
        }
        return List.of();
    }

    private static String normalizePresetName(String name) {
        return switch (name) {
            case "@commitlint/config-conventional" -> "conventional";
            case "@commitlint/config-angular" -> "angular";
            default -> name;
        };
    }

    /**
     * Parses a commitlint-format rules map into Komit {@link RuleConfig} entries.
     * Supports both array-style ({@code [severity, applicability, value]}) and object-style rule definitions.
     *
     * @param rules the raw rules map from the config file
     * @return an immutable map of rule IDs to their configurations
     */
    @SuppressWarnings("unchecked")
    public static Map<String, RuleConfig> parseRules(Map<String, Object> rules) {
        Map<String, RuleConfig> result = new HashMap<>();
        for (var entry : rules.entrySet()) {
            String id = entry.getKey();
            Object value = entry.getValue();
            if (value instanceof List<?> list) {
                result.put(id, parseArrayRule(list));
            } else if (value instanceof Map<?, ?> map) {
                result.put(id, parseObjectRule((Map<String, Object>) map));
            }
        }
        return Map.copyOf(result);
    }

    private static RuleConfig parseArrayRule(List<?> array) {
        RuleSeverity severity = RuleSeverity.ERROR;
        Object first = array.size() > 0 ? array.get(0) : null;
        if (first instanceof Number n) {
            severity = switch (n.intValue()) {
                case 0 -> RuleSeverity.OFF;
                case 1 -> RuleSeverity.WARN;
                default -> RuleSeverity.ERROR;
            };
        }

        Applicability applicability = Applicability.ALWAYS;
        Object second = array.size() > 1 ? array.get(1) : null;
        if ("never".equals(second != null ? second.toString() : null)) {
            applicability = Applicability.NEVER;
        }

        Object value = array.size() > 2 ? array.get(2) : null;
        return new RuleConfig(severity, applicability, value);
    }

    private static RuleConfig parseObjectRule(Map<String, Object> map) {
        RuleSeverity severity = RuleSeverity.ERROR;
        String sevStr = map.get("severity") != null ? map.get("severity").toString() : null;
        if (sevStr != null) {
            severity = switch (sevStr) {
                case "off", "0" -> RuleSeverity.OFF;
                case "warn", "warning", "1" -> RuleSeverity.WARN;
                case "error", "2" -> RuleSeverity.ERROR;
                default -> RuleSeverity.ERROR;
            };
        }

        Applicability applicability = Applicability.ALWAYS;
        if ("never".equals(map.get("applicability") != null ? map.get("applicability").toString() : null)) {
            applicability = Applicability.NEVER;
        }

        Object value = map.get("value");
        return new RuleConfig(severity, applicability, value);
    }
}
