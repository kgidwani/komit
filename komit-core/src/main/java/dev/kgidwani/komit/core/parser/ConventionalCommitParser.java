package dev.kgidwani.komit.core.parser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses raw commit message strings into {@link ConventionalCommit} instances
 * according to the <a href="https://www.conventionalcommits.org/">Conventional Commits</a> specification.
 */
public final class ConventionalCommitParser {

    private ConventionalCommitParser() {
    }

    private static final Pattern HEADER_REGEX =
            Pattern.compile("^(\\w+)(?:\\(([^)]*)\\))?(!)?\\ *:\\ *(.+)$");

    private static final Pattern FOOTER_REGEX =
            Pattern.compile("^(?:([\\w-]+):\\s(.+)|([\\w-]+)\\s#(.+)|(BREAKING[ -]CHANGE):\\s(.+))$");

    /**
     * Parses a raw commit message into a {@link ConventionalCommit}.
     *
     * @param message the full commit message string
     * @return a {@link ParseResult.Success} containing the parsed commit, or a {@link ParseResult.Failure} with an error description
     */
    public static ParseResult parse(String message) {
        if (message == null || message.isBlank()) {
            return new ParseResult.Failure("Commit message is empty");
        }

        String[] lines = message.split("\n", -1);
        String headerLine = lines[0];

        CommitHeader header = parseHeader(headerLine);
        if (header == null) {
            return new ParseResult.Failure("Invalid commit header: '%s'".formatted(headerLine));
        }

        if (header.description().isBlank()) {
            return new ParseResult.Failure("Commit description is empty");
        }

        List<String> remainingLines = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
            remainingLines.add(lines[i]);
        }

        BodyAndFooters bodyAndFooters = parseBodyAndFooters(remainingLines);

        boolean hasBreakingFooter = bodyAndFooters.footers.stream().anyMatch(f ->
                "BREAKING CHANGE".equals(f.token()) || "BREAKING-CHANGE".equals(f.token()));

        boolean isBreakingChange = header.isBreaking() || hasBreakingFooter;

        return new ParseResult.Success(new ConventionalCommit(
                header,
                bodyAndFooters.body,
                bodyAndFooters.footers,
                isBreakingChange,
                message
        ));
    }

    static CommitHeader parseHeader(String line) {
        Matcher matcher = HEADER_REGEX.matcher(line.trim());
        if (!matcher.matches()) {
            return null;
        }

        String type = matcher.group(1);
        String scope = matcher.group(2);
        if (scope != null && scope.isEmpty()) {
            scope = null;
        }
        boolean isBreaking = "!".equals(matcher.group(3));
        String description = matcher.group(4).trim();

        return new CommitHeader(type, scope, description, isBreaking);
    }

    private static BodyAndFooters parseBodyAndFooters(List<String> lines) {
        if (lines.isEmpty()) {
            return new BodyAndFooters(null, List.of());
        }

        if (!lines.get(0).isBlank()) {
            return new BodyAndFooters(null, List.of());
        }

        List<String> contentLines = lines.subList(1, lines.size());
        if (contentLines.isEmpty()) {
            return new BodyAndFooters(null, List.of());
        }

        Integer footerStartIndex = findFooterBlockStart(contentLines);

        if (footerStartIndex == null) {
            String bodyText = String.join("\n", contentLines).stripTrailing();
            return new BodyAndFooters(bodyText.isEmpty() ? null : bodyText, List.of());
        }

        List<String> bodyLines = contentLines.subList(0, footerStartIndex);
        List<String> footerLines = contentLines.subList(footerStartIndex, contentLines.size());

        String bodyText = String.join("\n", bodyLines).stripTrailing();
        String body = bodyText.isEmpty() ? null : bodyText;

        List<CommitFooter> footers = parseFooterBlock(footerLines);
        return new BodyAndFooters(body, footers);
    }

    private static Integer findFooterBlockStart(List<String> contentLines) {
        int lastBlankIndex = -1;
        for (int i = contentLines.size() - 1; i >= 0; i--) {
            if (contentLines.get(i).isBlank()) {
                lastBlankIndex = i;
                break;
            }
        }

        if (lastBlankIndex >= 0) {
            int candidateStart = lastBlankIndex + 1;
            if (candidateStart < contentLines.size()
                    && isValidFooterBlock(contentLines.subList(candidateStart, contentLines.size()))) {
                return candidateStart;
            }
        }

        if (lastBlankIndex < 0 && isValidFooterBlock(contentLines)) {
            return 0;
        }

        return null;
    }

    private static boolean isValidFooterBlock(List<String> lines) {
        if (lines.isEmpty()) return false;

        if (!isFooterLine(lines.get(0))) return false;

        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) return false;
        }

        return true;
    }

    private static boolean isFooterLine(String line) {
        return FOOTER_REGEX.matcher(line).matches();
    }

    private static List<CommitFooter> parseFooterBlock(List<String> lines) {
        List<FooterAccumulator> footers = new ArrayList<>();

        for (String line : lines) {
            Matcher matcher = FOOTER_REGEX.matcher(line);
            if (matcher.matches()) {
                FooterParts parts = extractFooterParts(matcher);
                footers.add(new FooterAccumulator(parts.token, new StringBuilder(parts.value), parts.separator));
            } else if (!footers.isEmpty()) {
                footers.get(footers.size() - 1).value.append("\n").append(line);
            }
        }

        List<CommitFooter> result = new ArrayList<>();
        for (FooterAccumulator acc : footers) {
            result.add(new CommitFooter(acc.token, acc.value.toString().stripTrailing(), acc.separator));
        }
        return Collections.unmodifiableList(result);
    }

    private static FooterParts extractFooterParts(Matcher matcher) {
        if (matcher.group(5) != null && !matcher.group(5).isEmpty()) {
            return new FooterParts(matcher.group(5), matcher.group(6), FooterSeparator.COLON_SPACE);
        }
        if (matcher.group(1) != null && !matcher.group(1).isEmpty()) {
            return new FooterParts(matcher.group(1), matcher.group(2), FooterSeparator.COLON_SPACE);
        }
        return new FooterParts(matcher.group(3), matcher.group(4), FooterSeparator.SPACE_HASH);
    }

    private record BodyAndFooters(String body, List<CommitFooter> footers) {
    }

    private record FooterParts(String token, String value, FooterSeparator separator) {
    }

    private static class FooterAccumulator {
        final String token;
        final StringBuilder value;
        final FooterSeparator separator;

        FooterAccumulator(String token, StringBuilder value, FooterSeparator separator) {
            this.token = token;
            this.value = value;
            this.separator = separator;
        }
    }
}
