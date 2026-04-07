package dev.kgidwani.komit.core.integration;

import dev.kgidwani.komit.core.git.GitOperations;
import dev.kgidwani.komit.core.git.ProcessGitOperations;
import dev.kgidwani.komit.core.hooks.HookInstallResult;
import dev.kgidwani.komit.core.hooks.HookManager;
import dev.kgidwani.komit.core.hooks.HookType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for HookManager using real file system operations.
 * Each test initializes a git repository in a temp directory and exercises
 * hook install/uninstall operations against the real file system.
 */
@DisplayName("Hook Manager Integration Tests")
class HookManagerIT {

    @Nested
    @DisplayName("Install commit-msg hook")
    class InstallCommitMsgHook {

        @Test
        @DisplayName("Install commit-msg hook in fresh git repo -- file exists")
        void installCommitMsgHookFileExists(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            HookInstallResult result = manager.installHook(HookType.COMMIT_MSG);

            assertThat(result).isInstanceOf(HookInstallResult.Installed.class);

            Path hookFile = tempDir.resolve(".git/hooks/commit-msg");
            assertThat(hookFile).exists();
        }

        @Test
        @DisplayName("Install commit-msg hook -- file is executable")
        void installCommitMsgHookIsExecutable(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            manager.installHook(HookType.COMMIT_MSG);

            Path hookFile = tempDir.resolve(".git/hooks/commit-msg");
            Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(hookFile);
            assertThat(permissions).contains(
                    PosixFilePermission.OWNER_EXECUTE,
                    PosixFilePermission.GROUP_EXECUTE,
                    PosixFilePermission.OTHERS_EXECUTE
            );
        }

        @Test
        @DisplayName("Install commit-msg hook -- contains expected shebang line")
        void installCommitMsgHookContainsShebang(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            manager.installHook(HookType.COMMIT_MSG);

            Path hookFile = tempDir.resolve(".git/hooks/commit-msg");
            String content = Files.readString(hookFile);
            assertThat(content).startsWith("#!/bin/sh");
        }

        @Test
        @DisplayName("Install commit-msg hook -- contains Komit marker")
        void installCommitMsgHookContainsMarker(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            manager.installHook(HookType.COMMIT_MSG);

            Path hookFile = tempDir.resolve(".git/hooks/commit-msg");
            String content = Files.readString(hookFile);
            assertThat(content).contains(HookManager.KOMIT_MARKER);
        }

        @Test
        @DisplayName("Install commit-msg hook -- contains check command with $1 arg")
        void installCommitMsgHookContainsCheckCommand(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            manager.installHook(HookType.COMMIT_MSG);

            Path hookFile = tempDir.resolve(".git/hooks/commit-msg");
            String content = Files.readString(hookFile);
            assertThat(content).contains("check \"$1\"");
        }
    }

    @Nested
    @DisplayName("Install pre-commit hook")
    class InstallPreCommitHook {

        @Test
        @DisplayName("Install pre-commit hook -- file exists with correct content")
        void installPreCommitHookFileExists(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            HookInstallResult result = manager.installHook(HookType.PRE_COMMIT);

            assertThat(result).isInstanceOf(HookInstallResult.Installed.class);

            Path hookFile = tempDir.resolve(".git/hooks/pre-commit");
            assertThat(hookFile).exists();

            String content = Files.readString(hookFile);
            assertThat(content).startsWith("#!/bin/sh");
            assertThat(content).contains(HookManager.KOMIT_MARKER);
            assertThat(content).contains("run-staged");
        }
    }

    @Nested
    @DisplayName("Uninstall hook")
    class UninstallHook {

        @Test
        @DisplayName("Uninstall previously installed hook -- file is removed")
        void uninstallRemovesFile(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            manager.installHook(HookType.COMMIT_MSG);
            Path hookFile = tempDir.resolve(".git/hooks/commit-msg");
            assertThat(hookFile).exists();

            boolean removed = manager.uninstallHook(HookType.COMMIT_MSG);

            assertThat(removed).isTrue();
            assertThat(hookFile).doesNotExist();
        }

        @Test
        @DisplayName("Uninstall when no hook exists -- returns false")
        void uninstallWhenNoHookExists(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            boolean removed = manager.uninstallHook(HookType.COMMIT_MSG);

            assertThat(removed).isFalse();
        }

        @Test
        @DisplayName("Uninstall non-komit hook -- returns false and file is preserved")
        void uninstallNonKomitHookPreservesFile(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            // Manually create a non-komit hook
            Path hooksDir = tempDir.resolve(".git/hooks");
            Files.createDirectories(hooksDir);
            Path hookFile = hooksDir.resolve("commit-msg");
            Files.writeString(hookFile, "#!/bin/sh\necho 'custom hook'");

            boolean removed = manager.uninstallHook(HookType.COMMIT_MSG);

            assertThat(removed).isFalse();
            assertThat(hookFile).exists();
        }
    }

    @Nested
    @DisplayName("Existing hook scenarios")
    class ExistingHookScenarios {

