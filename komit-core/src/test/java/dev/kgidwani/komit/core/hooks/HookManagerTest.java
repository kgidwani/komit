package dev.kgidwani.komit.core.hooks;

import dev.kgidwani.komit.core.git.GitOperations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HookManagerTest {

    @TempDir Path tempDir;
    GitOperations gitOps;
    HookManager hookManager;
    Path gitDir;

    @BeforeEach
    void setUp() throws Exception {
        gitDir = tempDir.resolve(".git");
        Files.createDirectories(gitDir.resolve("hooks"));
        gitOps = mock(GitOperations.class);
        when(gitOps.getGitDir()).thenReturn(gitDir);
        hookManager = new HookManager(gitOps, tempDir);
    }

    @Test void installsCommitMsgHook() {
        var result = hookManager.installHook(HookType.COMMIT_MSG);
        assertThat(result).isInstanceOf(HookInstallResult.Installed.class);
        assertThat(Files.exists(gitDir.resolve("hooks/commit-msg"))).isTrue();
    }

    @Test void installsPreCommitHook() {
        var result = hookManager.installHook(HookType.PRE_COMMIT);
        assertThat(result).isInstanceOf(HookInstallResult.Installed.class);
        assertThat(Files.exists(gitDir.resolve("hooks/pre-commit"))).isTrue();
    }

    @Test void hookContainsKomitMarker() throws Exception {
        hookManager.installHook(HookType.COMMIT_MSG);
        var content = Files.readString(gitDir.resolve("hooks/commit-msg"));
        assertThat(content).contains(HookManager.KOMIT_MARKER);
    }

    @Test void returnsExistingHookForNonKomitHook() throws Exception {
        Files.writeString(gitDir.resolve("hooks/commit-msg"), "#!/bin/sh\necho custom");
        var result = hookManager.installHook(HookType.COMMIT_MSG);
        assertThat(result).isInstanceOf(HookInstallResult.ExistingHook.class);
    }

    @Test void updatesExistingKomitHook() throws Exception {
        Files.writeString(gitDir.resolve("hooks/commit-msg"), "#!/bin/sh\n" + HookManager.KOMIT_MARKER + "\nold content");
        var result = hookManager.installHook(HookType.COMMIT_MSG);
        assertThat(result).isInstanceOf(HookInstallResult.Updated.class);
    }

    @Test void uninstallsKomitHook() throws Exception {
        hookManager.installHook(HookType.COMMIT_MSG);
        assertThat(hookManager.uninstallHook(HookType.COMMIT_MSG)).isTrue();
        assertThat(Files.exists(gitDir.resolve("hooks/commit-msg"))).isFalse();
    }

    @Test void doesNotUninstallNonKomitHook() throws Exception {
        Files.writeString(gitDir.resolve("hooks/commit-msg"), "#!/bin/sh\necho custom");
        assertThat(hookManager.uninstallHook(HookType.COMMIT_MSG)).isFalse();
    }

    @Test void isInstalledReturnsTrueForKomitHook() {
        hookManager.installHook(HookType.COMMIT_MSG);
        assertThat(hookManager.isInstalled(HookType.COMMIT_MSG)).isTrue();
    }

    @Test void isInstalledReturnsFalseForNoHook() {
        assertThat(hookManager.isInstalled(HookType.COMMIT_MSG)).isFalse();
    }

    @Test void installAllInstallsBothHooks() {
        var results = hookManager.installAll();
        assertThat(results).hasSize(2);
        assertThat(results.get(HookType.COMMIT_MSG)).isInstanceOf(HookInstallResult.Installed.class);
        assertThat(results.get(HookType.PRE_COMMIT)).isInstanceOf(HookInstallResult.Installed.class);
    }

    @Test void returnsNotAGitRepoWhenNoGitDir() {
        when(gitOps.getGitDir()).thenReturn(null);
        var result = hookManager.installHook(HookType.COMMIT_MSG);
        assertThat(result).isInstanceOf(HookInstallResult.NotAGitRepo.class);
    }

    @Test void hookScriptContainsCommand() throws Exception {
        hookManager.installHook(HookType.COMMIT_MSG);
        var content = Files.readString(gitDir.resolve("hooks/commit-msg"));
        assertThat(content).contains("komit check");
    }
}
