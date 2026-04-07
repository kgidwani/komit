package dev.kgidwani.komit.core.parser;

import java.util.List;

/**
 * Represents a fully parsed conventional commit, including its header, optional body, footers,
 * breaking change status, and the original raw message.
 */
public record ConventionalCommit(
        CommitHeader header,
        String body,
        List<CommitFooter> footers,
        boolean isBreakingChange,
        String rawMessage
) {
    public ConventionalCommit {
        footers = List.copyOf(footers);
    }
}
