package lk.ijse.drras.config;

import lk.ijse.drras.db.DrrasSchemaMigrate;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Profiles;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

/**
 * Fails production startup before a connection is opened when the profile would use the
 * development database, a placeholder secret, or a wildcard origin. Values are not logged.
 */
public final class ProdStartupGuard implements EnvironmentPostProcessor, Ordered {

    static final Set<String> PLACEHOLDERS = Set.of(
            "replace-with-a-long-random-secret",
            "replace-with-at-least-32-bytes-of-random-data",
            "replace-with-a-long-random-password",
            "replace-with-a-different-long-random-password",
            "replace-with-a-production-database-password",
            "your-database-password",
            "changeme",
            "password",
            "secret"
    );

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        if (!environment.acceptsProfiles(Profiles.of("prod"))) {
            return;
        }
        if (environment.acceptsProfiles(Profiles.of("dev"))) {
            throw new IllegalStateException("The prod and dev profiles cannot be active together.");
        }
        assertProduction(environment);
    }

    static void assertProduction(ConfigurableEnvironment environment) {
        String url = property(environment, "spring.datasource.url");
        try {
            DrrasSchemaMigrate.refuseUnsafeTarget(url);
        } catch (RuntimeException refusal) {
            throw new IllegalStateException(safeMessage(refusal));
        }

        String username = property(environment, "spring.datasource.username");
        if (username == null || username.isBlank()) {
            throw new IllegalStateException("spring.datasource.username must be set. The value is not written here.");
        }
        if ("root".equalsIgnoreCase(username.trim())) {
            throw new IllegalStateException("Production DB_USERNAME must not be root.");
        }

        requireConfiguredSecret("spring.datasource.password", property(environment, "spring.datasource.password"), 1);
        requireConfiguredSecret("jwt.secretKey", property(environment, "jwt.secretKey"), 32);
        requireOrigins(property(environment, "drras.cors.allowed-origins"));
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    private static void requireConfiguredSecret(String name, String value, int minimumLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(name + " must be set. The value is not written here.");
        }
        String trimmed = value.trim();
        if (trimmed.getBytes(StandardCharsets.UTF_8).length < minimumLength) {
            throw new IllegalStateException(name + " is too short. The value is not written here.");
        }
        if (PLACEHOLDERS.contains(trimmed.toLowerCase(Locale.ROOT)) || PLACEHOLDERS.contains(trimmed)) {
            throw new IllegalStateException(name + " is still a placeholder. The value is not written here.");
        }
    }

    private static void requireOrigins(String origins) {
        if (origins == null || origins.isBlank()) {
            throw new IllegalStateException(
                    "drras.cors.allowed-origins must list the deployed frontend origins. Wildcards are not accepted.");
        }
        boolean any = false;
        for (String origin : origins.split(",")) {
            String trimmed = origin.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            any = true;
            if (trimmed.contains("*") || (!trimmed.startsWith("https://") && !trimmed.startsWith("http://"))) {
                throw new IllegalStateException(
                        "drras.cors.allowed-origins must list explicit http or https origins. Wildcards are not accepted.");
            }
        }
        if (!any) {
            throw new IllegalStateException(
                    "drras.cors.allowed-origins must list the deployed frontend origins. Wildcards are not accepted.");
        }
    }

    private static String property(ConfigurableEnvironment environment, String key) {
        try {
            return environment.getProperty(key);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(key + " must be set. The value is not written here.");
        }
    }

    private static String safeMessage(RuntimeException refusal) {
        String message = refusal.getMessage();
        if (message == null || message.isBlank()) {
            return "Production database URL was refused. The URL is not written here.";
        }
        return message;
    }
}
