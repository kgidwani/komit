package dev.kgidwani.komit.cli.commands;

import dev.kgidwani.komit.core.Komit;
import dev.kgidwani.komit.core.git.ProcessGitOperations;
import dev.kgidwani.komit.core.report.ReportFormatter;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * CLI command that validates commit messages from Git history against configured rules.
 * When {@code --from} is specified, all commits in the range are validated;
 * otherwise only HEAD is checked.
 */
@Command(
        name = "validate",
        description = "Validate commits from git history",
        mixinStandardHelpOptions = true
)
public class ValidateCommand implements Callable<Integer> {

    @Spec
    CommandSpec spec;

    @Option(names = "--from", description = "Start ref (e.g., origin/main)")
    String from;

    @Option(names = "--to", description = "End ref (default: HEAD)")
    String to = "HEAD";

    @Option(names = "--no-color", description = "Disable color output")
    boolean noColor;

    /** {@inheritDoc} */
    @Override
    public Integer call() {
        var out = spec.commandLine().getOut();
        var err = spec.commandLine().getErr();
        Path projectDir = Paths.get(".").toAbsolutePath().normalize();
        Komit komit = new Komit(projectDir);
        ProcessGitOperations gitOps = new ProcessGitOperations(projectDir);

        List<String> messages;
        if (from != null) {
            messages = getCommitMessages(projectDir, from + ".." + to);
        } else {
            String msg = gitOps.getCommitMessage("HEAD");
            messages = msg != null ? List.of(msg) : List.of();
        }

        if (messages.isEmpty()) {
            out.println("No commits found to validate.");
            out.flush();
            return 0;
        }

        ReportFormatter formatter = new ReportFormatter(!noColor);
        boolean hasErrors = false;

        for (String message : messages) {
            var report = komit.validate(message);
            var target = report.isValid() ? out : err;
            target.print(formatter.format(report));
            if (!report.isValid()) hasErrors = true;
        }
        out.flush();
        err.flush();

        return hasErrors ? 1 : 0;
    }

    private List<String> getCommitMessages(Path projectDir, String range) {
        Process process = null;
        try {
            process = new ProcessBuilder("git", "log", range, "--format=%B---KOMIT_SEPARATOR---")
                    .directory(projectDir.toFile())
                    .redirectErrorStream(true)
                    .start();
            String output = new String(process.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            process.waitFor();
            return Arrays.stream(output.split("---KOMIT_SEPARATOR---"))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .toList();
        } catch (Exception e) {
            return List.of();
        } finally {
            if (process != null) process.destroy();
        }
    }
}
