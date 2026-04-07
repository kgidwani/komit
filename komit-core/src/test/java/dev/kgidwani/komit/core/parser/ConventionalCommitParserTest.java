package dev.kgidwani.komit.core.parser;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ConventionalCommitParser")
class ConventionalCommitParserTest {

    private ConventionalCommit assertSuccess(ParseResult result) {
        assertThat(result).isInstanceOf(ParseResult.Success.class);
        return ((ParseResult.Success) result).commit();
    }

    private String assertFailure(ParseResult result) {
        assertThat(result).isInstanceOf(ParseResult.Failure.class);
        return ((ParseResult.Failure) result).error();
    }

    record HeaderTestCase(String input, String expectedType, String expectedScope,
                          String expectedDescription, boolean expectedBreaking) {
        @Override public String toString() { return input; }
    }

    record FullMessageTestCase(String name, String message, String expectedType, String expectedScope,
                               String expectedDescription, boolean expectedBreaking,
                               String expectedBodyContains, int expectedFooterCount) {
        @Override public String toString() { return name; }
    }

    record InvalidMessageTestCase(String name, String message) {
        @Override public String toString() { return name; }
    }

    record FooterTestCase(String footerLine, String expectedToken, String expectedValue,
                          FooterSeparator expectedSeparator) {
        @Override public String toString() { return footerLine; }
    }

    static Stream<HeaderTestCase> headerTestCases() {
        return Stream.of(
                new HeaderTestCase("feat: add feature", "feat", null, "add feature", false),
                new HeaderTestCase("fix(core): null check", "fix", "core", "null check", false),
                new HeaderTestCase("feat!: breaking", "feat", null, "breaking", true),
                new HeaderTestCase("feat(api)!: breaking", "feat", "api", "breaking", true),
                new HeaderTestCase("docs(readme): update", "docs", "readme", "update", false),
                new HeaderTestCase("style(lint): fix formatting", "style", "lint", "fix formatting", false),
                new HeaderTestCase("refactor(auth): simplify flow", "refactor", "auth", "simplify flow", false),
                new HeaderTestCase("perf(db): add index", "perf", "db", "add index", false),
                new HeaderTestCase("test(parser): add edge cases", "test", "parser", "add edge cases", false),
                new HeaderTestCase("build(deps): bump kotlin", "build", "deps", "bump kotlin", false),
                new HeaderTestCase("ci(github): add workflow", "ci", "github", "add workflow", false),
                new HeaderTestCase("chore(release): v1.0.0", "chore", "release", "v1.0.0", false),
                new HeaderTestCase("revert(api)!: undo change", "revert", "api", "undo change", true),
                new HeaderTestCase("feat: a very long description that goes on and on to test long descriptions in the parser",
                        "feat", null, "a very long description that goes on and on to test long descriptions in the parser", false),
                new HeaderTestCase("fix(ui): handle UTF-8 éncoding", "fix", "ui", "handle UTF-8 éncoding", false)
        );
    }

    static Stream<FullMessageTestCase> fullMessageTestCases() {
        return Stream.of(
                new FullMessageTestCase("simple feat with body", "feat: add feature\n\nThis adds a new feature.",
                        "feat", null, "add feature", false, "new feature", 0),
                new FullMessageTestCase("fix with body and footer",
                        "fix(parser): handle nulls\n\nFixed NPE on empty input.\n\nFixes #42",
                        "fix", "parser", "handle nulls", false, "NPE", 1),
                new FullMessageTestCase("breaking feat with BREAKING CHANGE footer",
                        "feat!: new API\n\nComplete rewrite.\n\nBREAKING CHANGE: removed old endpoints",
                        "feat", null, "new API", true, "rewrite", 1),
                new FullMessageTestCase("chore with multiple footers",
                        "chore(deps): bump versions\n\nUpdated all deps.\n\nReviewed-by: Alice\nAcked-by: Bob\nRefs #100",
                        "chore", "deps", "bump versions", false, "Updated", 3),
                new FullMessageTestCase("docs with no body but footer",
                        "docs: update changelog\n\nRefs #200",
                        "docs", null, "update changelog", false, null, 1),
                new FullMessageTestCase("multi-paragraph body with footer",
                        "refactor(core): simplify logic\n\nFirst paragraph.\n\nSecond paragraph.\n\nReviewed-by: Charlie",
                        "refactor", "core", "simplify logic", false, "Second paragraph", 1)
        );
    }

