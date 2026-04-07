package dev.kgidwani.komit.core.rules;

import dev.kgidwani.komit.core.parser.*;

import java.util.List;

public final class TestCommitFactory {

    private TestCommitFactory() {
    }

    public static ConventionalCommit commit() {
        return commit("feat", null, "add new feature", false, null, List.of());
    }

    public static ConventionalCommit commit(String type) {
        return commit(type, null, "add new feature", false, null, List.of());
    }

    public static ConventionalCommit commit(String type, String scope, String description) {
        return commit(type, scope, description, false, null, List.of());
    }

    public static ConventionalCommit commit(String type, String scope, String description,
                                            boolean isBreaking, String body, List<CommitFooter> footers) {
        return commit(type, scope, description, isBreaking, body, footers, null);
    }

    public static ConventionalCommit commit(String type, String scope, String description,
                                            boolean isBreaking, String body, List<CommitFooter> footers,
                                            String rawMessage) {
        CommitHeader header = new CommitHeader(type, scope, description, isBreaking);
        String computedRaw = rawMessage != null ? rawMessage : buildRawMessage(header, body, footers);
        boolean hasBreakingFooter = footers.stream().anyMatch(f ->
                "BREAKING CHANGE".equals(f.token()) || "BREAKING-CHANGE".equals(f.token()));
        return new ConventionalCommit(header, body, footers, isBreaking || hasBreakingFooter, computedRaw);
    }

    public static CommitFooter footer(String token, String value, FooterSeparator separator) {
        return new CommitFooter(token, value, separator);
    }

    public static CommitFooter footer() {
        return new CommitFooter("Reviewed-by", "Alice", FooterSeparator.COLON_SPACE);
    }

    private static String buildRawMessage(CommitHeader header, String body, List<CommitFooter> footers) {
        StringBuilder sb = new StringBuilder();
        sb.append(header.type());
        if (header.scope() != null) sb.append("(").append(header.scope()).append(")");
        if (header.isBreaking()) sb.append("!");
        sb.append(": ").append(header.description());

        if (body != null) sb.append("\n\n").append(body);

        if (!footers.isEmpty()) {
            sb.append("\n\n");
            for (int i = 0; i < footers.size(); i++) {
                if (i > 0) sb.append("\n");
                CommitFooter f = footers.get(i);
                String sep = f.separator() == FooterSeparator.COLON_SPACE ? ": " : " #";
                sb.append(f.token()).append(sep).append(f.value());
            }
        }
        return sb.toString();
    }
}
