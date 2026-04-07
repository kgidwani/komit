package dev.kgidwani.komit.core.rules.builtin;

import java.util.List;

/**
 * Internal helpers for extracting typed values from rule configuration objects.
 */
final class RuleConfigUtils {

    private RuleConfigUtils() {
    }

    @SuppressWarnings("unchecked")
    static List<String> extractStringList(Object value) {
        if (value instanceof List<?> list) {
            return list.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .toList();
        }
        return null;
    }

    static Integer extractInt(Object value) {
        if (value instanceof Integer i) return i;
        if (value instanceof Long l) return l.intValue();
        if (value instanceof Number n) return n.intValue();
        if (value instanceof String s) {
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
