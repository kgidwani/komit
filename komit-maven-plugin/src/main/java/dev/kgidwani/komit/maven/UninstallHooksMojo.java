package dev.kgidwani.komit.maven;

import dev.kgidwani.komit.core.git.ProcessGitOperations;
import dev.kgidwani.komit.core.hooks.HookManager;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Maven goal that removes all Komit-managed Git hooks from the project.
 */
@Mojo(name = "uninstall-hooks")
public class UninstallHooksMojo extends AbstractMojo {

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
        ProcessGitOperations gitOps = new ProcessGitOperations(projectDir);
        HookManager hookManager = new HookManager(gitOps, projectDir);

        var results = hookManager.uninstallAll();
        boolean anyFailed = false;
        for (var entry : results.entrySet()) {
            if (entry.getValue()) {
                getLog().info("Removed " + entry.getKey().fileName() + " hook");
            } else {
                getLog().warn(entry.getKey().fileName() + " hook not found or not managed by Komit");
                anyFailed = true;
            }
        }

        if (anyFailed) {
            throw new MojoFailureException("Some hooks could not be uninstalled");
        }
    }
}
