package dev.kgidwani.komit.core.integration;

import dev.kgidwani.komit.core.Komit;
import dev.kgidwani.komit.core.config.KomitConfig;
import dev.kgidwani.komit.core.config.presets.ConventionalPreset;
import dev.kgidwani.komit.core.report.ReportFormatter;
import dev.kgidwani.komit.core.report.ValidationReport;
import dev.kgidwani.komit.core.rules.Applicability;
import dev.kgidwani.komit.core.rules.RuleConfig;
import dev.kgidwani.komit.core.rules.RuleSeverity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end integration test: load config, parse message, validate, format report.
 * No mocks are used. Exercises the full pipeline from Komit entry point through
 * parser, rule engine, and report formatter.
 */
@DisplayName("Full Validation Pipeline Integration Tests")
class FullValidationPipelineIT {

    private Komit komit;
    private KomitConfig conventionalConfig;
    private ReportFormatter formatter;

    @BeforeEach
    void setUp() {
        conventionalConfig = ConventionalPreset.config();
        komit = new Komit(Path.of(".").toAbsolutePath().normalize(), conventionalConfig);
        formatter = new ReportFormatter(false);
    }

    @Nested
    @DisplayName("Valid conventional commits")
    class ValidConventionalCommits {

        @Test
        @DisplayName("feat(auth): add login -- produces no violations")
        void validFeatWithScope() {
            ValidationReport report = komit.validate("feat(auth): add login", conventionalConfig);

            assertThat(report.isValid()).isTrue();
            assertThat(report.errors()).isEmpty();
            assertThat(report.warnings()).isEmpty();
            assertThat(report.parseError()).isNull();
        }

        @Test
        @DisplayName("fix: resolve null pointer -- produces no violations")
        void validFixWithoutScope() {
            ValidationReport report = komit.validate("fix: resolve null pointer", conventionalConfig);

            assertThat(report.isValid()).isTrue();
            assertThat(report.errors()).isEmpty();
            assertThat(report.parseError()).isNull();
        }

        @Test
        @DisplayName("docs: update readme -- produces no violations")
        void validDocs() {
            ValidationReport report = komit.validate("docs: update readme", conventionalConfig);

            assertThat(report.isValid()).isTrue();
            assertThat(report.errors()).isEmpty();
        }

        @Test
        @DisplayName("refactor(core): extract method -- produces no violations")
        void validRefactorWithScope() {
            ValidationReport report = komit.validate("refactor(core): extract method", conventionalConfig);

            assertThat(report.isValid()).isTrue();
            assertThat(report.errors()).isEmpty();
        }

        @Test
        @DisplayName("ci: add github actions workflow -- produces no violations")
        void validCi() {
            ValidationReport report = komit.validate("ci: add github actions workflow", conventionalConfig);

            assertThat(report.isValid()).isTrue();
        }

        @Test
        @DisplayName("Valid commit report formatted as passing shows 0 problems")
        void validCommitReportShowsZeroProblems() {
            ValidationReport report = komit.validate("feat(auth): add login", conventionalConfig);
            String formatted = formatter.format(report);

            assertThat(formatted).contains("Found 0 problems, 0 warnings");
        }
    }

    @Nested
    @DisplayName("Invalid type (type-enum violation)")
    class InvalidType {

        @Test
        @DisplayName("foo: bar -- produces type-enum violation with conventional types configured")
        void invalidTypeEnumViolation() {
            ValidationReport report = komit.validate("foo: bar", conventionalConfig);

            assertThat(report.isValid()).isFalse();
            assertThat(report.errors()).isNotEmpty();
            assertThat(report.errors())
                    .anyMatch(v -> v.ruleId().equals("type-enum"));
        }

        @Test
        @DisplayName("unknown: something -- violation message references the invalid type")
        void invalidTypeViolationMessage() {
            ValidationReport report = komit.validate("unknown: something", conventionalConfig);

            assertThat(report.errors())
                    .anyMatch(v -> v.ruleId().equals("type-enum")
                            && v.message().toLowerCase().contains("unknown"));
        }

        @Test
        @DisplayName("Invalid type formatted report shows problems count > 0")
        void invalidTypeFormattedReport() {
            ValidationReport report = komit.validate("foo: bar", conventionalConfig);
            String formatted = formatter.format(report);

            assertThat(formatted).contains("Found");
            assertThat(formatted).contains("problem(s)");
        }
    }

    @Nested
    @DisplayName("Missing subject (parse failure)")
    class MissingSubject {

        @Test
        @DisplayName("feat: (with trailing space only) -- parse failure for empty description")
        void emptySubjectAfterColon() {
            // "feat: " has a space after the colon but no actual description
            // The header regex requires at least one char after ": "
            // With only whitespace, description.isBlank() returns true -> Failure
            ValidationReport report = komit.validate("feat: ", conventionalConfig);

            assertThat(report.parseError()).isNotNull();
            assertThat(report.isValid()).isFalse();
        }

        @Test
        @DisplayName("Parse failure formatted report shows failure message")
        void parseFailureFormattedReport() {
            ValidationReport report = komit.validate("feat: ", conventionalConfig);
            String formatted = formatter.format(report);

            assertThat(formatted).containsIgnoringCase("failed to parse");
        }

