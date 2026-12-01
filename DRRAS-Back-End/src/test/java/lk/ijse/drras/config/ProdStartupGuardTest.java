package lk.ijse.drras.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProdStartupGuardTest {

    private static final String PASSWORD = "prod-db-password-not-a-placeholder";
    private static final String JWT = "production-jwt-secret-value-0123456789-abcdef";

    private final ProdStartupGuard guard = new ProdStartupGuard();

    @Test
    void developmentProfileDoesNotApplyTheProductionChecks() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("dev");
        environment.setProperty("spring.datasource.url",
                "jdbc:mysql://localhost:3306/drras_db?createDatabaseIfNotExist=true");

        guard.postProcessEnvironment(environment, null);
    }

    @Test
    void productionAcceptsTheComposeDatabase() {
        guard.postProcessEnvironment(production(), null);
    }

    @Test
    void productionRejectsTheLocalDatabaseWithoutWritingSecrets() {
        MockEnvironment environment = production();
        environment.setProperty("spring.datasource.url",
                "jdbc:mysql://127.0.0.1:3306/drras_db?createDatabaseIfNotExist=true");

        assertThatThrownBy(() -> guard.postProcessEnvironment(environment, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageNotContaining(PASSWORD)
                .hasMessageNotContaining(JWT);
    }

    @Test
    void productionRejectsRootPlaceholderSecretsAndWildcardOrigins() {
        MockEnvironment root = production();
        root.setProperty("spring.datasource.username", "root");
        assertThatThrownBy(() -> guard.postProcessEnvironment(root, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("must not be root");

        MockEnvironment placeholder = production();
        placeholder.setProperty("jwt.secretKey", "replace-with-a-long-random-secret");
        assertThatThrownBy(() -> guard.postProcessEnvironment(placeholder, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("placeholder")
                .hasMessageNotContaining("replace-with-a-long-random-secret");

        MockEnvironment wildcard = production();
        wildcard.setProperty("drras.cors.allowed-origins", "*");
        assertThatThrownBy(() -> guard.postProcessEnvironment(wildcard, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Wildcards");
    }

    @Test
    void productionAndDevelopmentCannotBeActiveTogether() {
        MockEnvironment environment = production();
        environment.setActiveProfiles("prod", "dev");

        assertThatThrownBy(() -> guard.postProcessEnvironment(environment, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cannot be active together");
    }

    @Test
    void processorIsRegisteredForStartup() throws Exception {
        String registration = Files.readString(Path.of("src/main/resources/META-INF/spring.factories"));
        assertThat(registration).contains(
                "org.springframework.boot.env.EnvironmentPostProcessor=lk.ijse.drras.config.ProdStartupGuard");
    }

    @Test
    void corsRejectsWildcardsAndKeepsExplicitOrigins() {
        assertThat(CorsConfig.explicitOrigins(List.of(" http://localhost:5173 ", "")))
                .containsExactly("http://localhost:5173");
        assertThat(CorsConfig.explicitOrigins(List.of())).isEmpty();
        assertThat(CorsConfig.explicitOrigins(null)).isEmpty();
        assertThatThrownBy(() -> CorsConfig.explicitOrigins(List.of("https://*.example.com")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Wildcards");
    }

    private static MockEnvironment production() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("prod");
        environment.setProperty("spring.datasource.url",
                "jdbc:mysql://mysql:3306/drras?createDatabaseIfNotExist=false");
        environment.setProperty("spring.datasource.username", "drras_app");
        environment.setProperty("spring.datasource.password", PASSWORD);
        environment.setProperty("jwt.secretKey", JWT);
        environment.setProperty("drras.cors.allowed-origins", "https://drras.example.com");
        return environment;
    }
}
