package dev.kgidwani.komit.core.report;

/** ANSI escape codes for terminal color output. */
public enum AnsiColor {
    RED("\u001B[31m"),
    GREEN("\u001B[32m"),
    YELLOW("\u001B[33m"),
    WHITE("\u001B[37m"),
    GRAY("\u001B[90m"),
    RESET("\u001B[0m");

    private final String code;

    AnsiColor(String code) {
        this.code = code;
    }

    /** Returns the ANSI escape sequence for this color. */
    public String code() {
        return code;
    }
}
