package lk.ijse.drras.config;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.PropertySourcesPropertyResolver;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class FrontendUrlConfigurationTest {

    @Test
    void localDevelopmentFallsBackToTheViteOrigin() throws Exception {
        assertThat(resolve("application.properties", Map.of()))
                .isEqualTo("http://localhost:5173");
    }

    @Test
    void environmentVariableSelectsTheDeployedFrontend() throws Exception {
        assertThat(resolve("application.properties", Map.of(
                "FRONTEND_BASE_URL", "https://drras.akilaabeysekara.com")))
                .isEqualTo("https://drras.akilaabeysekara.com");
        assertThat(resolve("application-prod.properties", Map.of(
                "FRONTEND_BASE_URL", "https://drras.akilaabeysekara.com")))
                .isEqualTo("https://drras.akilaabeysekara.com");
    }

    @Test
    void productionProfileDoesNotFallBackToLocalhost() throws Exception {
        assertThat(resolve("application-prod.properties", Map.of())).isEmpty();
    }

    private static String resolve(String fileName, Map<String, Object> environment) throws Exception {
        Properties properties = new Properties();
        Path path = Path.of("src/main/resources", fileName);
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
        }

        MutablePropertySources sources = new MutablePropertySources();
        sources.addFirst(new MapPropertySource("test-env", environment));
        sources.addLast(new PropertiesPropertySource(fileName, properties));
        PropertySourcesPropertyResolver resolver = new PropertySourcesPropertyResolver(sources);
        resolver.setIgnoreUnresolvableNestedPlaceholders(false);
        String resolved = resolver.getProperty("app.frontend.url");
        return resolved == null ? "" : resolved;
    }
}
