package dev.kgidwani.komit.maven;

import dev.kgidwani.komit.core.Komit;
import dev.kgidwani.komit.core.git.ProcessGitOperations;
import dev.kgidwani.komit.core.report.ReportFormatter;
import dev.kgidwani.komit.core.report.ValidationReport;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

/**
 * Maven goal that validates one or more commit messages from Git history.
 * When {@code from} is specified, all commits in the range are validated;
 * otherwise only HEAD is checked.
 */
@Mojo(name = "validate")
public class ValidateMojo extends AbstractMojo {

    @Parameter(property = "komit.from")
    private String from;

    @Parameter(property = "komit.to", defaultValue = "HEAD")
    private String to = "HEAD";

    @Parameter(property = "basedir", defaultValue = "${project.basedir}", readonly = true)
    private String basedir;

    /** When {@code true}, skips this goal entirely. Set via {@code -Dkomit.skip=true}. */
    @Parameter(property = "komit.skip", defaultValue = "false")
    private boolean skip;

    /** {@inheritDoc} */
    @Override
    public void execute() throws MojoFailureException {
        if (skip) {
            getLog().info("Komit is skipped (komit.skip=true).");
            return;
        }
        Path projectDir = Paths.get(basedir).toAbsolutePath().normalize();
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
            getLog().info("No commits found to validate.");
            return;
        }

        ReportFormatter formatter = new ReportFormatter(false);
        StringBuilder allReports = new StringBuilder();
        boolean hasErrors = false;

        for (String message : messages) {
            ValidationReport report = komit.validate(message);
            String formatted = formatter.format(report);
            getLog().info(formatted);
            if (!report.isValid()) {
                hasErrors = true;
                allReports.append(formatted);
            }
        }

        if (hasErrors) {
            throw new MojoFailureException("\n" + allReports);
        }
    }

    private List<String> getCommitMessages(Path projectDir, String range) throws MojoFailureException {
        Process process = null;
        try {
            process = new ProcessBuilder("git", "log", range, "--format=%B---KOMIT_SEPARATOR---")
                    .directory(projectDir.toFile())
                    .redirectErrorStream(true)
                    .start();
            String output = new String(process.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new MojoFailureException("Failed to read git log for range '%s': %s".formatted(range, output.trim()));
            }
            return Arrays.stream(output.split("---KOMIT_SEPARATOR---"))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .toList();
        } catch (MojoFailureException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new MojoFailureException("Git log execution was interrupted: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new MojoFailureException("Failed to execute git log: " + e.getMessage(), e);
        } finally {
            if (process != null) process.destroy();
        }
    }
}
