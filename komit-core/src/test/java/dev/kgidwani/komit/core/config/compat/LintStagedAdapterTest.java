package dev.kgidwani.komit.core.config.compat;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class LintStagedAdapterTest {

    @Test void parsesStringCommandValue() {
        var data = Map.<String, Object>of("*.md", "prettier --write");
        var result = LintStagedAdapter.parse(data);
        assertThat(result.get("*.md")).containsExactly("prettier --write");
    }

    @Test void parsesListCommandValue() {
        var data = Map.<String, Object>of("*.kt", List.of("ktlint --format", "ktlint --check"));
        var result = LintStagedAdapter.parse(data);
        assertThat(result.get("*.kt")).containsExactly("ktlint --format", "ktlint --check");
    }

    @Test void parsesMultiplePatterns() {
        var data = Map.<String, Object>of("*.kt", List.of("ktlint"), "*.java", "google-java-format");
        var result = LintStagedAdapter.parse(data);
        assertThat(result).hasSize(2);
    }

    @Test void skipsInvalidValues() {
        var data = Map.<String, Object>of("*.kt", 42);
        var result = LintStagedAdapter.parse(data);
        assertThat(result).isEmpty();
    }

    @Test void handlesEmptyInput() {
        var result = LintStagedAdapter.parse(Map.of());
        assertThat(result).isEmpty();
    }
}
