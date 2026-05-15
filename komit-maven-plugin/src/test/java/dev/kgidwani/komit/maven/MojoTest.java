package dev.kgidwani.komit.maven;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoFailureException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MojoTest {

    private static final String MOJO_DESCRIPTOR = "Lorg/apache/maven/plugins/annotations/Mojo;";
    private static final String PARAM_DESCRIPTOR = "Lorg/apache/maven/plugins/annotations/Parameter;";

    static Stream<Arguments> mojoClasses() {
        return Stream.of(
                Arguments.of(ValidateMojo.class, "validate"),
                Arguments.of(CheckMojo.class, "check"),
                Arguments.of(InstallHooksMojo.class, "install-hooks"),
                Arguments.of(UninstallHooksMojo.class, "uninstall-hooks"),
                Arguments.of(RunStagedMojo.class, "run-staged")
        );
    }

    /**
     * Reads the bytecode of a class and returns it as a string for annotation descriptor checks.
     * Maven plugin annotations are compileOnly (provided scope), so they cannot be accessed via
     * reflection at test runtime. Instead, we verify their presence by scanning the compiled
     * class file's constant pool.
     */
    private static String readClassBytesAsString(Class<?> clazz) {
        String resourcePath = clazz.getName().replace('.', '/') + ".class";
        try (var inputStream = clazz.getClassLoader().getResourceAsStream(resourcePath)) {
            assertThat(inputStream)
                    .describedAs("Class file for %s should be loadable", clazz.getSimpleName())
                    .isNotNull();
            byte[] bytes = inputStream.readAllBytes();
            return new String(bytes, java.nio.charset.StandardCharsets.ISO_8859_1);
        } catch (java.io.IOException e) {
            throw new RuntimeException("Failed to read class bytes for " + clazz.getSimpleName(), e);
        }
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("mojoClasses")
    @DisplayName("Mojo can be instantiated")
    void mojoCanBeInstantiated(Class<?> mojoClass, String goalName) throws Exception {
        Object instance = mojoClass.getDeclaredConstructor().newInstance();
        assertThat(instance).isNotNull();
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("mojoClasses")
    @DisplayName("Mojo extends AbstractMojo")
    void mojoExtendsAbstractMojo(Class<?> mojoClass, String goalName) {
        assertThat(AbstractMojo.class).isAssignableFrom(mojoClass);
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("mojoClasses")
    @DisplayName("Mojo has @Mojo annotation with correct goal name in bytecode")
    void mojoHasMojoAnnotationWithCorrectGoalNameInBytecode(Class<?> mojoClass, String goalName) {
        String bytecodeString = readClassBytesAsString(mojoClass);

        // Verify @Mojo annotation descriptor is present in bytecode
        assertThat(bytecodeString)
                .describedAs("@Mojo annotation descriptor in %s bytecode", mojoClass.getSimpleName())
                .contains(MOJO_DESCRIPTOR);

        // Verify the goal name is present in the class constant pool
        assertThat(bytecodeString)
                .describedAs("Goal name '%s' in %s bytecode", goalName, mojoClass.getSimpleName())
                .contains(goalName);
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("mojoClasses")
    @DisplayName("Mojo has @Parameter annotations in bytecode")
    void mojoHasParameterAnnotationsInBytecode(Class<?> mojoClass, String goalName) {
        String bytecodeString = readClassBytesAsString(mojoClass);

        assertThat(bytecodeString)
                .describedAs("@Parameter annotation descriptor in %s bytecode", mojoClass.getSimpleName())
                .contains(PARAM_DESCRIPTOR);
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("mojoClasses")
    @DisplayName("Mojo has basedir field")
    void mojoHasBasedirField(Class<?> mojoClass, String goalName) throws Exception {
        Field basedirField = mojoClass.getDeclaredField("basedir");
        assertThat(basedirField).isNotNull();
        assertThat(basedirField.getType()).isEqualTo(String.class);
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("mojoClasses")
    @DisplayName("Mojo has skip field defaulting to false")
    void mojoHasSkipField(Class<?> mojoClass, String goalName) throws Exception {
        Field skipField = mojoClass.getDeclaredField("skip");
        assertThat(skipField.getType()).isEqualTo(boolean.class);

        Object mojo = mojoClass.getDeclaredConstructor().newInstance();
        skipField.setAccessible(true);
        assertThat(skipField.getBoolean(mojo)).isFalse();
    }

    @Test
    @DisplayName("ValidateMojo has from and to parameters")
    void validateMojoHasFromAndToParameters() throws Exception {
        Field fromField = ValidateMojo.class.getDeclaredField("from");
        assertThat(fromField).isNotNull();
        assertThat(fromField.getType()).isEqualTo(String.class);

        Field toField = ValidateMojo.class.getDeclaredField("to");
        assertThat(toField).isNotNull();
        assertThat(toField.getType()).isEqualTo(String.class);
    }

    @Test
    @DisplayName("CheckMojo has message parameter")
    void checkMojoHasMessageParameter() throws Exception {
        Field messageField = CheckMojo.class.getDeclaredField("message");
        assertThat(messageField).isNotNull();
        assertThat(messageField.getType()).isEqualTo(String.class);
    }

    @Test
    @DisplayName("ValidateMojo to field has default value HEAD")
    void validateMojoToFieldHasDefaultValueHead() throws Exception {
        ValidateMojo mojo = new ValidateMojo();
        Field toField = ValidateMojo.class.getDeclaredField("to");
        toField.setAccessible(true);
        assertThat(toField.get(mojo)).isEqualTo("HEAD");
    }

    @Test
    @DisplayName("ValidateMojo from field defaults to null")
    void validateMojoFromFieldDefaultsToNull() throws Exception {
        ValidateMojo mojo = new ValidateMojo();
        Field fromField = ValidateMojo.class.getDeclaredField("from");
        fromField.setAccessible(true);
        assertThat(fromField.get(mojo)).isNull();
    }

    // --- CheckMojo execute() tests ---

    @Test
    @DisplayName("CheckMojo execute succeeds with valid conventional commit")
    void checkMojoExecuteSucceedsWithValidMessage(@TempDir Path tempDir) throws Exception {
        CheckMojo mojo = new CheckMojo();
        setField(mojo, "message", "feat: add new feature");
        setField(mojo, "basedir", tempDir.toString());

        mojo.execute(); // should not throw
    }

    @Test
    @DisplayName("CheckMojo execute throws MojoFailureException for invalid message")
    void checkMojoExecuteThrowsForInvalidMessage(@TempDir Path tempDir) {
        CheckMojo mojo = new CheckMojo();
        setField(mojo, "message", "bad message without type");
        setField(mojo, "basedir", tempDir.toString());

        assertThatThrownBy(mojo::execute)
                .isInstanceOf(MojoFailureException.class);
    }

    // --- ValidateMojo execute() tests ---

    @Test
    @DisplayName("ValidateMojo execute succeeds with valid HEAD commit")
    void validateMojoExecuteSucceedsWithValidHeadCommit(@TempDir Path tempDir) throws Exception {
        // Init a git repo and make a valid conventional commit
        initGitRepoWithCommit(tempDir, "fix: resolve bug");

        ValidateMojo mojo = new ValidateMojo();
        setField(mojo, "basedir", tempDir.toString());
        setField(mojo, "to", "HEAD");

        mojo.execute(); // should not throw
    }

    @Test
    @DisplayName("ValidateMojo execute throws for invalid HEAD commit")
    void validateMojoExecuteThrowsForInvalidHeadCommit(@TempDir Path tempDir) throws Exception {
        initGitRepoWithCommit(tempDir, "bad commit message");

        ValidateMojo mojo = new ValidateMojo();
        setField(mojo, "basedir", tempDir.toString());
        setField(mojo, "to", "HEAD");

        assertThatThrownBy(mojo::execute)
                .isInstanceOf(MojoFailureException.class);
    }

    // --- InstallHooksMojo execute() tests ---

    @Test
    @DisplayName("InstallHooksMojo execute does not fail when not a git repository")
    void installHooksMojoExecuteDoesNotFailOutsideGitRepo(@TempDir Path tempDir) {
        InstallHooksMojo mojo = new InstallHooksMojo();
        setField(mojo, "basedir", tempDir.toString());

        mojo.execute(); // no .git present, must not throw
    }

    // --- skip tests ---

    @Test
    @DisplayName("CheckMojo execute skips validation when skip=true")
    void checkMojoExecuteSkipsWhenSkipTrue(@TempDir Path tempDir) throws Exception {
        CheckMojo mojo = new CheckMojo();
        setField(mojo, "message", "bad message without type");
        setField(mojo, "basedir", tempDir.toString());
        setField(mojo, "skip", true);

        mojo.execute(); // invalid message, but skip=true so it must not throw
    }

    @Test
    @DisplayName("ValidateMojo execute skips validation when skip=true")
    void validateMojoExecuteSkipsWhenSkipTrue(@TempDir Path tempDir) throws Exception {
        initGitRepoWithCommit(tempDir, "bad commit message");

        ValidateMojo mojo = new ValidateMojo();
        setField(mojo, "basedir", tempDir.toString());
        setField(mojo, "to", "HEAD");
        setField(mojo, "skip", true);

        mojo.execute(); // invalid commit, but skip=true so it must not throw
    }

    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set field " + fieldName, e);
        }
    }

    private static void initGitRepoWithCommit(Path dir, String commitMessage) throws Exception {
        run(dir, "git", "init");
        run(dir, "git", "config", "user.email", "test@test.com");
        run(dir, "git", "config", "user.name", "Test");
        Files.writeString(dir.resolve("README.md"), "test");
        run(dir, "git", "add", ".");
        run(dir, "git", "commit", "-m", commitMessage);
    }

    private static void run(Path dir, String... cmd) throws Exception {
        int exit = new ProcessBuilder(cmd)
                .directory(dir.toFile())
                .redirectErrorStream(true)
                .start()
                .waitFor();
        if (exit != 0) {
            throw new RuntimeException("Command failed: " + String.join(" ", cmd));
        }
    }
}
