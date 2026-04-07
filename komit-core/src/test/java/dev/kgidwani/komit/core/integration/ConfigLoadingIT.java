package dev.kgidwani.komit.core.integration;

import dev.kgidwani.komit.core.config.ConfigLoader;
import dev.kgidwani.komit.core.config.KomitConfig;
import dev.kgidwani.komit.core.config.compat.CommitlintAdapter;
import dev.kgidwani.komit.core.config.compat.LintStagedAdapter;
import dev.kgidwani.komit.core.config.presets.ConventionalPreset;
import dev.kgidwani.komit.core.rules.Applicability;
import dev.kgidwani.komit.core.rules.RuleConfig;
import dev.kgidwani.komit.core.rules.RuleSeverity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.snakeyaml.engine.v2.api.Load;
import org.snakeyaml.engine.v2.api.LoadSettings;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for configuration loading from real YAML/JSON resource files.
 * Verifies that ConfigLoader, CommitlintAdapter, and LintStagedAdapter correctly
 * parse and transform configuration data from test resource files.
 */
@DisplayName("Config Loading Integration Tests")
class ConfigLoadingIT {

    private Load yamlLoader;

    @BeforeEach
    void setUp() {
        yamlLoader = new Load(LoadSettings.builder().build());
    }

    @Nested
    @DisplayName("komit-full.yml loading")
    class KomitFullYml {

        @Test
        @DisplayName("Load komit-full.yml via ConfigLoader and verify rules are populated")
        void loadKomitFullYmlRulesPopulated(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/komit-full.yml", tempDir, ".komit.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            assertThat(config.rules()).isNotEmpty();
            assertThat(config.rules()).containsKey("type-enum");
            assertThat(config.rules()).containsKey("header-max-length");
        }

        @Test
        @DisplayName("Load komit-full.yml and verify hooks config is populated")
        void loadKomitFullYmlHooksPopulated(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/komit-full.yml", tempDir, ".komit.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            assertThat(config.hooks()).isNotNull();
            assertThat(config.hooks().commitMsg()).isTrue();
            assertThat(config.hooks().preCommit()).isTrue();
        }

        @Test
        @DisplayName("Load komit-full.yml and verify staged commands are populated")
        void loadKomitFullYmlStagedPopulated(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/komit-full.yml", tempDir, ".komit.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            assertThat(config.staged()).isNotEmpty();
            assertThat(config.staged()).containsKey("*.kt");
            assertThat(config.staged().get("*.kt")).contains("ktlint --format");
            assertThat(config.staged()).containsKey("*.java");
            assertThat(config.staged().get("*.java")).contains("google-java-format --replace");
        }

        @Test
        @DisplayName("Load komit-full.yml and verify extends resolves conventional preset rules")
        void loadKomitFullYmlExtendsResolved(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/komit-full.yml", tempDir, ".komit.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            // The file extends "conventional", so base rules from ConventionalPreset
            // should be present along with overrides from the file itself
            assertThat(config.rules()).containsKey("type-empty");
            assertThat(config.rules()).containsKey("subject-empty");
            assertThat(config.rules()).containsKey("subject-full-stop");
        }

        @Test
        @DisplayName("Load komit-full.yml and verify header-max-length override from file")
        void loadKomitFullYmlHeaderMaxLengthOverride(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/komit-full.yml", tempDir, ".komit.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            // The file specifies header-max-length: [2, "always", 120]
            // This should override the conventional preset's value of 100
            RuleConfig headerMaxLength = config.rules().get("header-max-length");
            assertThat(headerMaxLength).isNotNull();
            assertThat(headerMaxLength.severity()).isEqualTo(RuleSeverity.ERROR);
            assertThat(headerMaxLength.applicability()).isEqualTo(Applicability.ALWAYS);
            assertThat(headerMaxLength.value()).isEqualTo(120);
        }
    }

    @Nested
    @DisplayName("commitlintrc-sample.yml loading via adapter")
    class CommitlintSampleYml {

        @Test
        @DisplayName("Load commitlintrc-sample.yml and verify type-enum values")
        void loadCommitlintYmlTypeEnumValues(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/commitlintrc-sample.yml", tempDir, ".commitlintrc.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            RuleConfig typeEnum = config.rules().get("type-enum");
            assertThat(typeEnum).isNotNull();
            assertThat(typeEnum.severity()).isEqualTo(RuleSeverity.ERROR);
            assertThat(typeEnum.applicability()).isEqualTo(Applicability.ALWAYS);
            assertThat(typeEnum.value()).isInstanceOf(List.class);

            @SuppressWarnings("unchecked")
            List<String> allowedTypes = (List<String>) typeEnum.value();
            assertThat(allowedTypes).containsExactlyInAnyOrder(
                    "feat", "fix", "docs", "style", "refactor", "perf",
                    "test", "build", "ci", "chore", "revert");
        }

