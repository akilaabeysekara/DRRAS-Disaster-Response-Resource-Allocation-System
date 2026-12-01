package lk.ijse.drras.config;

import lk.ijse.drras.DrrasApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class ProdStartupGuardBootTest {

    @Test
    void productionStartupRejectsLoopbackBeforeOpeningAConnection() {
        List<String> keys = List.of(
                "spring.profiles.active",
                "DB_URL",
                "DB_USERNAME",
                "DB_PASSWORD",
                "JWT_SECRET",
                "CORS_ALLOWED_ORIGINS");
        keys.forEach(System::clearProperty);
        System.setProperty("spring.profiles.active", "prod");
        System.setProperty("DB_URL", "jdbc:mysql://127.0.0.1:1/drras?createDatabaseIfNotExist=false");
        System.setProperty("DB_USERNAME", "drras_app");
        System.setProperty("DB_PASSWORD", "prod-db-password-not-a-placeholder");
        System.setProperty("JWT_SECRET", "production-jwt-secret-value-0123456789-abcdef");
        System.setProperty("CORS_ALLOWED_ORIGINS", "https://drras.example.com");
        try {
            SpringApplication application = new SpringApplication(DrrasApplication.class);
            application.setWebApplicationType(WebApplicationType.NONE);
            Throwable failure = catchThrowable(application::run);

            assertThat(failure).isNotNull();
            assertThat(messages(failure)).anyMatch(message -> message != null && message.contains("loopback"));
            assertThat(messages(failure)).noneMatch(message -> message != null
                    && (message.contains("Communications link failure")
                    || message.contains("Access denied for user")));
        } finally {
            keys.forEach(System::clearProperty);
        }
    }

    private static List<String> messages(Throwable failure) {
        List<String> messages = new ArrayList<>();
        Throwable current = failure;
        while (current != null && messages.size() < 20) {
            messages.add(current.getMessage());
            current = current.getCause();
        }
        return messages;
    }
}