        @Test
        @DisplayName("Install when non-komit hook already exists -- returns ExistingHook")
        void installWithExistingNonKomitHook(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            // Create a non-komit hook manually
            Path hooksDir = tempDir.resolve(".git/hooks");
            Files.createDirectories(hooksDir);
            Path hookFile = hooksDir.resolve("commit-msg");
            Files.writeString(hookFile, "#!/bin/sh\necho 'custom hook'\nexit 0");

            HookInstallResult result = manager.installHook(HookType.COMMIT_MSG);

            assertThat(result).isInstanceOf(HookInstallResult.ExistingHook.class);

            // Original content should be preserved
            String content = Files.readString(hookFile);
            assertThat(content).contains("custom hook");
            assertThat(content).doesNotContain(HookManager.KOMIT_MARKER);
        }

        @Test
        @DisplayName("Install when komit hook already exists -- returns Updated")
        void installWithExistingKomitHook(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            // Install once
            HookInstallResult firstResult = manager.installHook(HookType.COMMIT_MSG);
            assertThat(firstResult).isInstanceOf(HookInstallResult.Installed.class);

            // Install again -- should update
            HookInstallResult secondResult = manager.installHook(HookType.COMMIT_MSG);
            assertThat(secondResult).isInstanceOf(HookInstallResult.Updated.class);

            // File should still contain Komit marker
            Path hookFile = tempDir.resolve(".git/hooks/commit-msg");
            String content = Files.readString(hookFile);
            assertThat(content).contains(HookManager.KOMIT_MARKER);
        }
    }

    @Nested
    @DisplayName("Not a git repo")
    class NotAGitRepo {

        @Test
        @DisplayName("Install hook outside git repo -- returns NotAGitRepo")
        void installOutsideGitRepo(@TempDir Path tempDir) {
            // Do NOT init git repo -- tempDir is just an empty directory
            HookManager manager = createHookManager(tempDir);

            HookInstallResult result = manager.installHook(HookType.COMMIT_MSG);

            assertThat(result).isInstanceOf(HookInstallResult.NotAGitRepo.class);
        }

        @Test
        @DisplayName("Uninstall hook outside git repo -- returns false")
        void uninstallOutsideGitRepo(@TempDir Path tempDir) {
            HookManager manager = createHookManager(tempDir);

            boolean removed = manager.uninstallHook(HookType.COMMIT_MSG);

            assertThat(removed).isFalse();
        }

        @Test
        @DisplayName("isInstalled outside git repo -- returns false")
        void isInstalledOutsideGitRepo(@TempDir Path tempDir) {
            HookManager manager = createHookManager(tempDir);

            boolean installed = manager.isInstalled(HookType.COMMIT_MSG);

            assertThat(installed).isFalse();
        }
    }

    @Nested
    @DisplayName("isInstalled checks")
    class IsInstalledChecks {

        @Test
        @DisplayName("isInstalled returns true after installing hook")
        void isInstalledAfterInstall(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            manager.installHook(HookType.COMMIT_MSG);

            assertThat(manager.isInstalled(HookType.COMMIT_MSG)).isTrue();
        }

        @Test
        @DisplayName("isInstalled returns false after uninstalling hook")
        void isInstalledAfterUninstall(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            manager.installHook(HookType.COMMIT_MSG);
            manager.uninstallHook(HookType.COMMIT_MSG);

            assertThat(manager.isInstalled(HookType.COMMIT_MSG)).isFalse();
        }

        @Test
        @DisplayName("isInstalled returns false for non-komit hook")
        void isInstalledForNonKomitHook(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            Path hooksDir = tempDir.resolve(".git/hooks");
            Files.createDirectories(hooksDir);
            Files.writeString(hooksDir.resolve("commit-msg"), "#!/bin/sh\necho 'custom'");

            assertThat(manager.isInstalled(HookType.COMMIT_MSG)).isFalse();
        }
    }

    @Nested
    @DisplayName("Install all hooks")
    class InstallAllHooks {

        @Test
        @DisplayName("installAll installs both commit-msg and pre-commit hooks")
        void installAllInstallsBothHooks(@TempDir Path tempDir) throws Exception {
            initGitRepo(tempDir);
            HookManager manager = createHookManager(tempDir);

            var results = manager.installAll();

            assertThat(results).containsKey(HookType.COMMIT_MSG);
            assertThat(results).containsKey(HookType.PRE_COMMIT);
            assertThat(results.get(HookType.COMMIT_MSG)).isInstanceOf(HookInstallResult.Installed.class);
            assertThat(results.get(HookType.PRE_COMMIT)).isInstanceOf(HookInstallResult.Installed.class);

            assertThat(tempDir.resolve(".git/hooks/commit-msg")).exists();
            assertThat(tempDir.resolve(".git/hooks/pre-commit")).exists();
        }
    }

    private void initGitRepo(Path dir) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder("git", "init")
                .directory(dir.toFile())
                .redirectErrorStream(true);
        Process process = pb.start();
        process.getInputStream().readAllBytes();
        int exitCode = process.waitFor();
        assertThat(exitCode).as("git init should succeed").isZero();
    }

    private HookManager createHookManager(Path projectDir) {
        GitOperations gitOps = new ProcessGitOperations(projectDir);
        return new HookManager(gitOps, projectDir);
    }
}
