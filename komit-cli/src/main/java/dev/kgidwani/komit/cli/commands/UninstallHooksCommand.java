package dev.kgidwani.komit.cli.commands;

import dev.kgidwani.komit.core.git.ProcessGitOperations;
import dev.kgidwani.komit.core.hooks.HookManager;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

import java.nio.file.Paths;
import java.util.concurrent.Callable;

/**
 * CLI command that removes all Komit-managed Git hooks from the project.
 */
@Command(
        name = "uninstall-hooks",
        description = "Remove Komit git hooks",
        mixinStandardHelpOptions = true
)
public class UninstallHooksCommand implements Callable<Integer> {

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
        var results = hookManager.uninstallAll();

        for (var entry : results.entrySet()) {
            if (entry.getValue()) {
                out.println("\u2713 Removed " + entry.getKey().fileName() + " hook");
            } else {
                err.println("\u26A0 " + entry.getKey().fileName() + " hook not found or not managed by Komit");
            }
        }
        out.flush();
        err.flush();
        return 0;
    }
}
