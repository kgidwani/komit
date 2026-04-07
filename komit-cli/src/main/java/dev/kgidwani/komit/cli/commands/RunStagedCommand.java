package dev.kgidwani.komit.cli.commands;

import dev.kgidwani.komit.core.Komit;
import dev.kgidwani.komit.core.git.ProcessGitOperations;
import dev.kgidwani.komit.core.report.StagedReportFormatter;
import dev.kgidwani.komit.core.staged.StagedFileRunner;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

import java.nio.file.Paths;
import java.util.concurrent.Callable;

/**
 * CLI command that runs configured commands against Git-staged files.
 * Returns exit code 1 if any command fails.
 */
@Command(
        name = "run-staged",
        description = "Run configured commands on staged files",
        mixinStandardHelpOptions = true
)
public class RunStagedCommand implements Callable<Integer> {

    @Spec
    CommandSpec spec;

    @Option(names = "--no-color", description = "Disable color output")
    boolean noColor;

    /** {@inheritDoc} */
    @Override
    public Integer call() {
        var out = spec.commandLine().getOut();
        var err = spec.commandLine().getErr();
        var projectDir = Paths.get(".").toAbsolutePath().normalize();
        var komit = new Komit(projectDir);
        var config = komit.loadConfig();

        if (config.staged().isEmpty()) {
            out.println("No staged file configuration found.");
            out.flush();
            return 0;
        }

        var gitOps = new ProcessGitOperations(projectDir);
        var runner = new StagedFileRunner(gitOps, projectDir);
        var results = runner.run(config.staged());
        boolean hasFailures = runner.hasFailures(results);

        var formatter = new StagedReportFormatter(!noColor);
        var target = hasFailures ? err : out;
        target.print(formatter.format(results, hasFailures));
        target.flush();

        return hasFailures ? 1 : 0;
    }
}
