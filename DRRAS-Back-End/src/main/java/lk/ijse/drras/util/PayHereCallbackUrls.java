package lk.ijse.drras.util;

import java.net.URI;
import java.util.List;
import java.util.Locale;

/**
 * Keeps PayHere return and cancel pages on the frontend origin that started checkout.
 * Session storage is origin-specific, so a donor who paid on one Vercel host must return
 * to that same host. Unknown, blank, or non-HTTPS origins keep the configured URL.
 */
public final class PayHereCallbackUrls {

    private PayHereCallbackUrls() {
    }

    public static String forBrowserOrigin(String configuredUrl, String origin, List<String> allowedOrigins) {
        if (configuredUrl == null || configuredUrl.isBlank()) {
            return configuredUrl;
        }
        String configured = configuredUrl.trim();
        String allowed = matchingHttpsOrigin(origin, allowedOrigins);
        if (allowed == null) {
            return configured;
        }
        URI uri;
        try {
            uri = URI.create(configured);
        } catch (IllegalArgumentException exception) {
            return configured;
        }
        String path = uri.getRawPath();
        if (path == null || path.isBlank()) {
            return configured;
        }
        return allowed + path;
    }

    private static String matchingHttpsOrigin(String origin, List<String> allowedOrigins) {
        if (origin == null || origin.isBlank() || allowedOrigins == null || allowedOrigins.isEmpty()) {
            return null;
        }
        String trimmed = origin.trim();
        if (!trimmed.toLowerCase(Locale.ROOT).startsWith("https://")) {
            return null;
        }
        for (String entry : allowedOrigins) {
            if (entry == null || entry.isBlank()) {
                continue;
            }
            for (String allowed : entry.split(",")) {
                String candidate = allowed.trim();
                if (!candidate.isEmpty() && trimmed.equals(candidate)) {
                    return candidate;
                }
            }
        }
        return null;
    }
}
