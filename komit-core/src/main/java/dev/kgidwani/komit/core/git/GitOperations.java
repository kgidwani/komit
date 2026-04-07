package dev.kgidwani.komit.core.git;

import java.nio.file.Path;
import java.util.List;

/** Abstraction over Git operations needed by Komit for repository inspection and staging. */
public interface GitOperations {

    /** Returns {@code true} if the working directory is inside a Git repository. */
    boolean isGitRepository();

    /** Returns the path to the {@code .git} directory, or {@code null} if not a Git repository. */
    Path getGitDir();

    /** Returns the list of files currently staged for commit (added, copied, modified, or renamed). */
    List<String> getStagedFiles();

    /**
     * Returns the commit message for the given ref.
     *
     * @param ref the Git ref (e.g. "HEAD")
     * @return the commit message, or {@code null} on failure
     */
    String getCommitMessage(String ref);

    /** Returns the commit message for HEAD. */
    default String getCommitMessage() {
        return getCommitMessage("HEAD");
    }

    /** Stages the given files using {@code git add}. */
    void stageFiles(List<String> files);
}
