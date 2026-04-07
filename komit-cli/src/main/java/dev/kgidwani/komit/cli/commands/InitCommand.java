package dev.kgidwani.komit.cli.commands;

import dev.kgidwani.komit.core.git.ProcessGitOperations;
import dev.kgidwani.komit.core.hooks.HookInstallResult;
import dev.kgidwani.komit.core.hooks.HookManager;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.Callable;

/**
 * CLI command that initializes a new {@code .komit.yml} configuration file in the current project.
 * Optionally installs Git hooks as part of the initialization.
 */
@Command(
        name = "init",
        description = "Initialize Komit configuration",
        mixinStandardHelpOptions = true
)
public class InitCommand implements Callable<Integer> {

    @Spec
    CommandSpec spec;

    @Option(names = "--preset", description = "Preset to use (default: conventional)")
    String preset = "conventional";

    @Option(names = "--install-hooks", description = "Also install git hooks")
    boolean installHooks;

    /** {@inheritDoc} */
    @Override
    public Integer call() {
        var out = spec.commandLine().getOut();
        var err = spec.commandLine().getErr();
        var projectDir = Paths.get(".").toAbsolutePath().normalize();
        var configFile = projectDir.resolve(".komit.yml");

        if (Files.exists(configFile)) {
            err.println("\u26A0 .komit.yml already exists");
            err.flush();
            return 1;
        }

        try {
            String content = generateConfig(preset);
            Files.writeString(configFile, content);
            out.println("\u2713 Created .komit.yml with '" + preset + "' preset");

            if (installHooks) {
                var gitOps = new ProcessGitOperations(projectDir);
                var hookManager = new HookManager(gitOps, projectDir);
                var results = hookManager.installAll();
                for (var entry : results.entrySet()) {
                    HookInstallResult result = entry.getValue();
                    String name = entry.getKey().fileName();
                    if (result instanceof HookInstallResult.Installed) {
                        out.println("\u2713 Installed " + name + " hook");
                    } else if (result instanceof HookInstallResult.Updated) {
                        out.println("\u2713 Updated " + name + " hook");
                    } else if (result instanceof HookInstallResult.ExistingHook) {
                        err.println("\u26A0 Skipped " + name);
                    } else if (result instanceof HookInstallResult.NotAGitRepo) {
                        err.println("\u26A0 Not a git repository \u2014 hooks not installed");
                    }
                }
            }
            out.flush();
            err.flush();
            return 0;
        } catch (Exception e) {
            err.println("\u2716 Error: " + e.getMessage());
            err.flush();
            return 1;
        }
    }

    private String generateConfig(String preset) {
        return """
                # Komit configuration
                # https://github.com/kgidwani/komit
                
                extends:
                  - %s
                
                # Override rules from the preset:
                # rules:
                #   header-max-length: [2, "always", 120]
                
                # Configure hooks:
                # hooks:
                #   commit-msg: true
                #   pre-commit: true
                
                # Run commands on staged files (lint-staged equivalent):
                # staged:
                #   "*.kt":
                #     - ktlint --format
                #   "*.java":
                #     - google-java-format --replace
                """.formatted(preset);
    }
}
