package dev.kgidwani.komit.core.config;

import dev.kgidwani.komit.core.config.compat.CommitlintAdapter;
import dev.kgidwani.komit.core.config.compat.KomitConfigAdapter;
import dev.kgidwani.komit.core.config.compat.LintStagedAdapter;
import dev.kgidwani.komit.core.config.presets.ConventionalPreset;
import dev.kgidwani.komit.core.rules.RuleConfig;
import org.snakeyaml.engine.v2.api.Load;
import org.snakeyaml.engine.v2.api.LoadSettings;

import dev.kgidwani.komit.core.KomitConfigException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Loads Komit configuration by searching for config files in the project directory.
 * Supports native Komit files ({@code .komit.yml}), commitlint files, and lint-staged files.
 * Falls back to the conventional preset if no config file is found.
 */
public class ConfigLoader {

    public static final List<String> KOMIT_FILES = List.of(".komit.yml", ".komit.yaml");
    public static final List<String> COMMITLINT_FILES = List.of(
            ".commitlintrc.yml", ".commitlintrc.yaml", ".commitlintrc.json");
    public static final List<String> LINTSTAGED_FILES = List.of(
            ".lintstagedrc.yml", ".lintstagedrc.yaml", ".lintstagedrc.json");

    private final Path projectDir;
    private final Load yamlLoader;

    /**
     * @param projectDir the root directory to search for configuration files
     */
    public ConfigLoader(Path projectDir) {
        this.projectDir = projectDir;
        this.yamlLoader = new Load(LoadSettings.builder().build());
    }

    /**
     * Loads and returns the resolved configuration.
     * Searches for Komit, commitlint, and lint-staged config files in order of priority.
     *
     * @return the loaded configuration, or the conventional preset if no config file is found
     */
    public KomitConfig load() {
        Path komitFile = findFirst(KOMIT_FILES);
        if (komitFile != null) {
            Map<String, Object> data = parseFile(komitFile);
            KomitConfig config = KomitConfigAdapter.parse(data);
            return resolveExtends(config);
        }

        Path commitlintFile = findFirst(COMMITLINT_FILES);
        Path lintStagedFile = findFirst(LINTSTAGED_FILES);

        if (commitlintFile != null || lintStagedFile != null) {
            KomitConfig config = new KomitConfig();

            if (commitlintFile != null) {
                Map<String, Object> data = parseFile(commitlintFile);
                KomitConfig commitlintConfig = CommitlintAdapter.parse(data);
                config = new KomitConfig(commitlintConfig.extends_(), commitlintConfig.rules(),
                        config.hooks(), config.staged());
            }

            if (lintStagedFile != null) {
                Map<String, Object> data = parseFile(lintStagedFile);
                Map<String, List<String>> staged = LintStagedAdapter.parse(data);
                config = config.withStaged(staged);
            }

            return resolveExtends(config);
        }

        return ConventionalPreset.config();
    }

    /**
     * Resolves the {@code extends} presets in the config, merging base preset rules with user-defined rules.
     *
     * @param config the config whose presets should be resolved
     * @return a new config with preset rules merged in, or the original config if no presets are specified
     */
    public KomitConfig resolveExtends(KomitConfig config) {
        if (config.extends_().isEmpty()) return config;

        Map<String, RuleConfig> baseRules = new LinkedHashMap<>();

        for (String preset : config.extends_()) {
            KomitConfig presetConfig = resolvePreset(preset);
            if (presetConfig != null) {
                baseRules.putAll(presetConfig.rules());
            }
        }

        baseRules.putAll(config.rules());

        return config.withRules(baseRules);
    }

    private KomitConfig resolvePreset(String name) {
        return switch (name) {
            case "conventional", "@commitlint/config-conventional" -> ConventionalPreset.config();
            default -> null;
        };
    }

    private Path findFirst(List<String> fileNames) {
        for (String fileName : fileNames) {
            Path path = projectDir.resolve(fileName);
            if (Files.exists(path)) return path;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseFile(Path path) {
        try {
            String content = Files.readString(path);
            Object parsed = yamlLoader.loadFromString(content);
            if (parsed instanceof Map<?, ?> map) {
                return (Map<String, Object>) map;
            }
            throw new KomitConfigException("Expected a YAML mapping in '%s', got: %s".formatted(
                    path, parsed == null ? "null" : parsed.getClass().getSimpleName()));
        } catch (KomitConfigException e) {
            throw e;
        } catch (Exception e) {
            throw new KomitConfigException("Failed to parse config file '%s': %s".formatted(path, e.getMessage()), e);
        }
    }
}
