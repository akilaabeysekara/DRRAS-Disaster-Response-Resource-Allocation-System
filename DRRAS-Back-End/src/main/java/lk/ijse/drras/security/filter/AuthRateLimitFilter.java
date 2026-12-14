package lk.ijse.drras.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.ijse.drras.security.StaffAccess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Clock;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fixed one-minute limits for the public write endpoints.
 * The bucket is the direct socket address plus the path. Proxy headers are not read.
 * Authenticated staff calls to victim-request creation are not counted.
 * Current-weather recording stays limited for every caller because it calls OpenWeather.
 */
@Slf4j
@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {

    static final String LOGIN_PATH = "/api/v1/auth/login";
    static final String REGISTER_PATH = "/api/v1/auth/register";
    static final String FORGOT_PASSWORD_PATH = "/api/v1/auth/forgot-password";
    static final String RESET_PASSWORD_PATH = "/api/v1/auth/reset-password";
    static final String VICTIM_REQUEST_PATH = "/api/v1/victim-requests";
    static final String WEATHER_CURRENT_PATH = "/api/v1/weather-data/current";
    static final String CHAT_PATH = "/api/v1/chat/message";
    static final String AI_CHAT_PATH = "/api/v1/ai/chat";
    static final String TOO_MANY_REQUESTS_BODY =
            "{\"status\":429,\"message\":\"Too many requests\",\"data\":null}";

    private static final long WINDOW_MILLIS = 60_000L;
    private static final int MAX_TRACKED_KEYS = 10_000;

    private final int loginLimit;
    private final int registerLimit;
    private final int victimRequestLimit;
    private final int weatherLimit;
    private final int forgotPasswordLimit;
    private final int resetPasswordLimit;
    private final int assistantLimit;
    private final int narrationLimit;
    private final Clock clock;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    @Autowired
    public AuthRateLimitFilter(
            @Value("${drras.rate-limit.login-per-minute:10}") int loginLimit,
            @Value("${drras.rate-limit.register-per-minute:5}") int registerLimit,
            @Value("${drras.rate-limit.victim-requests-per-minute:10}") int victimRequestLimit,
            @Value("${drras.rate-limit.weather-per-minute:6}") int weatherLimit,
            @Value("${drras.rate-limit.forgot-password-per-minute:5}") int forgotPasswordLimit,
            @Value("${drras.rate-limit.reset-password-per-minute:10}") int resetPasswordLimit,
            @Value("${drras.rate-limit.assistant-per-minute:12}") int assistantLimit,
            @Value("${drras.rate-limit.assistant-narration-per-minute:4}") int narrationLimit) {
        this(loginLimit, registerLimit, victimRequestLimit, weatherLimit, forgotPasswordLimit, resetPasswordLimit,
                assistantLimit, narrationLimit, Clock.systemUTC());
    }

    AuthRateLimitFilter(int loginLimit, int registerLimit, int victimRequestLimit, int weatherLimit,
                        int forgotPasswordLimit, int resetPasswordLimit, int assistantLimit, int narrationLimit,
                        Clock clock) {
        this.loginLimit = loginLimit;
        this.registerLimit = registerLimit;
        this.victimRequestLimit = victimRequestLimit;
        this.weatherLimit = weatherLimit;
        this.forgotPasswordLimit = forgotPasswordLimit;
        this.resetPasswordLimit = resetPasswordLimit;
        this.assistantLimit = assistantLimit;
        this.narrationLimit = narrationLimit;
        this.clock = clock;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Integer limit = limitFor(request);
        if (limit == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String address = request.getRemoteAddr() == null ? "unknown" : request.getRemoteAddr();
        String key = address + " " + pathOf(request);
        if (!tryAcquire(key, limit)) {
            log.debug("Rate limit exceeded for {} {}", request.getMethod(), pathOf(request));
            response.setStatus(429);
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/json");
            response.setHeader("Cache-Control", "no-store");
            response.setHeader("Retry-After", Long.toString(retryAfterSeconds()));
            response.getWriter().write(TOO_MANY_REQUESTS_BODY);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private Integer limitFor(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return null;
        }
        String path = pathOf(request);
        if (LOGIN_PATH.equals(path)) {
            return loginLimit;
        }
        if (REGISTER_PATH.equals(path)) {
            return registerLimit;
        }
        if (FORGOT_PASSWORD_PATH.equals(path)) {
            return forgotPasswordLimit;
        }
        if (RESET_PASSWORD_PATH.equals(path)) {
            return resetPasswordLimit;
        }
        if (VICTIM_REQUEST_PATH.equals(path) && !StaffAccess.isStaff()) {
            return victimRequestLimit;
        }
        if (WEATHER_CURRENT_PATH.equals(path)) {
            return weatherLimit;
        }
        if (CHAT_PATH.equals(path)) {
            return assistantLimit;
        }
        if (AI_CHAT_PATH.equals(path)) {
            return narrationLimit;
        }
        return null;
    }

    static String pathOf(HttpServletRequest request) {
        String uri = request.getRequestURI() == null ? "" : request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
            uri = uri.substring(contextPath.length());
        }
        int query = uri.indexOf('?');
        if (query >= 0) {
            uri = uri.substring(0, query);
        }
        if (uri.length() > 1 && uri.endsWith("/")) {
            uri = uri.substring(0, uri.length() - 1);
        }
        return uri;
    }

    private boolean tryAcquire(String key, int limit) {
        long window = clock.instant().toEpochMilli() / WINDOW_MILLIS;
        int[] observed = new int[1];
        windows.compute(key, (ignored, existing) -> {
            Window current = existing;
            if (current == null || current.windowStartMillis != window) {
                current = new Window(window);
            }
            current.count++;
            observed[0] = current.count;
            return current;
        });
        if (windows.size() > MAX_TRACKED_KEYS) {
            windows.entrySet().removeIf(entry -> entry.getValue().windowStartMillis != window);
        }
        return observed[0] <= limit;
    }

    private long retryAfterSeconds() {
        long elapsed = Math.floorMod(clock.instant().toEpochMilli(), WINDOW_MILLIS);
        long remainingMillis = WINDOW_MILLIS - elapsed;
        long seconds = (remainingMillis + 999L) / 1000L;
        return Math.max(1L, seconds);
    }

    private static final class Window {
        private final long windowStartMillis;
        private int count;

        private Window(long windowStartMillis) {
            this.windowStartMillis = windowStartMillis;
        }
    }
}
