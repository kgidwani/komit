package dev.kgidwani.komit.cli.commands;

import dev.kgidwani.komit.core.Komit;
import dev.kgidwani.komit.core.report.ReportFormatter;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Callable;

/**
 * CLI command that validates a commit message string or file against configured Komit rules.
 * Returns exit code 0 on success, 1 on validation failure.
 */
@Command(
        name = "check",
        description = "Validate a commit message against configured rules",
        mixinStandardHelpOptions = true
)
public class CheckCommand implements Callable<Integer> {

    @Spec
    CommandSpec spec;

    @Parameters(index = "0", description = "Commit message string or path to commit message file")
    String messageOrFile;

    @Option(names = "--no-color", description = "Disable color output")
    boolean noColor;

    /** {@inheritDoc} */
    @Override
    public Integer call() {
        Path projectDir = Paths.get(".").toAbsolutePath().normalize();
        Komit komit = new Komit(projectDir);

        String message = resolveMessage(messageOrFile);
        var report = komit.validate(message);
        var formatter = new ReportFormatter(!noColor);

        var target = report.isValid() ? spec.commandLine().getOut() : spec.commandLine().getErr();
        target.print(formatter.format(report));
        target.flush();

        return report.isValid() ? 0 : 1;
    }

    private String resolveMessage(String input) {
        Path path = Path.of(input);
        if (Files.exists(path) && Files.isRegularFile(path)) {
            try {
                return Files.readString(path).stripTrailing();
            } catch (Exception e) {
                throw new RuntimeException("Failed to read commit message file '%s': %s".formatted(path, e.getMessage()), e);
            }
        }
        return input;
    }
}
