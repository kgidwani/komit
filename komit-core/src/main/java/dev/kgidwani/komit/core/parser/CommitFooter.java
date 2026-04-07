package dev.kgidwani.komit.core.parser;

/**
 * Represents a footer entry in a conventional commit message, consisting of a token, value, and separator.
 */
public record CommitFooter(
        String token,
        String value,
        FooterSeparator separator
) {
}
