package dev.kgidwani.komit.core.git;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class ProcessGitOperationsTest {

    @TempDir Path tempDir;

    @Test void detectsGitRepository() throws Exception {
        new ProcessBuilder("git", "init").directory(tempDir.toFile()).start().waitFor();
        var gitOps = new ProcessGitOperations(tempDir);
        assertThat(gitOps.isGitRepository()).isTrue();
    }

    @Test void detectsNonGitDirectory() {
        var gitOps = new ProcessGitOperations(tempDir);
        assertThat(gitOps.isGitRepository()).isFalse();
    }

    @Test void getsGitDir() throws Exception {
        new ProcessBuilder("git", "init").directory(tempDir.toFile()).start().waitFor();
        var gitOps = new ProcessGitOperations(tempDir);
        var gitDir = gitOps.getGitDir();
        assertThat(gitDir).isNotNull();
        assertThat(gitDir.toString()).endsWith(".git");
    }

    @Test void returnsNullGitDirForNonRepo() {
        var gitOps = new ProcessGitOperations(tempDir);
        assertThat(gitOps.getGitDir()).isNull();
    }

    @Test void returnsEmptyListForNoStagedFiles() throws Exception {
        new ProcessBuilder("git", "init").directory(tempDir.toFile()).start().waitFor();
        var gitOps = new ProcessGitOperations(tempDir);
        assertThat(gitOps.getStagedFiles()).isEmpty();
    }

    @Test void returnsStagedFiles() throws Exception {
        new ProcessBuilder("git", "init").directory(tempDir.toFile()).start().waitFor();
        java.nio.file.Files.writeString(tempDir.resolve("test.txt"), "hello");
        new ProcessBuilder("git", "add", "test.txt").directory(tempDir.toFile()).start().waitFor();
        var gitOps = new ProcessGitOperations(tempDir);
        assertThat(gitOps.getStagedFiles()).contains("test.txt");
    }

    @Test void returnsNullCommitMessageForNoCommits() throws Exception {
        new ProcessBuilder("git", "init").directory(tempDir.toFile()).start().waitFor();
        var gitOps = new ProcessGitOperations(tempDir);
        assertThat(gitOps.getCommitMessage("HEAD")).isNull();
    }
}
