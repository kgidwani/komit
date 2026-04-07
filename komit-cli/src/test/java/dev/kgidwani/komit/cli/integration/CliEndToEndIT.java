package dev.kgidwani.komit.cli.integration;

import dev.kgidwani.komit.cli.KomitCli;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end integration tests for the CLI using Picocli's CommandLine directly.
 * Exercises KomitCli.main logic without System.exit by using CommandLine.execute()
 * and capturing stdout/stderr via StringWriter.
 */
@DisplayName("CLI End-to-End Integration Tests")
class CliEndToEndIT {

    private CommandLine cmd;
    private StringWriter stdout;
    private StringWriter stderr;

    @BeforeEach
    void setUp() {
        cmd = new CommandLine(new KomitCli());
        stdout = new StringWriter();
        stderr = new StringWriter();
        cmd.setOut(new PrintWriter(stdout));
        cmd.setErr(new PrintWriter(stderr));
    }

    @Nested
    @DisplayName("check command with valid messages")
    class CheckValidMessages {

        @Test
        @DisplayName("check 'feat: add feature' -- exit code 0, output contains pass indication")
        void checkValidFeatMessage() {
            int exitCode = cmd.execute("check", "feat: add feature");

            assertThat(exitCode).isZero();
            String output = stdout.toString();
            assertThat(output).contains("0 problems, 0 warnings");
        }

        @Test
        @DisplayName("check 'fix(core): resolve bug' -- exit code 0")
        void checkValidFixWithScope() {
            int exitCode = cmd.execute("check", "fix(core): resolve bug");

            assertThat(exitCode).isZero();
        }

        @Test
        @DisplayName("check 'docs: update readme' -- exit code 0")
        void checkValidDocsMessage() {
            int exitCode = cmd.execute("check", "docs: update readme");

            assertThat(exitCode).isZero();
        }

        @Test
        @DisplayName("check 'feat!: breaking change' -- exit code 0")
        void checkBreakingChangeMessage() {
            int exitCode = cmd.execute("check", "feat!: breaking change");

            assertThat(exitCode).isZero();
            String output = stdout.toString();
            assertThat(output).contains("0 problems, 0 warnings");
        }

        @Test
        @DisplayName("check 'refactor(api)!: remove deprecated endpoint' -- exit code 0")
        void checkBreakingChangeWithScope() {
            int exitCode = cmd.execute("check", "refactor(api)!: remove deprecated endpoint");

            assertThat(exitCode).isZero();
        }
    }

    @Nested
    @DisplayName("check command with invalid messages")
    class CheckInvalidMessages {

        @Test
        @DisplayName("check 'bad message' -- exit code 1, output contains error")
        void checkBadMessage() {
            int exitCode = cmd.execute("check", "bad message");

            assertThat(exitCode).isEqualTo(1);
            String output = stderr.toString();
            assertThat(output).containsIgnoringCase("failed to parse");
        }

        @Test
        @DisplayName("check 'foo: invalid type' -- exit code 1, output contains type-enum violation")
        void checkInvalidType() {
            int exitCode = cmd.execute("check", "foo: invalid type");

            assertThat(exitCode).isEqualTo(1);
            String output = stderr.toString();
            assertThat(output).contains("type-enum");
        }

        @Test
        @DisplayName("check with completely unparseable message -- exit code 1")
        void checkUnparseableMessage() {
            int exitCode = cmd.execute("check", "no colon here at all");

            assertThat(exitCode).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("check command with missing arguments")
    class CheckMissingArgs {

        @Test
        @DisplayName("check with no message argument -- exit code != 0")
        void checkNoMessageArg() {
            int exitCode = cmd.execute("check");

            assertThat(exitCode).isNotZero();
        }
    }

    @Nested
    @DisplayName("--version flag")
    class VersionFlag {

        @Test
        @DisplayName("--version shows version string")
        void versionShowsVersionString() {
            int exitCode = cmd.execute("--version");

            assertThat(exitCode).isZero();
            String output = stdout.toString();
            assertThat(output).contains("komit");
            // Version string should contain a version number pattern
            assertThat(output).containsPattern("\\d+\\.\\d+\\.\\d+");
        }
    }

    @Nested
    @DisplayName("--help flag")
    class HelpFlag {

        @Test
        @DisplayName("--help shows usage with subcommand names")
        void helpShowsUsage() {
            int exitCode = cmd.execute("--help");

            assertThat(exitCode).isZero();
            String output = stdout.toString();
            assertThat(output).contains("komit");
            assertThat(output).contains("check");
            assertThat(output).contains("validate");
            assertThat(output).contains("install-hooks");
            assertThat(output).contains("uninstall-hooks");
            assertThat(output).contains("run-staged");
            assertThat(output).contains("init");
            assertThat(output).contains("migrate");
        }

        @Test
        @DisplayName("--help output contains description")
        void helpContainsDescription() {
            int exitCode = cmd.execute("--help");

            assertThat(exitCode).isZero();
            String output = stdout.toString();
            assertThat(output).containsIgnoringCase("commit");
        }
    }

    @Nested
    @DisplayName("No arguments (shows help)")
    class NoArguments {

        @Test
        @DisplayName("Running with no arguments shows usage help")
        void noArgumentsShowsHelp() {
            int exitCode = cmd.execute();

            assertThat(exitCode).isZero();
            String output = stdout.toString();
            assertThat(output).contains("komit");
        }
    }

    @Nested
    @DisplayName("check subcommand help")
    class CheckSubcommandHelp {

        @Test
        @DisplayName("check --help shows check-specific usage")
        void checkHelpShowsUsage() {
            int exitCode = cmd.execute("check", "--help");

            assertThat(exitCode).isZero();
            String output = stdout.toString();
            assertThat(output).containsIgnoringCase("validate");
            assertThat(output).containsIgnoringCase("commit message");
        }
    }
}