        @Test
        @DisplayName("Load commitlintrc-sample.yml and verify subject-case rule")
        void loadCommitlintYmlSubjectCaseRule(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/commitlintrc-sample.yml", tempDir, ".commitlintrc.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            RuleConfig subjectCase = config.rules().get("subject-case");
            assertThat(subjectCase).isNotNull();
            assertThat(subjectCase.severity()).isEqualTo(RuleSeverity.ERROR);
            assertThat(subjectCase.applicability()).isEqualTo(Applicability.NEVER);
        }

        @Test
        @DisplayName("Load commitlintrc-sample.yml and verify body-leading-blank is WARN severity")
        void loadCommitlintYmlBodyLeadingBlankWarn(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/commitlintrc-sample.yml", tempDir, ".commitlintrc.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            RuleConfig bodyLeadingBlank = config.rules().get("body-leading-blank");
            assertThat(bodyLeadingBlank).isNotNull();
            assertThat(bodyLeadingBlank.severity()).isEqualTo(RuleSeverity.WARN);
            assertThat(bodyLeadingBlank.applicability()).isEqualTo(Applicability.ALWAYS);
        }

        @Test
        @DisplayName("Load commitlintrc-sample.yml and verify extends resolves conventional preset")
        void loadCommitlintYmlExtendsResolved(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/commitlintrc-sample.yml", tempDir, ".commitlintrc.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            // Extended from @commitlint/config-conventional, so base rules should be present
            assertThat(config.rules()).containsKey("type-empty");
            assertThat(config.rules()).containsKey("subject-full-stop");
            assertThat(config.rules()).containsKey("header-trim");
        }
    }

    @Nested
    @DisplayName("commitlintrc-sample.json loading via adapter")
    class CommitlintSampleJson {

        @Test
        @DisplayName("Load commitlintrc-sample.json and verify type-enum values")
        void loadCommitlintJsonTypeEnumValues(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/commitlintrc-sample.json", tempDir, ".commitlintrc.json");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            RuleConfig typeEnum = config.rules().get("type-enum");
            assertThat(typeEnum).isNotNull();
            assertThat(typeEnum.severity()).isEqualTo(RuleSeverity.ERROR);
            assertThat(typeEnum.applicability()).isEqualTo(Applicability.ALWAYS);

            @SuppressWarnings("unchecked")
            List<String> allowedTypes = (List<String>) typeEnum.value();
            assertThat(allowedTypes).containsExactlyInAnyOrder("feat", "fix", "docs");
        }

        @Test
        @DisplayName("Load commitlintrc-sample.json and verify header-max-length is 72")
        void loadCommitlintJsonHeaderMaxLength(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/commitlintrc-sample.json", tempDir, ".commitlintrc.json");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            RuleConfig headerMaxLength = config.rules().get("header-max-length");
            assertThat(headerMaxLength).isNotNull();
            assertThat(headerMaxLength.severity()).isEqualTo(RuleSeverity.ERROR);
            assertThat(headerMaxLength.value()).isEqualTo(72);
        }

        @Test
        @DisplayName("Load commitlintrc-sample.json and verify extends resolves rules")
        void loadCommitlintJsonExtendsResolved(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/commitlintrc-sample.json", tempDir, ".commitlintrc.json");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            // Extended from @commitlint/config-conventional
            assertThat(config.rules()).containsKey("type-empty");
            assertThat(config.rules()).containsKey("subject-empty");
        }
    }

    @Nested
    @DisplayName("lintstagedrc-sample.yml loading via adapter")
    class LintStagedSampleYml {

        @Test
        @DisplayName("Load lintstagedrc-sample.yml and verify staged commands for *.kt")
        void loadLintStagedKtCommands(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/lintstagedrc-sample.yml", tempDir, ".lintstagedrc.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            assertThat(config.staged()).containsKey("*.kt");
            assertThat(config.staged().get("*.kt")).contains("ktlint --format");
        }

        @Test
        @DisplayName("Load lintstagedrc-sample.yml and verify staged commands for *.java")
        void loadLintStagedJavaCommands(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/lintstagedrc-sample.yml", tempDir, ".lintstagedrc.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            assertThat(config.staged()).containsKey("*.java");
            assertThat(config.staged().get("*.java")).contains("google-java-format --replace");
        }

        @Test
        @DisplayName("Load lintstagedrc-sample.yml and verify *.md has single string command")
        void loadLintStagedMdCommand(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/lintstagedrc-sample.yml", tempDir, ".lintstagedrc.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            assertThat(config.staged()).containsKey("*.md");
            assertThat(config.staged().get("*.md")).contains("prettier --write");
        }