    static Stream<InvalidMessageTestCase> invalidMessages() {
        return Stream.of(
                new InvalidMessageTestCase("empty string", ""),
                new InvalidMessageTestCase("whitespace only", "   \t  "),
                new InvalidMessageTestCase("newlines only", "\n\n\n"),
                new InvalidMessageTestCase("missing colon separator", "feat add feature"),
                new InvalidMessageTestCase("no type before colon", ": description"),
                new InvalidMessageTestCase("space in type", "my type: description"),
                new InvalidMessageTestCase("type with colon but no description", "feat:"),
                new InvalidMessageTestCase("type with colon and space but no description", "feat: "),
                new InvalidMessageTestCase("just a colon", ":"),
                new InvalidMessageTestCase("unclosed scope parenthesis", "feat(api: description"),
                new InvalidMessageTestCase("only special characters", "!@#$%^&*()")
        );
    }

    static Stream<FooterTestCase> footerTestCases() {
        return Stream.of(
                new FooterTestCase("Reviewed-by: Alice", "Reviewed-by", "Alice", FooterSeparator.COLON_SPACE),
                new FooterTestCase("Acked-by: Bob", "Acked-by", "Bob", FooterSeparator.COLON_SPACE),
                new FooterTestCase("Signed-off-by: Charlie", "Signed-off-by", "Charlie", FooterSeparator.COLON_SPACE),
                new FooterTestCase("Fixes #123", "Fixes", "123", FooterSeparator.SPACE_HASH),
                new FooterTestCase("Closes #456", "Closes", "456", FooterSeparator.SPACE_HASH),
                new FooterTestCase("Refs #789", "Refs", "789", FooterSeparator.SPACE_HASH),
                new FooterTestCase("BREAKING CHANGE: removed API", "BREAKING CHANGE", "removed API", FooterSeparator.COLON_SPACE),
                new FooterTestCase("BREAKING-CHANGE: removed API", "BREAKING-CHANGE", "removed API", FooterSeparator.COLON_SPACE),
                new FooterTestCase("See-also: related work", "See-also", "related work", FooterSeparator.COLON_SPACE),
                new FooterTestCase("Co-authored-by: Dev <dev@example.com>", "Co-authored-by", "Dev <dev@example.com>", FooterSeparator.COLON_SPACE)
        );
    }

    @Nested @DisplayName("Simple header parsing")
    class SimpleHeaders {
        @Test void parsesMinimalCommit() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature"));
            assertThat(commit.header().type()).isEqualTo("feat");
            assertThat(commit.header().scope()).isNull();
            assertThat(commit.header().description()).isEqualTo("add feature");
            assertThat(commit.header().isBreaking()).isFalse();
            assertThat(commit.body()).isNull();
            assertThat(commit.footers()).isEmpty();
            assertThat(commit.isBreakingChange()).isFalse();
        }

