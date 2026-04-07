package dev.kgidwani.komit.core.git;

/** Result of executing a Git command, capturing the exit code and standard output/error streams. */
public record GitResult(
        int exitCode,
        String stdout,
        String stderr
) {
}
