package lk.ijse.drras.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.mock.env.MockEnvironment;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DotEnvEnvironmentPostProcessorTest {

    private static final String SECRET = "abcdefghijklmnopqrstuvwxyz012345";

    private final DotEnvEnvironmentPostProcessor processor = new DotEnvEnvironmentPostProcessor();

    @Test
    void intellijParentDirectoryLoadsTheBackendEnvFile() throws Exception {
        Path parent = Files.createTempDirectory("drras-idea");
        Path module = Files.createDirectories(parent.resolve("DRRAS-Back-End"));
        Path classes = Files.createDirectories(module.resolve("target").resolve("classes"));
        Files.writeString(module.resolve(".env"), """
                # generated locally
                export JWT_SECRET=%s
                DB_PASSWORD=db-secret-value
                JWT_SECRET_BASE64=abc+def/0123456789ABCDEF0123456789AB==
                """.formatted(SECRET));

        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("jwt.secretKey", "${JWT_SECRET}");
        processor.apply(environment, DotEnvEnvironmentPostProcessor.candidateFiles(parent, classes));

        assertThat(environment.getProperty("JWT_SECRET")).isEqualTo(SECRET);
        assertThat(environment.getProperty("jwt.secretKey")).isEqualTo(SECRET);
        assertThat(environment.getProperty("DB_PASSWORD")).isEqualTo("db-secret-value");
        assertThat(environment.getProperty("JWT_SECRET_BASE64"))
                .isEqualTo("abc+def/0123456789ABCDEF0123456789AB==");
        assertThat(environment.getPropertySources().get(DotEnvEnvironmentPostProcessor.PROPERTY_SOURCE_NAME))
                .isInstanceOf(MapPropertySource.class);
    }

    @Test
    void workingDirectoryFileWinsAndExistingVariablesAreKept() throws Exception {
        Path parent = Files.createTempDirectory("drras-cwd");
        Path module = Files.createDirectories(parent.resolve("DRRAS-Back-End"));
        Files.writeString(parent.resolve(".env"),
                "JWT_SECRET=from-working-directory-0123456789\nDB_PASSWORD=from-file");
        Files.writeString(module.resolve(".env"), "JWT_SECRET=" + SECRET + "\nDB_PASSWORD=from-module");

        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("DB_PASSWORD", "from-os");
        processor.apply(environment, DotEnvEnvironmentPostProcessor.candidateFiles(parent, null));

        assertThat(environment.getProperty("JWT_SECRET")).isEqualTo("from-working-directory-0123456789");
        assertThat(environment.getProperty("DB_PASSWORD")).isEqualTo("from-os");
    }

    @Test
    void dockerLayoutWithoutAnEnvFileAddsNothing() throws Exception {
        Path app = Files.createTempDirectory("drras-image");
        Path classes = Files.createDirectories(app.resolve("BOOT-INF").resolve("classes"));

        assertThat(DotEnvEnvironmentPostProcessor.moduleDirectory(classes)).isNull();

        MockEnvironment environment = new MockEnvironment();
        processor.apply(environment, DotEnvEnvironmentPostProcessor.candidateFiles(app, classes));

        assertThat(environment.getProperty("JWT_SECRET")).isNull();
        assertThat(propertySource(environment)).isNull();
    }

    @Test
    void compiledModuleIsUsedWhenTheWorkingDirectoryHasNoEnvFile() throws Exception {
        Path elsewhere = Files.createTempDirectory("drras-elsewhere");
        Path module = Files.createTempDirectory("drras-module");
        Path classes = Files.createDirectories(module.resolve("target").resolve("classes"));
        Files.writeString(module.resolve(".env"), "JWT_SECRET=" + SECRET);

        MockEnvironment environment = new MockEnvironment();
        processor.apply(environment, DotEnvEnvironmentPostProcessor.candidateFiles(elsewhere, classes));

        assertThat(environment.getProperty("JWT_SECRET")).isEqualTo(SECRET);
    }

    @Test
    void oversizedFileIsRefusedWithoutEchoingItsContents() throws Exception {
        Path file = Files.createTempFile("drras-env", ".env");
        Files.writeString(file, "JWT_SECRET=" + "a".repeat(70_000));
        MockEnvironment environment = new MockEnvironment();

        assertThatThrownBy(() -> processor.apply(environment, List.of(file)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("unexpectedly large")
                .hasMessageNotContaining("aaaa");
        assertThat(environment.getProperty("JWT_SECRET")).isNull();
    }

    @Test
    void processorRunsAfterConfigImportAndBeforeTheProductionGuard() throws Exception {
        assertThat(processor.getOrder()).isGreaterThan(ConfigDataEnvironmentPostProcessor.ORDER);
        assertThat(processor.getOrder()).isLessThan(new ProdStartupGuard().getOrder());

        String registration = Files.readString(Path.of("src/main/resources/META-INF/spring.factories"));
        String properties = Files.readString(Path.of("src/main/resources/application.properties"));
        assertThat(registration).contains(
                "org.springframework.boot.env.EnvironmentPostProcessor=lk.ijse.drras.config.ProdStartupGuard,"
                        + "lk.ijse.drras.config.DotEnvEnvironmentPostProcessor");
        assertThat(properties).contains(
                "spring.config.import=optional:file:DRRAS-Back-End/.env[.properties],optional:file:.env[.properties]");
    }

    private static PropertySource<?> propertySource(MockEnvironment environment) {
        return environment.getPropertySources().get(DotEnvEnvironmentPostProcessor.PROPERTY_SOURCE_NAME);
    }
}
