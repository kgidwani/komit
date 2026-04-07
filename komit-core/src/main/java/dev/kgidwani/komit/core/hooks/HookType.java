package dev.kgidwani.komit.core.hooks;

/** Supported Git hook types that Komit can manage. */
public enum HookType {
    COMMIT_MSG("commit-msg"),
    PRE_COMMIT("pre-commit");

    private final String fileName;

    HookType(String fileName) {
        this.fileName = fileName;
    }

    /** Returns the Git hook file name (e.g. "commit-msg"). */
    public String fileName() {
        return fileName;
    }

    /** Returns the Gradle task name suffix for this hook type. */
    public String taskName() {
        return switch (this) {
            case COMMIT_MSG -> "Validate";
            case PRE_COMMIT -> "RunStaged";
        };
    }

    /** Returns the Maven goal name for this hook type. */
    public String mavenGoal() {
        return switch (this) {
            case COMMIT_MSG -> "validate";
            case PRE_COMMIT -> "run-staged";
        };
    }
}
