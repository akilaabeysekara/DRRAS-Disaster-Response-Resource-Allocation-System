package lk.ijse.drras.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CorsConfigContextTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(CorsConfig.class);

    @Test
    void wildcardOriginPreventsTheContextFromStarting() {
        runner.withPropertyValues("drras.cors.allowed-origins=https://*.example.com")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).hasStackTraceContaining("Wildcards");
                });
    }

    @Test
    void localhostDevelopmentOriginStarts() {
        runner.withPropertyValues("drras.cors.allowed-origins=http://localhost:5173")
                .run(context -> assertThat(context).hasNotFailed());
    }

    @Test
    void commaSeparatedOriginsAreTrimmedAndBothAccepted() {
        runner.withPropertyValues(
                        "drras.cors.allowed-origins=https://akilaabeysekara.com, https://drras-frontend.vercel.app, https://drras.akilaabeysekara.com")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    CorsConfigurationSource source = context.getBean(CorsConfigurationSource.class);
                    CorsConfiguration config = source.getCorsConfiguration(
                            new MockHttpServletRequest("GET", "/api/v1/alerts"));
                    assertThat(config).isNotNull();
                    assertThat(config.getAllowedOrigins()).containsExactly(
                            "https://akilaabeysekara.com",
                            "https://drras-frontend.vercel.app",
                            "https://drras.akilaabeysekara.com");
                    assertThat(config.checkOrigin("https://akilaabeysekara.com"))
                            .isEqualTo("https://akilaabeysekara.com");
                    assertThat(config.checkOrigin("https://drras-frontend.vercel.app"))
                            .isEqualTo("https://drras-frontend.vercel.app");
                    assertThat(config.checkOrigin("https://drras.akilaabeysekara.com"))
                            .isEqualTo("https://drras.akilaabeysekara.com");
                    assertThat(config.checkOrigin("https://evil.example")).isNull();
                    assertThat(config.getAllowCredentials()).isFalse();
                    assertThat(config.getAllowedMethods())
                            .containsExactly("GET", "POST", "PUT", "DELETE", "OPTIONS");
                    assertThat(config.getAllowedHeaders())
                            .contains("Authorization", "Content-Type", "ngrok-skip-browser-warning");
                });
    }

    @Test
    void oneUnsplitEntryStillYieldsBothOrigins() {
        assertThat(CorsConfig.explicitOrigins(List.of(
                " https://akilaabeysekara.com, https://drras-frontend.vercel.app, https://drras.akilaabeysekara.com ")))
                .containsExactly(
                        "https://akilaabeysekara.com",
                        "https://drras-frontend.vercel.app",
                        "https://drras.akilaabeysekara.com");
    }
}
