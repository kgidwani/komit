package dev.kgidwani.komit.core.parser;

/**
 * Represents the parsed header of a conventional commit message, containing the type, optional scope,
 * description, and whether the commit introduces a breaking change (via the {@code !} marker).
 */
public record CommitHeader(
        String type,
        String scope,
        String description,
        boolean isBreaking
) {
}
