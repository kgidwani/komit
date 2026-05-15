package dev.kgidwani.komit.maven;

import dev.kgidwani.komit.core.Komit;
import dev.kgidwani.komit.core.git.ProcessGitOperations;
import dev.kgidwani.komit.core.report.StagedReportFormatter;
import dev.kgidwani.komit.core.staged.StagedFileRunner;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Maven goal that runs configured commands against staged files.
 * Fails the build if any command reports a failure.
 */
@Mojo(name = "run-staged")
public class RunStagedMojo extends AbstractMojo {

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
        var config = komit.loadConfig();

        if (config.staged().isEmpty()) {
            getLog().info("No staged file configuration found.");
            return;
        }

        ProcessGitOperations gitOps = new ProcessGitOperations(projectDir);
        StagedFileRunner runner = new StagedFileRunner(gitOps, projectDir);
        var results = runner.run(config.staged());
        boolean hasFailures = runner.hasFailures(results);

        StagedReportFormatter formatter = new StagedReportFormatter(false);
        String formatted = formatter.format(results, hasFailures);
        getLog().info(formatted);

        if (hasFailures) {
            throw new MojoFailureException("\n" + formatted);
        }
    }
}
