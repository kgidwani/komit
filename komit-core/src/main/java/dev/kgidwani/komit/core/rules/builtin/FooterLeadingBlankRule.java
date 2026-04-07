package dev.kgidwani.komit.core.rules.builtin;

import dev.kgidwani.komit.core.parser.ConventionalCommit;
import dev.kgidwani.komit.core.rules.*;

/**
 * Enforces that a blank line separates the commit body (or header) from the footer section.
 */
public final class FooterLeadingBlankRule implements Rule {

    /** {@inheritDoc} */
    @Override
    public String id() { return "footer-leading-blank"; }

    /** {@inheritDoc} */
    @Override
    public String description() { return "footer must have a leading blank line"; }

    /** {@inheritDoc} */
    @Override
    public RuleResult validate(ConventionalCommit commit, RuleConfig config) {
        if (commit.footers().isEmpty()) return new RuleResult.Pass(id());

        String[] lines = commit.rawMessage().split("\n", -1);
        String firstFooterToken = commit.footers().get(0).token();

        Integer footerLineIndex = findFooterLineIndex(lines, firstFooterToken);
        if (footerLineIndex == null || footerLineIndex == 0) return new RuleResult.Pass(id());

        boolean hasBlankLine = lines[footerLineIndex - 1].isBlank();

        boolean conditionMet = switch (config.applicability()) {
            case ALWAYS -> hasBlankLine;
            case NEVER -> !hasBlankLine;
        };

        if (conditionMet) return new RuleResult.Pass(id());

        String message = switch (config.applicability()) {
            case ALWAYS -> "footer must have a leading blank line";
            case NEVER -> "footer must not have a leading blank line";
        };
        String suggestion = config.applicability() == Applicability.ALWAYS
                ? "Add a blank line before the footer section" : null;
        return new RuleResult.Violation(id(), config.severity(), message, suggestion);
    }

    private Integer findFooterLineIndex(String[] lines, String firstToken) {
        for (int i = lines.length - 1; i >= 0; i--) {
            String line = lines[i];
            if (line.startsWith(firstToken + ": ") || line.startsWith(firstToken + " #")) {
                return i;
            }
        }
        return null;
    }
}
