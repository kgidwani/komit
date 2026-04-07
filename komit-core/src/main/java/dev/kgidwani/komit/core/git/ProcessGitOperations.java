package dev.kgidwani.komit.core.git;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** {@link GitOperations} implementation that invokes the {@code git} CLI via {@link ProcessBuilder}. */
public class ProcessGitOperations implements GitOperations {

    private final Path workDir;

    /**
     * @param workDir the working directory for Git commands
     */
    public ProcessGitOperations(Path workDir) {
        this.workDir = workDir;
    }

    /** Creates an instance using the current directory as the working directory. */
    public ProcessGitOperations() {
        this(Paths.get("."));
    }

    @Override
    public boolean isGitRepository() {
        return runGit("rev-parse", "--git-dir").exitCode() == 0;
    }

    @Override
    public Path getGitDir() {
        GitResult result = runGit("rev-parse", "--git-dir");
        if (result.exitCode() != 0) return null;
        String gitDir = result.stdout().trim();
        return workDir.resolve(gitDir).normalize();
    }

    @Override
    public List<String> getStagedFiles() {
        GitResult result = runGit("diff", "--cached", "--name-only", "--diff-filter=ACMR");
        if (result.exitCode() != 0) return List.of();
        return result.stdout().lines()
                .filter(line -> !line.isBlank())
                .toList();
    }

    @Override
    public String getCommitMessage(String ref) {
        GitResult result = runGit("log", "-1", "--format=%B", ref);
        if (result.exitCode() != 0) return null;
        return result.stdout().stripTrailing();
    }

    @Override
    public void stageFiles(List<String> files) {
        if (files.isEmpty()) return;
        List<String> args = new ArrayList<>();
        args.add("add");
        args.addAll(files);
        runGit(args.toArray(new String[0]));
    }

    private GitResult runGit(String... args) {
        Process process = null;
        try {
            List<String> command = new ArrayList<>();
            command.add("git");
            command.addAll(Arrays.asList(args));

            process = new ProcessBuilder(command)
                    .directory(workDir.toFile())
                    .redirectErrorStream(false)
                    .start();

            String stdout = new String(process.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            String stderr = new String(process.getErrorStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            boolean completed = process.waitFor(30, TimeUnit.SECONDS);
            if (!completed) {
                process.destroyForcibly();
                return new GitResult(-1, "", "git command timed out after 30 seconds");
            }
            int exitCode = process.exitValue();

            return new GitResult(exitCode, stdout, stderr);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new GitResult(-1, "", "git command was interrupted");
        } catch (Exception e) {
            return new GitResult(-1, "", e.getMessage());
        } finally {
            if (process != null) process.destroy();
        }
    }
}
