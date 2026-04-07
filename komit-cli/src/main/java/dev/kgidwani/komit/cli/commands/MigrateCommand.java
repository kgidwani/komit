package dev.kgidwani.komit.cli.commands;

import dev.kgidwani.komit.core.config.ConfigLoader;
import dev.kgidwani.komit.core.config.KomitConfig;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * CLI command that migrates existing commitlint and/or lint-staged configuration into a {@code .komit.yml} file.
 * Auto-detects the source format when {@code --from} is not specified.
 */
@Command(
        name = "migrate",
        description = "Migrate from commitlint/lint-staged to .komit.yml",
        mixinStandardHelpOptions = true
)
public class MigrateCommand implements Callable<Integer> {

    @Spec
    CommandSpec spec;

    @Option(names = "--from", description = "Source to migrate from: commitlint, lint-staged, or both (default: auto-detect)")
    String from;

    /** {@inheritDoc} */
    @Override
    public Integer call() {
        var out = spec.commandLine().getOut();
        var err = spec.commandLine().getErr();
        var projectDir = Paths.get(".").toAbsolutePath().normalize();
        var komitFile = projectDir.resolve(".komit.yml");

        if (Files.exists(komitFile)) {
            err.println("\u26A0 .komit.yml already exists. Remove it first to migrate.");
            err.flush();
            return 1;
        }

        String source = from != null ? from : detectSource(projectDir);
        if (source == null) {
            err.println("\u2716 No commitlint or lint-staged config found to migrate from.");
            err.flush();
            return 1;
        }

        try {
            var config = new ConfigLoader(projectDir).load();
            String yamlContent = generateKomitYaml(config);
            Files.writeString(komitFile, yamlContent);
            out.println("\u2713 Created .komit.yml from " + source + " config");
            out.println("  You can now remove the old config file(s).");
            out.flush();
            return 0;
        } catch (Exception e) {
            err.println("\u2716 Error: " + e.getMessage());
            err.flush();
            return 1;
        }
    }

    private String detectSource(Path projectDir) {
        boolean hasCommitlint = ConfigLoader.COMMITLINT_FILES.stream()
                .anyMatch(f -> Files.exists(projectDir.resolve(f)));
        boolean hasLintStaged = ConfigLoader.LINTSTAGED_FILES.stream()
                .anyMatch(f -> Files.exists(projectDir.resolve(f)));
        if (hasCommitlint && hasLintStaged) return "commitlint + lint-staged";
        if (hasCommitlint) return "commitlint";
        if (hasLintStaged) return "lint-staged";
        return null;
    }

    private String generateKomitYaml(KomitConfig config) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Komit configuration (migrated)\n");
        sb.append("# https://github.com/kgidwani/komit\n\n");

        if (!config.extends_().isEmpty()) {
            sb.append("extends:\n");
            config.extends_().forEach(e -> sb.append("  - ").append(e).append('\n'));
            sb.append('\n');
        }

        if (!config.rules().isEmpty()) {
            sb.append("rules:\n");
            config.rules().entrySet().stream()
                    .sorted(java.util.Map.Entry.comparingByKey())
                    .forEach(entry -> {
                        String id = entry.getKey();
                        var rc = entry.getValue();
                        int severity = rc.severity().ordinal();
                        String applicability = rc.applicability().name().toLowerCase();
                        if (rc.value() != null) {
                            sb.append("  %s: [%d, \"%s\", %s]\n".formatted(id, severity, applicability, formatValue(rc.value())));
                        } else {
                            sb.append("  %s: [%d, \"%s\"]\n".formatted(id, severity, applicability));
                        }
                    });
            sb.append('\n');
        }

        if (!config.staged().isEmpty()) {
            sb.append("staged:\n");
            for (var entry : config.staged().entrySet()) {
                List<String> commands = entry.getValue();
                if (commands.size() == 1) {
                    sb.append("  \"%s\": %s\n".formatted(entry.getKey(), commands.get(0)));
                } else {
                    sb.append("  \"%s\":\n".formatted(entry.getKey()));
                    commands.forEach(c -> sb.append("    - ").append(c).append('\n'));
                }
            }
            sb.append('\n');
        }

        return sb.toString();
    }

    private String formatValue(Object value) {
        if (value instanceof List<?> list) return "[%s]".formatted(
                list.stream().map(Object::toString).collect(java.util.stream.Collectors.joining(", ")));
        if (value instanceof Number) return value.toString();
        if (value instanceof String s) return "\"%s\"".formatted(s);
        return value.toString();
    }
}
