package dev.kgidwani.komit.cli.output;

/**
 * Utility class for printing status-prefixed messages to standard output.
 */
public final class ConsoleOutput {

    private ConsoleOutput() {
    }

    /** Prints a message prefixed with a success checkmark. */
    public static void success(String message) {
        System.out.println("\u2713 " + message);
    }

    /** Prints a message prefixed with a warning symbol. */
    public static void warning(String message) {
        System.out.println("\u26A0 " + message);
    }

    /** Prints a message prefixed with an error symbol. */
    public static void error(String message) {
        System.out.println("\u2716 " + message);
    }

    /** Prints an indented informational message. */
    public static void info(String message) {
        System.out.println("  " + message);
    }
}
