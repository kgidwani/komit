package dev.kgidwani.komit.core.config;

/** Configuration for which Git hooks Komit should install and manage. */
public record HooksConfig(
        boolean commitMsg,
        boolean preCommit
) {
    public HooksConfig() {
        this(true, true);
    }
}
