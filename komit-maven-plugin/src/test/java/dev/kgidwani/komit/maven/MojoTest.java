package dev.kgidwani.komit.maven;

import org.apache.maven.plugin.AbstractMojo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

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
}
