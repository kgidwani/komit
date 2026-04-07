package dev.kgidwani.komit.core.rules.builtin;

import java.util.regex.Pattern;

/**
 * Utility methods for checking whether a string conforms to a named case convention
 * (e.g. lower-case, camel-case, kebab-case).
 */
final class CaseUtils {

    private CaseUtils() {
    }

    private static final Pattern CAMEL_CASE = Pattern.compile("^[a-z][a-zA-Z0-9]*$");
    private static final Pattern PASCAL_CASE = Pattern.compile("^[A-Z][a-zA-Z0-9]*$");
    private static final Pattern KEBAB_CASE = Pattern.compile("^[a-z][a-z0-9]*(-[a-z0-9]+)*$");
    private static final Pattern SNAKE_CASE = Pattern.compile("^[a-z][a-z0-9]*(_[a-z0-9]+)*$");

    static boolean matchesCase(String text, String caseType) {
        if (text.isEmpty()) return true;
        return switch (caseType) {
            case "lower-case", "lowercase" -> text.equals(text.toLowerCase());
            case "upper-case", "uppercase" -> text.equals(text.toUpperCase());
            case "camel-case", "camelcase" -> CAMEL_CASE.matcher(text).matches();
            case "pascal-case", "pascalcase" -> PASCAL_CASE.matcher(text).matches();
            case "kebab-case", "kebabcase" -> KEBAB_CASE.matcher(text).matches();
            case "snake-case", "snakecase" -> SNAKE_CASE.matcher(text).matches();
            case "start-case", "startcase" -> {
                String[] words = text.split(" ");
                boolean allCapitalized = true;
                for (String word : words) {
                    if (word.isEmpty() || !Character.isUpperCase(word.charAt(0))) {
                        allCapitalized = false;
                        break;
                    }
                }
                yield allCapitalized;
            }
            case "sentence-case", "sentencecase" ->
                    Character.isUpperCase(text.charAt(0))
                            && text.substring(1).equals(text.substring(1).toLowerCase());
            default -> true;
        };
    }

    static String caseDisplayName(String caseType) {
        return switch (caseType) {
            case "lower-case", "lowercase" -> "lower case";
            case "upper-case", "uppercase" -> "upper case";
            case "camel-case", "camelcase" -> "camel case";
            case "pascal-case", "pascalcase" -> "pascal case";
            case "kebab-case", "kebabcase" -> "kebab case";
            case "snake-case", "snakecase" -> "snake case";
            case "start-case", "startcase" -> "start case";
            case "sentence-case", "sentencecase" -> "sentence case";
            default -> caseType;
        };
    }
}
