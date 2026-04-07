package dev.kgidwani.komit.maven;

import dev.kgidwani.komit.core.git.ProcessGitOperations;
import dev.kgidwani.komit.core.hooks.HookManager;
import org.apache.maven.plugin.AbstractMojo;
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

    /** {@inheritDoc} */
    @Override
    public void execute() {
        Path projectDir = Paths.get(basedir).toAbsolutePath().normalize();
        ProcessGitOperations gitOps = new ProcessGitOperations(projectDir);
        HookManager hookManager = new HookManager(gitOps, projectDir);

        var results = hookManager.uninstallAll();
        for (var entry : results.entrySet()) {
            if (entry.getValue()) {
                getLog().info("Removed " + entry.getKey().fileName() + " hook");
            } else {
                getLog().warn(entry.getKey().fileName() + " hook not found or not managed by Komit");
            }
        }
    }
}
