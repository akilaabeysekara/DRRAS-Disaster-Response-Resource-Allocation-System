package lk.ijse.drras.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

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
}
