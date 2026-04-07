package dev.kgidwani.komit.core.hooks;

/**
 * Sealed result type representing the outcome of a Git hook installation attempt.
 * Possible outcomes are: newly installed, updated, skipped due to existing non-Komit hook, or not a Git repo.
 */
public sealed interface HookInstallResult
        permits HookInstallResult.Installed, HookInstallResult.Updated,
                HookInstallResult.ExistingHook, HookInstallResult.NotAGitRepo,
                HookInstallResult.Failed {

    record Installed() implements HookInstallResult {
    }

    record Updated() implements HookInstallResult {
    }

    record ExistingHook() implements HookInstallResult {
    }

    record NotAGitRepo() implements HookInstallResult {
    }

    record Failed(String reason) implements HookInstallResult {
    }

    HookInstallResult INSTALLED = new Installed();
    HookInstallResult UPDATED = new Updated();
    HookInstallResult EXISTING_HOOK = new ExistingHook();
    HookInstallResult NOT_A_GIT_REPO = new NotAGitRepo();
}
