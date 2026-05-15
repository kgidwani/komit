# Komit

[![CI](https://github.com/kgidwani/komit/actions/workflows/ci.yml/badge.svg)](https://github.com/kgidwani/komit/actions/workflows/ci.yml)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Java 17+](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://openjdk.org/)

**The JVM-native toolkit for commit conventions, staged-file linting, and Git hooks.**

The JavaScript ecosystem has commitlint, lint-staged, and husky. The JVM ecosystem has fragmented, single-purpose plugins that each solve one piece of the puzzle — or nothing at all. Komit fills this gap as a single toolkit that provides commit validation, staged-file linting, and git hook management, with a zero-migration-friction design: polyglot teams can reuse their existing commitlint and lint-staged configs directly.

## Why Komit?

| Problem | Before Komit | With Komit |
|---------|-------------|------------|
| No native commit linter | Install Node.js or write regex shell scripts | Built-in Conventional Commits parser + 15 rules |
| No lint-staged equivalent | Linters run on ALL files (slow) or not at all | `staged:` config runs tools on staged files only |
| No unified tool | 5+ separate plugins to wire together | Single config file for everything |
| No build-tool parity | Tools support Maven OR Gradle, not both | First-class support for both |
| No ecosystem compatibility | Each tool has its own format | Reads existing commitlint + lint-staged configs |

## Quick Start

### Maven Plugin

Add the plugin inside the `<build><plugins>` section of your `pom.xml`:

```xml
<project>
    ...
    <build>
        <plugins>
            <plugin>
                <groupId>dev.kgidwani</groupId>
                <artifactId>komit-maven-plugin</artifactId>
                <version>0.1.1</version>
                <executions>
                    <execution>
                        <goals>
                            <goal>install-hooks</goal>
                        </goals>
                        <phase>initialize</phase>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

That's it — Git hooks are installed on the next `mvn` run. Available goals:

```bash
mvn komit:validate                              # Validate HEAD commit
mvn komit:check -Dkomit.message="feat: hello"   # Check a specific message
mvn komit:install-hooks                          # Install git hooks
mvn komit:uninstall-hooks                        # Remove git hooks
mvn komit:run-staged                             # Run linters on staged files
```

Any goal can be skipped by passing `-Dkomit.skip=true` (useful for CI or local
overrides):

```bash
mvn verify -Dkomit.skip=true                    # Skip all Komit goals
```

### Staged-file Linting (`run-staged`)

Komit can run linters/formatters only on staged files — the JVM equivalent of [lint-staged](https://github.com/okonet/lint-staged).

Add a `staged` section to `.komit.yml`:

```yaml
staged:
  "*.java":
    - google-java-format --replace
  "*.kt":
    - ktlint --format
```

You can also chain multiple tools per pattern. For example, format first then lint:

```yaml
staged:
  "*.java":
    - google-java-format --replace
    - checkstyle -c /google_checks.xml
```

If any command in the chain fails, subsequent commands are skipped and the commit is blocked.

Then run before committing (or let the `pre-commit` hook do it automatically):

```bash
# Maven
mvn komit:run-staged

# CLI
komit run-staged
```

Example output when a formatter fixes staged files:

```
⏵ Running staged file tasks…

  *.java — 2 file(s)
    ✔ google-java-format --replace

  *.kt — 1 file(s)
    ✔ ktlint --format

✔ All tasks passed. Modified files have been re-staged.
```

If a linter fails, the commit is blocked and the error output is shown:

```
⏵ Running staged file tasks…

  *.java — 2 file(s)
    ✔ google-java-format --replace
    ✖ checkstyle -c /google_checks.xml
      [ERROR] src/main/java/com/example/App.java:15:5: Missing a Javadoc comment. [MissingJavadoc]
      [ERROR] src/main/java/com/example/App.java:23:1: Line is longer than 120 characters. [LineLength]
      [ERROR] src/main/java/com/example/UserService.java:8: Unused import - java.util.HashMap. [UnusedImports]

✖ Staged file tasks failed. Fix the issues and try again.
```

## Configuration

### Native format (`.komit.yml`)

A single file that combines commit rules, hooks, and staged-file linting:

```yaml
extends:
  - conventional

rules:
  header-max-length: [2, "always", 120]
  type-enum: [2, "always", [feat, fix, docs, refactor, test, chore]]

hooks:
  commit-msg: true
  pre-commit: true

staged:
  "*.kt":
    - ktlint --format
  "*.java":
    - google-java-format --replace
```

### commitlint + lint-staged Compatibility

Already using commitlint and lint-staged? Komit reads your existing configs with zero changes:

```yaml
# .commitlintrc.yml — works in BOTH commitlint AND Komit
extends:
  - "@commitlint/config-conventional"
rules:
  header-max-length: [2, "always", 100]
  subject-case: [2, "never", [sentence-case, start-case, pascal-case, upper-case]]
```

```yaml
# .lintstagedrc.yml — works in BOTH lint-staged AND Komit
"*.kt":
  - ktlint --format
"*.java":
  - google-java-format --replace
```

When both files are present, Komit merges them automatically. Ready to consolidate? Run `komit migrate` to generate a single `.komit.yml`.

## Built-in Rules

All 15 rule IDs are identical to [commitlint](https://commitlint.js.org/) for drop-in compatibility.

| Rule ID | Description | Default |
|---------|-------------|---------|
| `type-enum` | Type must be from allowed list | error |
| `type-empty` | Type must not be empty | error |
| `type-case` | Type must be lowercase | error |
| `scope-enum` | Scope must be from allowed list | off |
| `scope-case` | Scope must be lowercase | error |
| `subject-empty` | Subject must not be empty | error |
| `subject-case` | Subject must not be Sentence/Start/Pascal/UPPER case | error |
| `subject-max-length` | Maximum subject length | off |
| `subject-min-length` | Minimum subject length | off |
| `subject-full-stop` | Subject must not end with `.` | error |
| `header-max-length` | Maximum header length | error: 100 |
| `header-trim` | No leading/trailing whitespace | error |
| `body-leading-blank` | Blank line before body | warn |
| `body-max-line-length` | Maximum body line length | error: 100 |
| `footer-leading-blank` | Blank line before footer | warn |

Rules support both commitlint's array syntax (`[2, "always", value]`) and a more readable object format.

## Migrating from commitlint

```bash
# Auto-detect and convert .commitlintrc.yml + .lintstagedrc.yml → .komit.yml
komit migrate

# Then optionally remove Node.js dependencies if you no longer need them
npm uninstall @commitlint/cli @commitlint/config-conventional lint-staged husky
```

See the configuration section above for supported config formats.

## CLI

Download the fat JAR from releases, or build from source:

```bash
mvn package -pl komit-cli -am
java -jar komit-cli/target/komit-cli-0.1.0-SNAPSHOT.jar --help
```

```bash
# Initialize configuration
komit init --install-hooks

# Validate a commit message
komit check "feat(api): add user endpoint"

# Run linters on staged files
komit run-staged
```

## Library Usage (Advanced)

Most users only need the Maven plugin above. If you want to call Komit's API programmatically from your own Java code (e.g., a custom CI check or a testing harness), add the BOM and core dependency:

```xml
<project>
    ...
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>dev.kgidwani</groupId>
                <artifactId>komit-bom</artifactId>
                <version>0.1.1</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <dependency>
            <groupId>dev.kgidwani</groupId>
            <artifactId>komit-core</artifactId>
        </dependency>
    </dependencies>
</project>
```

Then use it in your code:

```java
var komit = new Komit(projectDir);
var report = komit.validate("feat(api): add user endpoint");

if (!report.isValid()) {
    report.errors().forEach(v -> System.out.println(v.message()));
}
```

## Modules

| Module | Coordinates | Description |
|--------|-------------|-------------|
| **komit-maven-plugin** | `dev.kgidwani:komit-maven-plugin` | Maven plugin (start here) |
| **komit-cli** | `dev.kgidwani:komit-cli` | CLI application (picocli) |
| **komit-core** | `dev.kgidwani:komit-core` | Core library — parser, rules, config, hooks, staged runner |
| **komit-bom** | `dev.kgidwani:komit-bom` | BOM for version alignment |

## Requirements

- **Java 17+**
- **Git** on PATH

## Support

Use [GitHub Issues](https://github.com/kgidwani/komit/issues) to report bugs or request features.

## Contributing

1. Fork and clone the repository
2. Ensure you have JDK 17+ and Maven 3.9+ installed
3. Run `mvn verify` to confirm the build works
4. Run `java -jar komit-cli/target/komit-cli-0.1.0-SNAPSHOT.jar init --install-hooks` to set up commit hooks

### Build

```bash
mvn clean verify           # Build all modules + run all tests
mvn test                   # Run unit tests only
mvn test -pl komit-core    # Run core tests only
```

### Project Structure

```
komit/
├── komit-core/           Core library (parser, rules, config, hooks, staged runner)
├── komit-cli/            CLI application (picocli, fat JAR)
├── komit-maven-plugin/   Maven plugin
└── komit-bom/            BOM for version alignment
```

### Commit Messages

This project uses [Conventional Commits](https://www.conventionalcommits.org/). The Komit tool validates its own commits (dogfooding).

Format: `type(scope): description`

Types: `feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`, `revert`

### Adding a New Rule

1. Create a new class implementing `Rule` in `komit-core/src/main/java/.../rules/builtin/`
2. Register it in `BuiltinRules.java`
3. Add tests in `komit-core/src/test/java/.../rules/builtin/`
4. If it matches a commitlint rule, use the same ID

### Pull Requests

- One feature/fix per PR
- Include tests
- Follow the existing code style
- Commit messages must pass `komit check`

## License

[Apache License 2.0](LICENSE)

## Project Status

Active development. This project is in early development (0.x). APIs may change before 1.0.
