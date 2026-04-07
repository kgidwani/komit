package dev.kgidwani.komit.core.staged;

import java.util.List;

/** Result of running staged file commands for a single glob pattern, including matched files and command outcomes. */
public record StagedRunResult(
        String pattern,
        List<String> matchedFiles,
        List<CommandResult> commandResults
) {
    public StagedRunResult {
        matchedFiles = List.copyOf(matchedFiles);
        commandResults = List.copyOf(commandResults);
    }
}
