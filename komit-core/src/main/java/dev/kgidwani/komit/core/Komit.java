package dev.kgidwani.komit.core;

import dev.kgidwani.komit.core.config.ConfigLoader;
import dev.kgidwani.komit.core.config.KomitConfig;
import dev.kgidwani.komit.core.parser.ConventionalCommitParser;
import dev.kgidwani.komit.core.parser.ParseResult;
import dev.kgidwani.komit.core.report.ValidationReport;
import dev.kgidwani.komit.core.rules.RuleEngine;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Main entry point for validating commit messages against conventional commit rules.
 */
public class Komit {

    private final Path projectDir;
    private final KomitConfig config;
    private final RuleEngine ruleEngine;

    /**
     * Creates a Komit instance with the given project directory and configuration.
     *
     * @param projectDir the root directory of the project
     * @param config     the configuration to use, or {@code null} to auto-detect
     */
    public Komit(Path projectDir, KomitConfig config) {
        this.projectDir = projectDir;
        this.config = config;
        this.ruleEngine = RuleEngine.withBuiltinRules();
    }

    /** Creates a Komit instance that auto-detects configuration from the given project directory. */
    public Komit(Path projectDir) {
        this(projectDir, null);
    }

    /** Creates a Komit instance using the current working directory. */
    public Komit() {
        this(Paths.get(".").toAbsolutePath().normalize(), null);
    }

    /**
     * Loads the configuration, returning the pre-set config if available or auto-detecting from project files.
     *
     * @return the resolved configuration
     */
    public KomitConfig loadConfig() {
        if (config != null) return config;
        return new ConfigLoader(projectDir).load();
    }

    /**
     * Validates a commit message string against the given configuration.
     *
     * @param message the commit message to validate
     * @param config  the configuration to use, or {@code null} to auto-detect
     * @return the validation report containing any errors or warnings
     */
    public ValidationReport validate(String message, KomitConfig config) {
        KomitConfig effectiveConfig = config != null ? config : loadConfig();

        ParseResult result = ConventionalCommitParser.parse(message);

        if (result instanceof ParseResult.Success success) {
            var ruleResults = ruleEngine.validate(success.commit(), effectiveConfig.rules());
            return new ValidationReport(message, ruleResults);
        } else if (result instanceof ParseResult.Failure failure) {
            return new ValidationReport(message, List.of(), failure.error());
        }

        return new ValidationReport(message, List.of(), "Unknown parse error");
    }

    /** Validates a commit message string using auto-detected configuration. */
    public ValidationReport validate(String message) {
        return validate(message, null);
    }

    /**
     * Validates a commit message read from a file.
     *
     * @param commitMsgFile path to the file containing the commit message
     * @param config        the configuration to use, or {@code null} to auto-detect
     * @return the validation report, or a report with an error if the file cannot be read
     */
    public ValidationReport validateFile(Path commitMsgFile, KomitConfig config) {
        try {
            String message = Files.readString(commitMsgFile).stripTrailing();
            return validate(message, config);
        } catch (IOException e) {
            return new ValidationReport("", List.of(), "Cannot read file: " + e.getMessage());
        }
    }

    /** Validates a commit message read from a file using auto-detected configuration. */
    public ValidationReport validateFile(Path commitMsgFile) {
        return validateFile(commitMsgFile, null);
    }
}
