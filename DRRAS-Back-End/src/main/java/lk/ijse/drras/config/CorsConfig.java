package lk.ijse.drras.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class CorsConfig {

    //Set per profile (application-dev / application-prod). Empty means no cross-origin access.
    @Value("${drras.cors.allowed-origins:}")
    private List<String> allowedOrigins;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(explicitOrigins(allowedOrigins));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "ngrok-skip-browser-warning"));
        //Bearer tokens are sent in a header, not cookies, so credentials stay disabled
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    //Each entry may itself be comma-separated. Blank entries are ignored.
    //A wildcard would expose every endpoint to any website.
    static List<String> explicitOrigins(List<String> configured) {
        if (configured == null || configured.isEmpty()) {
            return List.of();
        }
        List<String> origins = new ArrayList<>();
        for (String entry : configured) {
            if (entry == null || entry.isBlank()) {
                continue;
            }
            for (String origin : entry.split(",")) {
                String trimmed = origin.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (trimmed.contains("*")) {
                    throw new IllegalStateException(
                            "drras.cors.allowed-origins must list explicit origins. Wildcards are not accepted.");
                }
                origins.add(trimmed);
            }
        }
        return List.copyOf(origins);
    }
}
