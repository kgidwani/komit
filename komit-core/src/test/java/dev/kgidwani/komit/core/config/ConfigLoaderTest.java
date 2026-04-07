package dev.kgidwani.komit.core.config;

import dev.kgidwani.komit.core.KomitConfigException;
import dev.kgidwani.komit.core.config.presets.ConventionalPreset;
import dev.kgidwani.komit.core.rules.Applicability;
import dev.kgidwani.komit.core.rules.RuleSeverity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConfigLoaderTest {

    @TempDir Path tempDir;

    @Test void loadsKomitYml() throws Exception {
        Files.writeString(tempDir.resolve(".komit.yml"), "extends:\n  - conventional\nrules:\n  header-max-length: [2, \"always\", 120]\n");
        var config = new ConfigLoader(tempDir).load();
        assertThat(config.extends_()).contains("conventional");
        assertThat(config.rules()).containsKey("header-max-length");
    }

    @Test void loadsKomitYaml() throws Exception {
        Files.writeString(tempDir.resolve(".komit.yaml"), "extends:\n  - conventional\n");
        var config = new ConfigLoader(tempDir).load();
        assertThat(config.extends_()).contains("conventional");
    }

    @Test void loadsCommitlintrcYml() throws Exception {
        Files.writeString(tempDir.resolve(".commitlintrc.yml"), "extends:\n  - \"@commitlint/config-conventional\"\nrules:\n  type-enum: [2, \"always\", [feat, fix]]\n");
        var config = new ConfigLoader(tempDir).load();
        assertThat(config.rules()).containsKey("type-enum");
    }

    @Test void loadsCommitlintrcJson() throws Exception {
        Files.writeString(tempDir.resolve(".commitlintrc.json"), "{\"extends\": [\"@commitlint/config-conventional\"], \"rules\": {\"header-max-length\": [2, \"always\", 72]}}");
        var config = new ConfigLoader(tempDir).load();
        assertThat(config.rules()).containsKey("header-max-length");
    }

    @Test void loadsLintStagedrc() throws Exception {
        Files.writeString(tempDir.resolve(".commitlintrc.yml"), "extends:\n  - \"@commitlint/config-conventional\"\n");
        Files.writeString(tempDir.resolve(".lintstagedrc.yml"), "\"*.java\":\n  - google-java-format --replace\n");
        var config = new ConfigLoader(tempDir).load();
        assertThat(config.staged()).containsKey("*.java");
    }

    @Test void komitYmlTakesPriorityOverCommitlint() throws Exception {
        Files.writeString(tempDir.resolve(".komit.yml"), "rules:\n  header-max-length: [2, \"always\", 200]\n");
        Files.writeString(tempDir.resolve(".commitlintrc.yml"), "rules:\n  header-max-length: [2, \"always\", 72]\n");
        var config = new ConfigLoader(tempDir).load();
        assertThat(config.rules().get("header-max-length").value()).isEqualTo(200);
    }

    @Test void returnsDefaultConfigWhenNoFilesFound() {
        var config = new ConfigLoader(tempDir).load();
        var preset = ConventionalPreset.config();
        assertThat(config.rules()).containsKey("type-enum");
        assertThat(config.rules().size()).isEqualTo(preset.rules().size());
    }

    @Test void resolvesConventionalPreset() throws Exception {
        Files.writeString(tempDir.resolve(".komit.yml"), "extends:\n  - conventional\n");
        var config = new ConfigLoader(tempDir).load();
        assertThat(config.rules()).containsKey("type-enum");
        assertThat(config.rules()).containsKey("subject-empty");
    }

    @Test void userRulesOverridePreset() throws Exception {
        Files.writeString(tempDir.resolve(".komit.yml"), "extends:\n  - conventional\nrules:\n  header-max-length: [2, \"always\", 200]\n");
        var config = new ConfigLoader(tempDir).load();
        assertThat(config.rules().get("header-max-length").value()).isEqualTo(200);
    }

    @Test void malformedYamlThrowsKomitConfigException() throws Exception {
        Files.writeString(tempDir.resolve(".komit.yml"), "extends: [\n  invalid yaml {{{");
        assertThatThrownBy(() -> new ConfigLoader(tempDir).load())
                .isInstanceOf(KomitConfigException.class);
    }

    @Test void nonMappingYamlThrowsKomitConfigException() throws Exception {
        Files.writeString(tempDir.resolve(".komit.yml"), "- just\n- a\n- list\n");
        assertThatThrownBy(() -> new ConfigLoader(tempDir).load())
                .isInstanceOf(KomitConfigException.class)
                .hasMessageContaining("Expected a YAML mapping");
    }
}
