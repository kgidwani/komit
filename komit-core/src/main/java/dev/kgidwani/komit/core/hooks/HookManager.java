package dev.kgidwani.komit.core.hooks;

import dev.kgidwani.komit.core.git.GitOperations;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manages the installation, update, and removal of Git hooks for Komit.
 * Only modifies hooks that contain the {@link #KOMIT_MARKER}, leaving user-managed hooks untouched.
 */
public class HookManager {

    public static final String KOMIT_MARKER = "# Managed by Komit";

    private final GitOperations gitOps;
    private final Path projectDir;

    /**
     * @param gitOps     the Git operations provider for locating the {@code .git} directory
     * @param projectDir the root project directory
     */
    public HookManager(GitOperations gitOps, Path projectDir) {
        this.gitOps = gitOps;
        this.projectDir = projectDir;
    }

    /**
     * Installs or updates a single Git hook.
     * If a Komit-managed hook already exists, it is updated; if a non-Komit hook exists, it is left untouched.
     *
     * @param hookType the type of hook to install
     * @return the result indicating what action was taken
     */
    public HookInstallResult installHook(HookType hookType) {
        Path gitDir = gitOps.getGitDir();
        if (gitDir == null) return HookInstallResult.NOT_A_GIT_REPO;

        Path hooksDir = gitDir.resolve("hooks");
        try {
            Files.createDirectories(hooksDir);
        } catch (IOException e) {
            return new HookInstallResult.Failed("Could not create hooks directory: " + e.getMessage());
        }

        Path hookFile = hooksDir.resolve(hookType.fileName());

        if (Files.exists(hookFile)) {
            try {
                String content = Files.readString(hookFile);
                if (content.contains(KOMIT_MARKER)) {
                    Files.writeString(hookFile, generateHookScript(hookType));
                    return HookInstallResult.UPDATED;
                }
                return HookInstallResult.EXISTING_HOOK;
            } catch (IOException e) {
                return HookInstallResult.EXISTING_HOOK;
            }
        }

        try {
            Files.writeString(hookFile, generateHookScript(hookType));
            makeExecutable(hookFile);
            return HookInstallResult.INSTALLED;
        } catch (IOException e) {
            return new HookInstallResult.Failed("Could not write hook file: " + e.getMessage());
        }
    }

    /**
     * Removes a Komit-managed hook. Non-Komit hooks are not deleted.
     *
     * @param hookType the type of hook to uninstall
     * @return {@code true} if the hook was successfully removed
     */
    public boolean uninstallHook(HookType hookType) {
        Path gitDir = gitOps.getGitDir();
        if (gitDir == null) return false;

        Path hookFile = gitDir.resolve("hooks").resolve(hookType.fileName());

        if (!Files.exists(hookFile)) return false;

        try {
            String content = Files.readString(hookFile);
            if (!content.contains(KOMIT_MARKER)) return false;
            Files.delete(hookFile);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /** Returns {@code true} if the given hook type is currently installed and managed by Komit. */
    public boolean isInstalled(HookType hookType) {
        Path gitDir = gitOps.getGitDir();
        if (gitDir == null) return false;

        Path hookFile = gitDir.resolve("hooks").resolve(hookType.fileName());
        if (!Files.exists(hookFile)) return false;

        try {
            return Files.readString(hookFile).contains(KOMIT_MARKER);
        } catch (IOException e) {
            return false;
        }
    }

    /** Installs all supported hook types and returns a map of results. */
    public Map<HookType, HookInstallResult> installAll() {
        Map<HookType, HookInstallResult> results = new LinkedHashMap<>();
        for (HookType type : HookType.values()) {
            results.put(type, installHook(type));
        }
        return results;
    }

    /** Uninstalls all Komit-managed hooks and returns a map indicating success for each type. */
    public Map<HookType, Boolean> uninstallAll() {
        Map<HookType, Boolean> results = new LinkedHashMap<>();
        for (HookType type : HookType.values()) {
            results.put(type, uninstallHook(type));
        }
        return results;
    }

    private String generateHookScript(HookType hookType) {
        String command = switch (hookType) {
            case COMMIT_MSG -> "check \"$1\"";
            case PRE_COMMIT -> "run-staged";
        };

        return """
                #!/bin/sh
                %s — do not edit manually
                # https://github.com/kgidwani/komit
                
                # Auto-detect best invocation method
                if command -v komit >/dev/null 2>&1; then
                    komit %s
                elif [ -f "./gradlew" ]; then
                    ./gradlew komit%s --quiet
                elif [ -f "./mvnw" ]; then
                    ./mvnw -q komit:%s
                elif command -v gradle >/dev/null 2>&1; then
                    gradle komit%s --quiet
                elif command -v mvn >/dev/null 2>&1; then
                    mvn -q komit:%s
                else
                    echo "Komit: No suitable runner found. Install komit CLI or use Maven/Gradle."
                    exit 1
                fi
                exit $?
                """.formatted(
                KOMIT_MARKER,
                command,
                hookType.taskName(),
                hookType.mavenGoal(),
                hookType.taskName(),
                hookType.mavenGoal()
        );
    }

    private void makeExecutable(Path path) {
        try {
            Files.setPosixFilePermissions(path, PosixFilePermissions.fromString("rwxr-xr-x"));
        } catch (UnsupportedOperationException | IOException e) {
            // Windows or other OS - file may already be executable
        }
    }
}