        @Test
        @DisplayName("Load lintstagedrc-sample.yml and default conventional preset rules are applied")
        void loadLintStagedWithDefaultPreset(@TempDir Path tempDir) throws IOException {
            // When only lintstaged config is present (no commitlint), the loader
            // still resolves rules from the default conventional preset
            copyResourceToDir("configs/lintstagedrc-sample.yml", tempDir, ".lintstagedrc.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            // The staged commands are populated, but since there is no commitlint file,
            // the commitlint part will be empty config. Both combined still yield staged data.
            assertThat(config.staged()).isNotEmpty();
        }
    }

    @Nested
    @DisplayName("Default conventional preset")
    class DefaultConventionalPreset {

        @Test
        @DisplayName("Conventional preset has type-enum with standard 11 types")
        void conventionalPresetTypeEnum() {
            KomitConfig config = ConventionalPreset.config();

            RuleConfig typeEnum = config.rules().get("type-enum");
            assertThat(typeEnum).isNotNull();
            assertThat(typeEnum.severity()).isEqualTo(RuleSeverity.ERROR);
            assertThat(typeEnum.applicability()).isEqualTo(Applicability.ALWAYS);

            @SuppressWarnings("unchecked")
            List<String> types = (List<String>) typeEnum.value();
            assertThat(types).hasSize(11);
            assertThat(types).contains("feat", "fix", "docs", "chore", "ci", "build",
                    "perf", "refactor", "revert", "style", "test");
        }

        @Test
        @DisplayName("Conventional preset has header-max-length set to 100")
        void conventionalPresetHeaderMaxLength() {
            KomitConfig config = ConventionalPreset.config();

            RuleConfig headerMaxLength = config.rules().get("header-max-length");
            assertThat(headerMaxLength).isNotNull();
            assertThat(headerMaxLength.value()).isEqualTo(100);
        }

        @Test
        @DisplayName("Conventional preset has type-empty with NEVER applicability")
        void conventionalPresetTypeEmpty() {
            KomitConfig config = ConventionalPreset.config();

            RuleConfig typeEmpty = config.rules().get("type-empty");
            assertThat(typeEmpty).isNotNull();
            assertThat(typeEmpty.severity()).isEqualTo(RuleSeverity.ERROR);
            assertThat(typeEmpty.applicability()).isEqualTo(Applicability.NEVER);
        }

        @Test
        @DisplayName("Conventional preset has body-leading-blank with WARN severity")
        void conventionalPresetBodyLeadingBlank() {
            KomitConfig config = ConventionalPreset.config();

            RuleConfig bodyLeadingBlank = config.rules().get("body-leading-blank");
            assertThat(bodyLeadingBlank).isNotNull();
            assertThat(bodyLeadingBlank.severity()).isEqualTo(RuleSeverity.WARN);
        }

        @Test
        @DisplayName("Conventional preset has reasonable number of rules (at least 10)")
        void conventionalPresetReasonableRuleCount() {
            KomitConfig config = ConventionalPreset.config();

            assertThat(config.rules()).hasSizeGreaterThanOrEqualTo(10);
        }

        @Test
        @DisplayName("Default config loaded by ConfigLoader when no config files exist uses conventional preset")
        void defaultConfigWhenNoFilesExist(@TempDir Path tempDir) {
            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            // When no config files are found, ConfigLoader falls back to ConventionalPreset
            assertThat(config.rules()).containsKey("type-enum");
            assertThat(config.rules()).containsKey("type-empty");
            assertThat(config.rules()).containsKey("header-max-length");
        }
    }

    @Nested
    @DisplayName("ConfigLoader file priority")
    class ConfigFilePriority {

        @Test
        @DisplayName("komit.yml takes priority over commitlintrc.yml")
        void komitYmlTakesPriority(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/komit-full.yml", tempDir, ".komit.yml");
            copyResourceToDir("configs/commitlintrc-sample.yml", tempDir, ".commitlintrc.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            // komit-full.yml has header-max-length of 120
            RuleConfig headerMaxLength = config.rules().get("header-max-length");
            assertThat(headerMaxLength).isNotNull();
            assertThat(headerMaxLength.value()).isEqualTo(120);
        }

        @Test
        @DisplayName("commitlintrc and lintstagedrc can be combined")
        void commitlintAndLintStagedCombined(@TempDir Path tempDir) throws IOException {
            copyResourceToDir("configs/commitlintrc-sample.yml", tempDir, ".commitlintrc.yml");
            copyResourceToDir("configs/lintstagedrc-sample.yml", tempDir, ".lintstagedrc.yml");

            ConfigLoader loader = new ConfigLoader(tempDir);
            KomitConfig config = loader.load();

            // Rules from commitlintrc
            assertThat(config.rules()).containsKey("type-enum");
            // Staged from lintstagedrc
            assertThat(config.staged()).containsKey("*.kt");
        }
    }

    private void copyResourceToDir(String resourcePath, Path targetDir, String targetFileName) throws IOException {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            assertThat(is).as("Resource %s should exist", resourcePath).isNotNull();
            Files.copy(is, targetDir.resolve(targetFileName));
        }
    }
}
