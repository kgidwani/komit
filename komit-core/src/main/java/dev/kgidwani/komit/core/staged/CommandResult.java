package dev.kgidwani.komit.core.staged;

/** Result of executing a single command on staged files, capturing the command, exit code, and combined output. */
public record CommandResult(
        String command,
        int exitCode,
        String output
) {
}