        @Test void parsesCommitWithScope() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat(api): add endpoint"));
            assertThat(commit.header().type()).isEqualTo("feat");
            assertThat(commit.header().scope()).isEqualTo("api");
            assertThat(commit.header().description()).isEqualTo("add endpoint");
        }

        @Test void parsesCommitWithBreakingIndicator() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat!: breaking change"));
            assertThat(commit.header().type()).isEqualTo("feat");
            assertThat(commit.header().isBreaking()).isTrue();
            assertThat(commit.isBreakingChange()).isTrue();
        }

        @Test void parsesCommitWithScopeAndBreaking() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat(api)!: breaking change"));
            assertThat(commit.header().type()).isEqualTo("feat");
            assertThat(commit.header().scope()).isEqualTo("api");
            assertThat(commit.header().isBreaking()).isTrue();
            assertThat(commit.header().description()).isEqualTo("breaking change");
        }

        @Test void preservesRawMessage() {
            String raw = "feat(api): add endpoint";
            var commit = assertSuccess(ConventionalCommitParser.parse(raw));
            assertThat(commit.rawMessage()).isEqualTo(raw);
        }
    }

    @Nested @DisplayName("Standard commit types")
    class StandardTypes {
        @ParameterizedTest(name = "type ''{0}'' is parsed correctly")
        @ValueSource(strings = {"feat", "fix", "docs", "style", "refactor", "perf", "test", "build", "ci", "chore", "revert"})
        void allStandardTypesAreParsed(String type) {
            var commit = assertSuccess(ConventionalCommitParser.parse(type + ": some description"));
            assertThat(commit.header().type()).isEqualTo(type);
            assertThat(commit.header().description()).isEqualTo("some description");
        }

        @ParameterizedTest(name = "type ''{0}'' with scope is parsed correctly")
        @ValueSource(strings = {"feat", "fix", "docs", "style", "refactor", "perf", "test", "build", "ci", "chore", "revert"})
        void allStandardTypesWithScopeAreParsed(String type) {
            var commit = assertSuccess(ConventionalCommitParser.parse(type + "(core): some description"));
            assertThat(commit.header().type()).isEqualTo(type);
            assertThat(commit.header().scope()).isEqualTo("core");
        }
    }

    @Nested @DisplayName("Scope variations")
    class ScopeVariations {
        @ParameterizedTest(name = "scope ''{0}'' is parsed correctly")
        @ValueSource(strings = {"api", "core", "cli", "parser", "config", "lang", "i18n"})
        void variousScopesParsed(String scope) {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat(" + scope + "): description"));
            assertThat(commit.header().scope()).isEqualTo(scope);
        }
        @Test void scopeWithHyphen() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat(my-scope): description"));
            assertThat(commit.header().scope()).isEqualTo("my-scope");
        }
        @Test void scopeWithNumbers() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat(v2): description"));
            assertThat(commit.header().scope()).isEqualTo("v2");
        }
        @Test void emptyScopeParentheses() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat(): description"));
            assertThat(commit.header().scope()).isNull();
        }
        @Test void scopeWithSlash() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat(api/v2): description"));
            assertThat(commit.header().scope()).isEqualTo("api/v2");
        }
    }

    @Nested @DisplayName("Body parsing")
    class BodyParsing {
        @Test void parsesSingleLineBody() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature\n\nThis is the body of the commit."));
            assertThat(commit.body()).isEqualTo("This is the body of the commit.");
        }
        @Test void parsesMultiLineBody() {
            var msg = "feat: add feature\n\nThis is the first line of the body.\nThis is the second line of the body.\nThis is the third line.";
            var commit = assertSuccess(ConventionalCommitParser.parse(msg));
            assertThat(commit.body()).isEqualTo("This is the first line of the body.\nThis is the second line of the body.\nThis is the third line.");
        }
        @Test void parsesMultiParagraphBody() {
            var msg = "feat: add feature\n\nFirst paragraph of the body.\n\nSecond paragraph of the body.";
            var commit = assertSuccess(ConventionalCommitParser.parse(msg));
            assertThat(commit.body()).isEqualTo("First paragraph of the body.\n\nSecond paragraph of the body.");
        }
        @Test void bodyIsNullWhenNotPresent() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature"));
            assertThat(commit.body()).isNull();
        }
        @Test void bodyIsNullWithOnlyBlankLine() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature\n"));
            assertThat(commit.body()).isNull();
        }
        @Test void bodyWithCodeBlocks() {
            var msg = "fix: resolve parsing error\n\nThe parser was failing on inputs like:\n```\nsome: code\n```\nThis has been fixed.";
            var commit = assertSuccess(ConventionalCommitParser.parse(msg));
            assertThat(commit.body()).contains("```");
            assertThat(commit.body()).contains("some: code");
        }
    }

    @Nested @DisplayName("Footer parsing")
    class FooterParsing {
        @Test void parsesColonSpaceFooter() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature\n\nReviewed-by: John"));
            assertThat(commit.footers()).hasSize(1);
            assertThat(commit.footers().get(0).token()).isEqualTo("Reviewed-by");
            assertThat(commit.footers().get(0).value()).isEqualTo("John");
            assertThat(commit.footers().get(0).separator()).isEqualTo(FooterSeparator.COLON_SPACE);
        }
        @Test void parsesSpaceHashFooter() {
            var commit = assertSuccess(ConventionalCommitParser.parse("fix: resolve issue\n\nFixes #123"));
            assertThat(commit.footers()).hasSize(1);
            assertThat(commit.footers().get(0).token()).isEqualTo("Fixes");
            assertThat(commit.footers().get(0).value()).isEqualTo("123");
            assertThat(commit.footers().get(0).separator()).isEqualTo(FooterSeparator.SPACE_HASH);
        }
        @Test void parsesBreakingChangeFooterWithSpace() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature\n\nBREAKING CHANGE: the API has changed"));
            assertThat(commit.isBreakingChange()).isTrue();
            assertThat(commit.footers()).hasSize(1);
            assertThat(commit.footers().get(0).token()).isEqualTo("BREAKING CHANGE");
        }
        @Test void parsesBreakingChangeFooterWithHyphen() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature\n\nBREAKING-CHANGE: the API has changed"));
            assertThat(commit.isBreakingChange()).isTrue();
            assertThat(commit.footers().get(0).token()).isEqualTo("BREAKING-CHANGE");
        }
        @Test void parsesMultipleFooters() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature\n\nReviewed-by: Alice\nRefs #456"));
            assertThat(commit.footers()).hasSize(2);
            assertThat(commit.footers().get(0).token()).isEqualTo("Reviewed-by");
            assertThat(commit.footers().get(1).token()).isEqualTo("Refs");
        }
        @Test void parsesMultiLineFooterValue() {
            var msg = "feat: add feature\n\nBREAKING CHANGE: the entire API has changed\nincluding the constructor and all methods.\nPlease update accordingly.";
            var commit = assertSuccess(ConventionalCommitParser.parse(msg));
            assertThat(commit.footers()).hasSize(1);
            assertThat(commit.footers().get(0).value()).isEqualTo("the entire API has changed\nincluding the constructor and all methods.\nPlease update accordingly.");
        }
        @Test void parsesFooterAfterMultiLineBody() {
            var msg = "feat: add feature\n\nThis is the body.\nIt has multiple lines.\n\nReviewed-by: Bob";
            var commit = assertSuccess(ConventionalCommitParser.parse(msg));
            assertThat(commit.body()).isEqualTo("This is the body.\nIt has multiple lines.");
            assertThat(commit.footers()).hasSize(1);
        }
        @Test void parsesMultipleFootersWithDifferentSeparators() {
            var msg = "fix: resolve issue\n\nSome body text.\n\nReviewed-by: Alice\nFixes #789\nAcked-by: Bob";
            var commit = assertSuccess(ConventionalCommitParser.parse(msg));
            assertThat(commit.footers()).hasSize(3);
            assertThat(commit.footers().get(0)).isEqualTo(new CommitFooter("Reviewed-by", "Alice", FooterSeparator.COLON_SPACE));
            assertThat(commit.footers().get(1)).isEqualTo(new CommitFooter("Fixes", "789", FooterSeparator.SPACE_HASH));
            assertThat(commit.footers().get(2)).isEqualTo(new CommitFooter("Acked-by", "Bob", FooterSeparator.COLON_SPACE));
        }
        @Test void footerWithoutBody() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature\n\nReviewed-by: Alice"));
            assertThat(commit.body()).isNull();
            assertThat(commit.footers()).hasSize(1);
        }
    }

    @Nested @DisplayName("Breaking change detection")
    class BreakingChangeDetection {
        @Test void breakingViaExclamation() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat!: change"));
            assertThat(commit.isBreakingChange()).isTrue();
            assertThat(commit.header().isBreaking()).isTrue();
        }
        @Test void breakingViaFooter() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: change\n\nBREAKING CHANGE: old API removed"));
            assertThat(commit.isBreakingChange()).isTrue();
            assertThat(commit.header().isBreaking()).isFalse();
        }
        @Test void breakingViaHyphenatedFooter() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: change\n\nBREAKING-CHANGE: old API removed"));
            assertThat(commit.isBreakingChange()).isTrue();
        }
        @Test void breakingViaBothExclamationAndFooter() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat!: change\n\nBREAKING CHANGE: old API removed"));
            assertThat(commit.isBreakingChange()).isTrue();
            assertThat(commit.header().isBreaking()).isTrue();
        }
        @Test void notBreakingWhenNoIndicator() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature"));
            assertThat(commit.isBreakingChange()).isFalse();
        }
        @Test void breakingWithScopeAndExclamation() {
            var commit = assertSuccess(ConventionalCommitParser.parse("refactor(runtime)!: drop support for Node 6"));
            assertThat(commit.isBreakingChange()).isTrue();
            assertThat(commit.header().scope()).isEqualTo("runtime");
        }
    }

    @Nested @DisplayName("Combined scenarios")
    class CombinedScenarios {
        @Test void fullCommitWithAllParts() {
            var msg = "feat(api)!: redesign authentication flow\n\nThe authentication flow has been completely redesigned to use\nOAuth 2.0 with PKCE. The old session-based authentication has\nbeen removed.\n\nThis change affects all API endpoints that require authentication.\n\nBREAKING CHANGE: The /auth/login endpoint now requires a code_verifier parameter\nReviewed-by: Alice\nRefs #456";
            var commit = assertSuccess(ConventionalCommitParser.parse(msg));
            assertThat(commit.header().type()).isEqualTo("feat");
            assertThat(commit.header().scope()).isEqualTo("api");
            assertThat(commit.header().isBreaking()).isTrue();
            assertThat(commit.body()).contains("OAuth 2.0 with PKCE");
            assertThat(commit.footers()).hasSize(3);
            assertThat(commit.footers().get(0).token()).isEqualTo("BREAKING CHANGE");
            assertThat(commit.footers().get(2).separator()).isEqualTo(FooterSeparator.SPACE_HASH);
        }
    }

    @Nested @DisplayName("Whitespace handling")
    class WhitespaceHandling {
        @Test void extraSpaceAfterColon() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat:   add feature"));
            assertThat(commit.header().description()).isEqualTo("add feature");
        }
        @Test void descriptionWithTrailingWhitespace() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature   "));
            assertThat(commit.header().description()).isEqualTo("add feature");
        }
        @Test void headerWithLeadingWhitespace() {
            var commit = assertSuccess(ConventionalCommitParser.parse("  feat: add feature"));
            assertThat(commit.header().type()).isEqualTo("feat");
        }
        @Test void trailingNewline() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature\n"));
            assertThat(commit.header().type()).isEqualTo("feat");
            assertThat(commit.body()).isNull();
        }
    }

    @Nested @DisplayName("Parse failures")
    class ParseFailures {
        @Test void emptyMessage() {
            var error = assertFailure(ConventionalCommitParser.parse(""));
            assertThat(error).contains("empty");
        }
        @Test void blankMessage() {
            var error = assertFailure(ConventionalCommitParser.parse("   "));
            assertThat(error).contains("empty");
        }
        @Test void onlyNewlines() {
            var error = assertFailure(ConventionalCommitParser.parse("\n\n\n"));
            assertThat(error).containsIgnoringCase("empty");
        }
        @Test void missingColon() {
            var error = assertFailure(ConventionalCommitParser.parse("feat add feature"));
            assertThat(error).containsIgnoringCase("header");
        }
        @Test void noType() {
            var error = assertFailure(ConventionalCommitParser.parse(": add feature"));
            assertThat(error).containsIgnoringCase("header");
        }
        @Test void onlyTypeAndColon() {
            var error = assertFailure(ConventionalCommitParser.parse("feat:"));
            assertThat(error).containsIgnoringCase("header");
        }
        @Test void typeColonAndWhitespaceOnly() {
            var error = assertFailure(ConventionalCommitParser.parse("feat:   "));
            assertThat(error).containsIgnoringCase("header");
        }
        @Test void randomText() {
            var error = assertFailure(ConventionalCommitParser.parse("just some random text"));
            assertThat(error).containsIgnoringCase("header");
        }
        @Test void unclosedParenthesis() {
            var error = assertFailure(ConventionalCommitParser.parse("feat(api: add endpoint"));
            assertThat(error).containsIgnoringCase("header");
        }
        @Test void typeWithSpaces() {
            var error = assertFailure(ConventionalCommitParser.parse("my feat: add feature"));
            assertThat(error).containsIgnoringCase("header");
        }
    }

    @Nested @DisplayName("Parameterized type-description parsing")
    class ParameterizedTypeDescription {
        @ParameterizedTest(name = "parses ''{0}: {1}''")
        @CsvSource({
                "feat, add new login page",
                "fix, resolve null pointer in parser",
                "docs, update API documentation",
                "style, format code with ktlint",
                "refactor, extract method from controller",
                "perf, optimize database queries",
                "test, add unit tests for parser",
                "build, update Gradle to 8.5",
                "ci, add GitHub Actions workflow",
                "chore, update dependencies",
                "revert, revert commit abc123"
        })
        void parsesTypeDescriptionPair(String type, String description) {
            var commit = assertSuccess(ConventionalCommitParser.parse(type + ": " + description));
            assertThat(commit.header().type()).isEqualTo(type);
            assertThat(commit.header().description()).isEqualTo(description);
            assertThat(commit.header().scope()).isNull();
            assertThat(commit.header().isBreaking()).isFalse();
        }
    }

    @Nested @DisplayName("Parameterized header variations")
    class ParameterizedHeaderVariations {
        @ParameterizedTest(name = "header: ''{0}''")
        @MethodSource("dev.kgidwani.komit.core.parser.ConventionalCommitParserTest#headerTestCases")
        void correctlyParsesHeaderVariations(HeaderTestCase tc) {
            var commit = assertSuccess(ConventionalCommitParser.parse(tc.input()));
            assertThat(commit.header().type()).isEqualTo(tc.expectedType());
            assertThat(commit.header().scope()).isEqualTo(tc.expectedScope());
            assertThat(commit.header().description()).isEqualTo(tc.expectedDescription());
            assertThat(commit.header().isBreaking()).isEqualTo(tc.expectedBreaking());
        }
    }

    @Nested @DisplayName("Parameterized full commit messages")
    class ParameterizedFullMessages {
        @ParameterizedTest(name = "{0}")
        @MethodSource("dev.kgidwani.komit.core.parser.ConventionalCommitParserTest#fullMessageTestCases")
        void correctlyParsesFullMessages(FullMessageTestCase tc) {
            var commit = assertSuccess(ConventionalCommitParser.parse(tc.message()));
            assertThat(commit.header().type()).isEqualTo(tc.expectedType());
            assertThat(commit.header().scope()).isEqualTo(tc.expectedScope());
            assertThat(commit.header().description()).isEqualTo(tc.expectedDescription());
            assertThat(commit.isBreakingChange()).isEqualTo(tc.expectedBreaking());
            if (tc.expectedBodyContains() != null) {
                assertThat(commit.body()).contains(tc.expectedBodyContains());
            } else {
                assertThat(commit.body()).isNull();
            }
            assertThat(commit.footers()).hasSize(tc.expectedFooterCount());
        }
    }

    @Nested @DisplayName("Parameterized invalid messages")
    class ParameterizedInvalidMessages {
        @ParameterizedTest(name = "fails for: {0}")
        @MethodSource("dev.kgidwani.komit.core.parser.ConventionalCommitParserTest#invalidMessages")
        void correctlyRejectsInvalidMessages(InvalidMessageTestCase tc) {
            var result = ConventionalCommitParser.parse(tc.message());
            assertThat(result).isInstanceOf(ParseResult.Failure.class);
        }
    }

    @Nested @DisplayName("Specification examples")
    class SpecExamples {
        @Test void specExample1() {
            var msg = "feat: allow provided config object to extend other configs\n\nBREAKING CHANGE: `extends` key in config file is now used for extending other config files";
            var commit = assertSuccess(ConventionalCommitParser.parse(msg));
            assertThat(commit.header().type()).isEqualTo("feat");
            assertThat(commit.isBreakingChange()).isTrue();
        }
        @Test void specExample2() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat!: send an email to the customer when a product is shipped"));
            assertThat(commit.isBreakingChange()).isTrue();
        }
        @Test void specExample3() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat(api)!: send an email to the customer when a product is shipped"));
            assertThat(commit.header().scope()).isEqualTo("api");
            assertThat(commit.isBreakingChange()).isTrue();
        }
        @Test void specExample4() {
            var msg = "chore!: drop support for Node 6\n\nBREAKING CHANGE: use JavaScript features not available in Node 6.";
            var commit = assertSuccess(ConventionalCommitParser.parse(msg));
            assertThat(commit.isBreakingChange()).isTrue();
            assertThat(commit.footers()).hasSize(1);
        }
        @Test void specExample5() {
            var commit = assertSuccess(ConventionalCommitParser.parse("docs: correct spelling of CHANGELOG"));
            assertThat(commit.body()).isNull();
        }
        @Test void specExample6() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat(lang): add Polish language"));
            assertThat(commit.header().scope()).isEqualTo("lang");
        }
        @Test void specExample7() {
            var msg = "fix: prevent racing of requests\n\nIntroduce a request id and a reference to latest request. Dismiss\nincoming responses other than from latest request.\n\nRemove timeouts which were used to mitigate the racing issue but are\nobsolete now.\n\nReviewed-by: Z\nRefs #123";
            var commit = assertSuccess(ConventionalCommitParser.parse(msg));
            assertThat(commit.body()).contains("request id");
            assertThat(commit.footers()).hasSize(2);
            assertThat(commit.footers().get(0).token()).isEqualTo("Reviewed-by");
        }
    }

    @Nested @DisplayName("Data model")
    class DataModelTests {
        @Test void commitHeaderEquality() {
            var h1 = new CommitHeader("feat", "api", "description", false);
            var h2 = new CommitHeader("feat", "api", "description", false);
            assertThat(h1).isEqualTo(h2);
        }
        @Test void commitHeaderInequality() {
            var h1 = new CommitHeader("feat", "api", "description", false);
            var h2 = new CommitHeader("fix", "api", "description", false);
            assertThat(h1).isNotEqualTo(h2);
        }
        @Test void commitFooterEquality() {
            var f1 = new CommitFooter("Fixes", "123", FooterSeparator.SPACE_HASH);
            var f2 = new CommitFooter("Fixes", "123", FooterSeparator.SPACE_HASH);
            assertThat(f1).isEqualTo(f2);
        }
        @Test void footerSeparatorValues() {
            assertThat(FooterSeparator.values()).containsExactly(FooterSeparator.COLON_SPACE, FooterSeparator.SPACE_HASH);
        }
        @Test void parseResultSuccessWrapsCommit() {
            var commit = new ConventionalCommit(new CommitHeader("feat", null, "test", false), null, List.of(), false, "feat: test");
            var result = new ParseResult.Success(commit);
            assertThat(result.commit()).isEqualTo(commit);
        }
        @Test void parseResultFailureWrapsError() {
            var result = new ParseResult.Failure("something went wrong");
            assertThat(result.error()).isEqualTo("something went wrong");
        }
    }

    @Nested @DisplayName("Additional edge cases")
    class AdditionalEdgeCases {
        @Test void typeWithUnderscore() {
            var commit = assertSuccess(ConventionalCommitParser.parse("my_type: description"));
            assertThat(commit.header().type()).isEqualTo("my_type");
        }
        @Test void typeWithDigits() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat2: description"));
            assertThat(commit.header().type()).isEqualTo("feat2");
        }
        @Test void descriptionWithColons() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: key: value pair support"));
            assertThat(commit.header().description()).isEqualTo("key: value pair support");
        }
        @Test void descriptionWithParentheses() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add method (deprecated)"));
            assertThat(commit.header().description()).isEqualTo("add method (deprecated)");
        }
        @Test void descriptionWithExclamationMark() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: this is exciting!"));
            assertThat(commit.header().description()).isEqualTo("this is exciting!");
            assertThat(commit.header().isBreaking()).isFalse();
        }
        @Test void veryLongDescription() {
            String longDesc = "a".repeat(500);
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: " + longDesc));
            assertThat(commit.header().description()).isEqualTo(longDesc);
        }
        @Test void footerWithEmail() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature\n\nSigned-off-by: John Doe <john@example.com>"));
            assertThat(commit.footers().get(0).value()).isEqualTo("John Doe <john@example.com>");
        }
        @Test void footerWithUrl() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat: add feature\n\nSee-also: https://example.com/docs/api"));
            assertThat(commit.footers().get(0).value()).isEqualTo("https://example.com/docs/api");
        }
        @Test void closesHashFooter() {
            var commit = assertSuccess(ConventionalCommitParser.parse("fix: resolve crash\n\nCloses #42"));
            assertThat(commit.footers().get(0).token()).isEqualTo("Closes");
            assertThat(commit.footers().get(0).value()).isEqualTo("42");
            assertThat(commit.footers().get(0).separator()).isEqualTo(FooterSeparator.SPACE_HASH);
        }
        @Test void scopeWithDots() {
            var commit = assertSuccess(ConventionalCommitParser.parse("feat(com.example): description"));
            assertThat(commit.header().scope()).isEqualTo("com.example");
        }
    }

    @Nested @DisplayName("Parameterized footer parsing")
    class ParameterizedFooters {
        @ParameterizedTest(name = "footer: ''{0}''")
        @MethodSource("dev.kgidwani.komit.core.parser.ConventionalCommitParserTest#footerTestCases")
        void correctlyParsesFooterVariations(FooterTestCase tc) {
            var msg = "feat: test\n\n" + tc.footerLine();
            var commit = assertSuccess(ConventionalCommitParser.parse(msg));
            assertThat(commit.footers()).hasSize(1);
            assertThat(commit.footers().get(0).token()).isEqualTo(tc.expectedToken());
            assertThat(commit.footers().get(0).value()).isEqualTo(tc.expectedValue());
            assertThat(commit.footers().get(0).separator()).isEqualTo(tc.expectedSeparator());
        }
    }
}
