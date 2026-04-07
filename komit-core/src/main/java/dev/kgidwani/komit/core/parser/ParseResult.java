package dev.kgidwani.komit.core.parser;

/**
 * Sealed result type for conventional commit parsing, representing either a successful parse or a failure with an error message.
 */
public sealed interface ParseResult permits ParseResult.Success, ParseResult.Failure {

    /** A successful parse result containing the parsed {@link ConventionalCommit}. */
    record Success(ConventionalCommit commit) implements ParseResult {
    }

    /** A failed parse result containing a human-readable error description. */
    record Failure(String error) implements ParseResult {
    }
}
