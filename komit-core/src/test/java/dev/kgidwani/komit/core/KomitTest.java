package dev.kgidwani.komit.core;

import dev.kgidwani.komit.core.config.KomitConfig;
import dev.kgidwani.komit.core.rules.Applicability;
import dev.kgidwani.komit.core.rules.RuleConfig;
import dev.kgidwani.komit.core.rules.RuleSeverity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class KomitTest {

    @TempDir
    Path tempDir;

    @Test
    void validateReturnsValidReportForValidConventionalCommit() {
        var config = new KomitConfig(List.of(), Map.of(
                "type-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER),
                "subject-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER)
        ), null, Map.of());
        var komit = new Komit(tempDir, config);

        var report = komit.validate("feat: add new feature");

        assertThat(report.isValid()).isTrue();
        assertThat(report.parseError()).isNull();
        assertThat(report.passCount()).isEqualTo(2);
    }

    @Test
    void validateReturnsParseErrorForInvalidMessage() {
        var config = new KomitConfig(List.of(), Map.of(), null, Map.of());
        var komit = new Komit(tempDir, config);

        var report = komit.validate("not a valid commit");

        assertThat(report.isValid()).isFalse();
        assertThat(report.parseError()).isNotNull();
        assertThat(report.results()).isEmpty();
    }

    @Test
    void validateReturnsViolationsForRuleFailures() {
        var config = new KomitConfig(List.of(), Map.of(
                "type-enum", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS,
                        List.of("fix", "docs"))
        ), null, Map.of());
        var komit = new Komit(tempDir, config);

        var report = komit.validate("feat: add new feature");

        assertThat(report.isValid()).isFalse();
        assertThat(report.errorCount()).isEqualTo(1);
        assertThat(report.errors().get(0).ruleId()).isEqualTo("type-enum");
    }

    @Test
    void validateUsesCustomConfigWhenProvided() {
        var defaultConfig = new KomitConfig(List.of(), Map.of(
                "type-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER)
        ), null, Map.of());
        var komit = new Komit(tempDir, defaultConfig);

        var strictConfig = new KomitConfig(List.of(), Map.of(
                "type-enum", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS,
                        List.of("fix", "docs"))
        ), null, Map.of());

        var report = komit.validate("feat: add new feature", strictConfig);

        assertThat(report.isValid()).isFalse();
        assertThat(report.errors().get(0).ruleId()).isEqualTo("type-enum");
    }

    @Test
    void validateHandlesEmptyCommitMessage() {
        var config = new KomitConfig(List.of(), Map.of(), null, Map.of());
        var komit = new Komit(tempDir, config);

        var report = komit.validate("   ");

        assertThat(report.isValid()).isFalse();
        assertThat(report.parseError()).isNotNull();
    }

    @Test
    void validateReturnsWarningsThatDoNotAffectValidity() {
        var config = new KomitConfig(List.of(), Map.of(
                "type-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER),
                "header-max-length", new RuleConfig(RuleSeverity.WARN, Applicability.ALWAYS, 10)
        ), null, Map.of());
        var komit = new Komit(tempDir, config);

        var report = komit.validate("feat: add new feature");

        assertThat(report.isValid()).isTrue();
        assertThat(report.warningCount()).isEqualTo(1);
    }

    @Test
    void validateFileReadsFileAndValidatesContents() throws Exception {
        var commitFile = tempDir.resolve("COMMIT_EDITMSG");
        Files.writeString(commitFile, "feat: add new feature\n");

        var config = new KomitConfig(List.of(), Map.of(
                "type-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER)
        ), null, Map.of());
        var komit = new Komit(tempDir, config);

        var report = komit.validateFile(commitFile);

        assertThat(report.isValid()).isTrue();
        assertThat(report.input()).isEqualTo("feat: add new feature");
    }

    @Test
    void validateFileTrimsTrailingWhitespace() throws Exception {
        var commitFile = tempDir.resolve("COMMIT_EDITMSG");
        Files.writeString(commitFile, "feat: add new feature\n\n\n");

        var config = new KomitConfig(List.of(), Map.of(), null, Map.of());
        var komit = new Komit(tempDir, config);

        var report = komit.validateFile(commitFile);

        assertThat(report.input()).isEqualTo("feat: add new feature");
    }

    @Test
    void validateHandlesCommitWithBodyAndFooters() {
        var config = new KomitConfig(List.of(), Map.of(
                "type-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER),
                "subject-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER),
                "body-leading-blank", new RuleConfig(RuleSeverity.WARN, Applicability.ALWAYS)
        ), null, Map.of());
        var komit = new Komit(tempDir, config);

        var message = "feat: add new feature\n\nThis is the body of the commit message.\n\nReviewed-by: Alice";

        var report = komit.validate(message);

        assertThat(report.isValid()).isTrue();
        assertThat(report.results()).isNotEmpty();
    }

    @Test
    void loadConfigReturnsProvidedConfig() {
        var config = new KomitConfig(List.of(), Map.of(
                "type-empty", new RuleConfig(RuleSeverity.ERROR, Applicability.NEVER)
        ), null, Map.of());
        var komit = new Komit(tempDir, config);

        var loaded = komit.loadConfig();

        assertThat(loaded).isEqualTo(config);
    }
}
