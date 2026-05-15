package dev.kgidwani.komit.maven;

import dev.kgidwani.komit.core.git.ProcessGitOperations;
import dev.kgidwani.komit.core.hooks.HookInstallResult;
import dev.kgidwani.komit.core.hooks.HookManager;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Maven goal that installs Komit-managed Git hooks into the project's {@code .git/hooks} directory.
 */
@Mojo(name = "install-hooks")
public class InstallHooksMojo extends AbstractMojo {

    @Parameter(property = "basedir", defaultValue = "${project.basedir}", readonly = true)
    private String basedir;

    /** When {@code true}, skips this goal entirely. Set via {@code -Dkomit.skip=true}. */
    @Parameter(property = "komit.skip", defaultValue = "false")
    private boolean skip;

    /** {@inheritDoc} */
    @Override
    public void execute() {
        if (skip) {
            getLog().info("Komit is skipped (komit.skip=true).");
            return;
        }
        Path projectDir = Paths.get(basedir).toAbsolutePath().normalize();
        ProcessGitOperations gitOps = new ProcessGitOperations(projectDir);
        HookManager hookManager = new HookManager(gitOps, projectDir);

        var results = hookManager.installAll();
        for (var entry : results.entrySet()) {
            String name = entry.getKey().fileName();
            HookInstallResult result = entry.getValue();
            if (result instanceof HookInstallResult.Installed) {
                getLog().info("Installed " + name + " hook");
            } else if (result instanceof HookInstallResult.Updated) {
                getLog().info("Updated " + name + " hook");
            } else if (result instanceof HookInstallResult.ExistingHook) {
                getLog().warn("Skipped " + name + " — existing non-Komit hook found");
            } else if (result instanceof HookInstallResult.NotAGitRepo) {
                // Not a hard failure: builds run outside a Git working tree
                // (e.g. Docker images, CI tarballs) legitimately have no .git.
                getLog().warn("Not a git repository — skipping hook installation");
                return;
            }
        }
    }
}
