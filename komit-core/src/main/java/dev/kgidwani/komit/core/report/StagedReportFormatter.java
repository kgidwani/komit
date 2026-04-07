package dev.kgidwani.komit.core.report;

import dev.kgidwani.komit.core.staged.CommandResult;
import dev.kgidwani.komit.core.staged.StagedRunResult;

import java.util.List;

/** Formats staged file task results into a human-readable, optionally ANSI-colored string for terminal output. */
public class StagedReportFormatter {

    private final boolean useColor;

    /**
     * @param useColor {@code true} to include ANSI color codes in the output
     */
    public StagedReportFormatter(boolean useColor) {
        this.useColor = useColor;
    }

    /** Creates a formatter with ANSI color output enabled. */
    public StagedReportFormatter() {
        this(true);
    }

    /**
     * Formats the staged run results into a summary string showing each pattern's matched files and command outcomes.
     *
     * @param results     the list of staged run results to format
     * @param hasFailures whether any commands failed
     * @return the formatted report string
     */
    public String format(List<StagedRunResult> results, boolean hasFailures) {
        StringBuilder sb = new StringBuilder();

        sb.append(colored("\u23F5 Running staged file tasks\u2026", AnsiColor.WHITE)).append('\n');
        sb.append('\n');

        boolean anyMatched = false;
        for (var result : results) {
            if (result.matchedFiles().isEmpty()) continue;
            anyMatched = true;

            sb.append(colored("  " + result.pattern(), AnsiColor.WHITE))
                    .append(colored(" \u2014 " + result.matchedFiles().size() + " file(s)", AnsiColor.GRAY))
                    .append('\n');

            for (var cmdResult : result.commandResults()) {
                if (cmdResult.exitCode() == 0) {
                    sb.append(colored("    \u2714 " + cmdResult.command(), AnsiColor.GREEN)).append('\n');
                } else {
                    sb.append(colored("    \u2716 " + cmdResult.command(), AnsiColor.RED)).append('\n');
                    if (!cmdResult.output().isBlank()) {
                        cmdResult.output().lines().forEach(line ->
                                sb.append(colored("      " + line, AnsiColor.GRAY)).append('\n'));
                    }
                }
            }
            sb.append('\n');
        }

        if (!anyMatched) {
            sb.append(colored("  No staged files matched any configured patterns.", AnsiColor.GRAY)).append('\n');
            sb.append('\n');
        }

        if (hasFailures) {
            sb.append(colored("\u2716 Staged file tasks failed. Fix the issues and try again.", AnsiColor.RED)).append('\n');
        } else if (anyMatched) {
            sb.append(colored("\u2714 All tasks passed. Modified files have been re-staged.", AnsiColor.GREEN)).append('\n');
        }

        return sb.toString();
    }

    private String colored(String text, AnsiColor color) {
        if (!useColor) return text;
        return color.code() + text + AnsiColor.RESET.code();
    }
}