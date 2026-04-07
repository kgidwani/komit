package dev.kgidwani.komit.cli;

import dev.kgidwani.komit.cli.commands.*;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

/**
 * Entry point for the Komit CLI application.
 * Dispatches to subcommands for commit validation, hook management, staged-file linting, and configuration.
 */
@Command(
        name = "komit",
        description = "JVM-native toolkit for commit conventions, staged-file linting, and Git hooks",
        versionProvider = VersionProvider.class,
        mixinStandardHelpOptions = true,
        subcommands = {
                CheckCommand.class,
                ValidateCommand.class,
                InstallHooksCommand.class,
                UninstallHooksCommand.class,
                RunStagedCommand.class,
                InitCommand.class,
                MigrateCommand.class
        }
)
public class KomitCli implements Runnable {

    @Spec
    CommandSpec spec;

    /** Prints usage information when invoked without a subcommand. */
    @Override
    public void run() {
        spec.commandLine().usage(spec.commandLine().getOut());
    }

    /** Parses arguments, executes the appropriate subcommand, and exits with its return code. */
    public static void main(String[] args) {
        CommandLine cmd = new CommandLine(new KomitCli());
        cmd.setExecutionExceptionHandler((ex, commandLine, parseResult) -> {
            commandLine.getErr().println("\u2716 " + ex.getMessage());
            return 1;
        });
        int exitCode = cmd.execute(args);
        System.exit(exitCode);
    }
}
