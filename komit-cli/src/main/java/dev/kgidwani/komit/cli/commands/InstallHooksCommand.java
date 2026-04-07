package dev.kgidwani.komit.cli.commands;

import dev.kgidwani.komit.core.git.ProcessGitOperations;
import dev.kgidwani.komit.core.hooks.HookInstallResult;
import dev.kgidwani.komit.core.hooks.HookManager;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

import java.nio.file.Paths;
import java.util.concurrent.Callable;

/**
 * CLI command that installs Komit-managed Git hooks into the project's {@code .git/hooks} directory.
 */
@Command(
        name = "install-hooks",
        description = "Install Komit git hooks",
        mixinStandardHelpOptions = true
)
public class InstallHooksCommand implements Callable<Integer> {

    @Spec
    CommandSpec spec;

    /** {@inheritDoc} */
    @Override
    public Integer call() {
        var out = spec.commandLine().getOut();
        var err = spec.commandLine().getErr();
        var projectDir = Paths.get(".").toAbsolutePath().normalize();
        var gitOps = new ProcessGitOperations(projectDir);
        var hookManager = new HookManager(gitOps, projectDir);
        var results = hookManager.installAll();

        for (var entry : results.entrySet()) {
            String name = entry.getKey().fileName();
            HookInstallResult result = entry.getValue();
            if (result instanceof HookInstallResult.Installed) {
                out.println("\u2713 Installed " + name + " hook");
            } else if (result instanceof HookInstallResult.Updated) {
                out.println("\u2713 Updated " + name + " hook");
            } else if (result instanceof HookInstallResult.ExistingHook) {
                err.println("\u26A0 Skipped " + name + " \u2014 existing non-Komit hook found");
            } else if (result instanceof HookInstallResult.NotAGitRepo) {
                err.println("\u2716 Not a git repository");
                err.flush();
                return 1;
            }
        }
        out.flush();
        err.flush();
        return 0;
    }
}
