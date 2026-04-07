package dev.kgidwani.komit.core.staged;

import dev.kgidwani.komit.core.git.GitOperations;

import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Runs configured commands against staged files matching glob patterns.
 * After all commands succeed for a pattern, the matched files are automatically re-staged.
 */
public class StagedFileRunner {

    private final GitOperations gitOps;
    private final Path projectDir;

    /**
     * @param gitOps     the Git operations provider for querying staged files and re-staging
     * @param projectDir the root project directory for command execution
     */
    public StagedFileRunner(GitOperations gitOps, Path projectDir) {
        this.gitOps = gitOps;
        this.projectDir = projectDir;
    }

    /**
     * Runs commands for each glob pattern against the currently staged files.
     * Commands for a pattern stop on the first failure.
     *
     * @param stagedConfig a map of glob patterns to command lists
     * @return the results for each pattern, including matched files and command outcomes
     */
    public List<StagedRunResult> run(Map<String, List<String>> stagedConfig) {
        if (stagedConfig.isEmpty()) return List.of();

        List<String> stagedFiles = gitOps.getStagedFiles();
        if (stagedFiles.isEmpty()) return List.of();

        List<StagedRunResult> results = new ArrayList<>();

        for (var entry : stagedConfig.entrySet()) {
            String pattern = entry.getKey();
            List<String> commands = entry.getValue();

            List<String> matchedFiles = stagedFiles.stream()
                    .filter(f -> matchGlob(f, pattern))
                    .toList();

            if (matchedFiles.isEmpty()) {
                results.add(new StagedRunResult(pattern, List.of(), List.of()));
                continue;
            }

            List<CommandResult> commandResults = new ArrayList<>();
            for (String command : commands) {
                CommandResult result = executeCommand(command, matchedFiles);
                commandResults.add(result);
                if (result.exitCode() != 0) break;
            }

            List<String> filesToRestage = matchedFiles.stream()
                    .filter(this::fileExists)
                    .toList();
            if (!filesToRestage.isEmpty() && commandResults.stream().allMatch(r -> r.exitCode() == 0)) {
                gitOps.stageFiles(filesToRestage);
            }

            results.add(new StagedRunResult(pattern, matchedFiles, commandResults));
        }

        return Collections.unmodifiableList(results);
    }

    /** Returns {@code true} if any command in the results exited with a non-zero code. */
    public boolean hasFailures(List<StagedRunResult> results) {
        return results.stream()
                .flatMap(r -> r.commandResults().stream())
                .anyMatch(cr -> cr.exitCode() != 0);
    }

    private boolean matchGlob(String filePath, String pattern) {
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + pattern);
        Path path = Path.of(filePath);
        return matcher.matches(path) || matcher.matches(path.getFileName());
    }

    private CommandResult executeCommand(String command, List<String> files) {
        Process process = null;
        try {
            List<String> args = new ArrayList<>();
            args.add("sh");
            args.add("-c");
            args.add(command + " \"$@\"");
            args.add("--");
            args.addAll(files);
            process = new ProcessBuilder(args)
                    .directory(projectDir.toFile())
                    .redirectErrorStream(true)
                    .start();

            String output = new String(process.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            boolean completed = process.waitFor(5, TimeUnit.MINUTES);
            if (!completed) {
                process.destroyForcibly();
                return new CommandResult(command, -1, "Command timed out after 5 minutes");
            }

            return new CommandResult(command, process.exitValue(), output);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new CommandResult(command, -1, "Command was interrupted");
        } catch (Exception e) {
            return new CommandResult(command, -1, e.getMessage());
        } finally {
            if (process != null) process.destroy();
        }
    }

    private boolean fileExists(String file) {
        return projectDir.resolve(file).toFile().exists();
    }
}
