package dev.kgidwani.komit.maven;

import dev.kgidwani.komit.core.Komit;
import dev.kgidwani.komit.core.report.ReportFormatter;
import dev.kgidwani.komit.core.report.ValidationReport;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Maven goal that validates a single commit message against configured Komit rules.
 * Fails the build if the message does not conform.
 */
@Mojo(name = "check")
public class CheckMojo extends AbstractMojo {

    @Parameter(property = "komit.message", required = true)
    private String message;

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

        ValidationReport report = komit.validate(message);
        ReportFormatter formatter = new ReportFormatter(false);
        String formatted = formatter.format(report);
        getLog().info(formatted);

        if (!report.isValid()) {
            throw new MojoFailureException("\n" + formatted);
        }
    }
}
