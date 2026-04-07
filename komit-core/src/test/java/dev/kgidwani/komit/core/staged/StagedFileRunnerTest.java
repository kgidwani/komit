package dev.kgidwani.komit.core.staged;

import dev.kgidwani.komit.core.git.GitOperations;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class StagedFileRunnerTest {

    @TempDir Path tempDir;

    @Test void returnsEmptyForEmptyConfig() {
        var gitOps = mock(GitOperations.class);
        var runner = new StagedFileRunner(gitOps, tempDir);
        assertThat(runner.run(Map.of())).isEmpty();
    }

    @Test void returnsEmptyForNoStagedFiles() {
        var gitOps = mock(GitOperations.class);
        when(gitOps.getStagedFiles()).thenReturn(List.of());
        var runner = new StagedFileRunner(gitOps, tempDir);
        assertThat(runner.run(Map.of("*.java", List.of("echo")))).isEmpty();
    }

    @Test void hasFailuresDetectsFailure() {
        var results = List.of(new StagedRunResult("*.java", List.of("a.java"),
                List.of(new CommandResult("test", 1, "failed"))));
        var gitOps = mock(GitOperations.class);
        var runner = new StagedFileRunner(gitOps, tempDir);
        assertThat(runner.hasFailures(results)).isTrue();
    }

    @Test void hasFailuresReturnsFalseForSuccess() {
        var results = List.of(new StagedRunResult("*.java", List.of("a.java"),
                List.of(new CommandResult("test", 0, "ok"))));
        var gitOps = mock(GitOperations.class);
        var runner = new StagedFileRunner(gitOps, tempDir);
        assertThat(runner.hasFailures(results)).isFalse();
    }
}