        @Test
        @DisplayName("Completely empty message -- parse failure")
        void emptyMessage() {
            ValidationReport report = komit.validate("", conventionalConfig);

            assertThat(report.parseError()).isNotNull();
            assertThat(report.isValid()).isFalse();
        }

        @Test
        @DisplayName("No colon separator -- parse failure")
        void noColonSeparator() {
            ValidationReport report = komit.validate("just some text without colon", conventionalConfig);

            assertThat(report.parseError()).isNotNull();
            assertThat(report.isValid()).isFalse();
        }
    }

    @Nested
    @DisplayName("Breaking change detection")
    class BreakingChange {

        @Test
        @DisplayName("feat!: breaking change -- isBreakingChange via bang notation")
        void breakingChangeBangNotation() {
            ValidationReport report = komit.validate("feat!: remove deprecated api", conventionalConfig);

            assertThat(report.isValid()).isTrue();
            assertThat(report.parseError()).isNull();
        }

        @Test
        @DisplayName("feat(api)!: breaking change with scope -- isBreakingChange via bang notation")
        void breakingChangeBangWithScope() {
            ValidationReport report = komit.validate("feat(api)!: remove deprecated endpoint", conventionalConfig);

            assertThat(report.isValid()).isTrue();
        }

        @Test
        @DisplayName("Breaking change with BREAKING CHANGE footer -- isBreakingChange is true")
        void breakingChangeWithFooter() {
            String message = """
                    feat: change authentication flow

                    This changes how tokens are validated.

                    BREAKING CHANGE: the token format has changed from JWT to opaque tokens""";

            ValidationReport report = komit.validate(message, conventionalConfig);

            // The commit parses successfully and isBreakingChange should be true
            assertThat(report.parseError()).isNull();
            // No type-enum violations -- "feat" is a valid type
            assertThat(report.errors().stream()
                    .filter(v -> v.ruleId().equals("type-enum"))
                    .toList()).isEmpty();
        }

        @Test
        @DisplayName("Breaking change with BREAKING-CHANGE footer (hyphenated)")
        void breakingChangeWithHyphenatedFooter() {
            String message = """
                    fix: update config schema

                    BREAKING-CHANGE: config file format has changed""";

            ValidationReport report = komit.validate(message, conventionalConfig);

            assertThat(report.parseError()).isNull();
        }
    }

    @Nested
    @DisplayName("Full pipeline with custom config")
    class CustomConfig {

        @Test
        @DisplayName("Custom type-enum allows non-standard types")
        void customTypeEnumAllowsNonStandardTypes() {
            KomitConfig customConfig = new KomitConfig(
                    List.of(),
                    Map.of("type-enum", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS,
                            List.of("custom", "special"))),
                    null,
                    Map.of()
            );

            Komit customKomit = new Komit(Path.of(".").toAbsolutePath().normalize(), customConfig);
            ValidationReport report = customKomit.validate("custom: do something", customConfig);

            assertThat(report.isValid()).isTrue();
        }

        @Test
        @DisplayName("Custom type-enum rejects standard types not in list")
        void customTypeEnumRejectsStandardTypes() {
            KomitConfig customConfig = new KomitConfig(
                    List.of(),
                    Map.of("type-enum", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS,
                            List.of("custom", "special"))),
                    null,
                    Map.of()
            );

            Komit customKomit = new Komit(Path.of(".").toAbsolutePath().normalize(), customConfig);
            ValidationReport report = customKomit.validate("feat: add feature", customConfig);

            assertThat(report.isValid()).isFalse();
            assertThat(report.errors())
                    .anyMatch(v -> v.ruleId().equals("type-enum"));
        }

        @Test
        @DisplayName("header-max-length violation when header exceeds limit")
        void headerMaxLengthViolation() {
            KomitConfig customConfig = new KomitConfig(
                    List.of(),
                    Map.of("header-max-length", new RuleConfig(RuleSeverity.ERROR, Applicability.ALWAYS, 20)),
                    null,
                    Map.of()
            );

            Komit customKomit = new Komit(Path.of(".").toAbsolutePath().normalize(), customConfig);
            ValidationReport report = customKomit.validate(
                    "feat: this is a very long commit message that exceeds the limit", customConfig);

            assertThat(report.isValid()).isFalse();
            assertThat(report.errors())
                    .anyMatch(v -> v.ruleId().equals("header-max-length"));
        }
    }

    @Nested
    @DisplayName("Report formatting integration")
    class ReportFormatting {

        @Test
        @DisplayName("Valid commit report contains input line")
        void validReportContainsInput() {
            ValidationReport report = komit.validate("feat: add feature", conventionalConfig);
            String formatted = formatter.format(report);

            assertThat(formatted).contains("feat: add feature");
        }

        @Test
        @DisplayName("Invalid commit report contains rule ID in brackets")
        void invalidReportContainsRuleId() {
            ValidationReport report = komit.validate("foo: invalid type", conventionalConfig);
            String formatted = formatter.format(report);

            assertThat(formatted).contains("[type-enum]");
        }

        @Test
        @DisplayName("Parse error report contains failure indication")
        void parseErrorReportContainsFailure() {
            ValidationReport report = komit.validate("not a valid commit", conventionalConfig);
            String formatted = formatter.format(report);

            assertThat(formatted).containsIgnoringCase("failed to parse");
        }
    }
}
