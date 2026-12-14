package lk.ijse.drras.security.filter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class AuthRateLimitFilterTest {

    private final FilterChain chain = mock(FilterChain.class);
    private final MutableClock clock = new MutableClock(Instant.parse("2026-12-01T00:00:00Z"));
    private final AuthRateLimitFilter filter = new AuthRateLimitFilter(10, 5, 10, 6, 5, 10, 12, 4, clock);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void loginRegisterAndAnonymousReportsHaveSeparateLimits() throws Exception {
        for (int i = 0; i < 10; i++) {
            assertThat(post(AuthRateLimitFilter.LOGIN_PATH, "10.0.0.1").getStatus()).isEqualTo(200);
        }
        MockHttpServletResponse blockedLogin = post(AuthRateLimitFilter.LOGIN_PATH, "10.0.0.1");
        assertTooManyRequests(blockedLogin);

        for (int i = 0; i < 5; i++) {
            assertThat(post(AuthRateLimitFilter.REGISTER_PATH, "10.0.0.1").getStatus()).isEqualTo(200);
        }
        assertTooManyRequests(post(AuthRateLimitFilter.REGISTER_PATH, "10.0.0.1"));
        assertThat(post(AuthRateLimitFilter.LOGIN_PATH, "10.0.0.2").getStatus()).isEqualTo(200);

        clock.advance(Duration.ofSeconds(59));
        assertTooManyRequests(post(AuthRateLimitFilter.LOGIN_PATH, "10.0.0.1"));
        clock.advance(Duration.ofSeconds(1));
        assertThat(post(AuthRateLimitFilter.LOGIN_PATH, "10.0.0.1").getStatus()).isEqualTo(200);
    }

    @Test
    void passwordResetRequestsHaveSeparateLimits() throws Exception {
        for (int i = 0; i < 5; i++) {
            assertThat(post(AuthRateLimitFilter.FORGOT_PASSWORD_PATH, "192.0.2.50").getStatus()).isEqualTo(200);
        }
        assertTooManyRequests(post(AuthRateLimitFilter.FORGOT_PASSWORD_PATH, "192.0.2.50"));
        assertThat(post(AuthRateLimitFilter.RESET_PASSWORD_PATH, "192.0.2.50").getStatus()).isEqualTo(200);
        assertThat(post(AuthRateLimitFilter.LOGIN_PATH, "192.0.2.50").getStatus()).isEqualTo(200);

        for (int i = 0; i < 10; i++) {
            assertThat(post(AuthRateLimitFilter.RESET_PASSWORD_PATH, "192.0.2.51").getStatus()).isEqualTo(200);
        }
        assertTooManyRequests(post(AuthRateLimitFilter.RESET_PASSWORD_PATH, "192.0.2.51"));
        assertThat(post(AuthRateLimitFilter.FORGOT_PASSWORD_PATH, "192.0.2.51").getStatus()).isEqualTo(200);
    }

    @Test
    void assistantPostsAreLimitedSeparatelyFromNarration() throws Exception {
        for (int i = 0; i < 12; i++) {
            assertThat(post(AuthRateLimitFilter.CHAT_PATH, "192.0.2.60").getStatus()).isEqualTo(200);
        }
        assertTooManyRequests(post(AuthRateLimitFilter.CHAT_PATH, "192.0.2.60"));
        for (int i = 0; i < 4; i++) {
            assertThat(post(AuthRateLimitFilter.AI_CHAT_PATH, "192.0.2.60").getStatus()).isEqualTo(200);
        }
        assertTooManyRequests(post(AuthRateLimitFilter.AI_CHAT_PATH, "192.0.2.60"));
        assertThat(post(AuthRateLimitFilter.CHAT_PATH, "192.0.2.61").getStatus()).isEqualTo(200);
    }

    @Test
    void retryAfterIsTheRemainingWindowAndAtLeastOneSecond() throws Exception {
        for (int i = 0; i < 10; i++) {
            assertThat(post(AuthRateLimitFilter.LOGIN_PATH, "192.0.2.40").getStatus()).isEqualTo(200);
        }

        MockHttpServletResponse atWindowStart = post(AuthRateLimitFilter.LOGIN_PATH, "192.0.2.40");
        assertThat(atWindowStart.getStatus()).isEqualTo(429);
        assertThat(atWindowStart.getHeader("Retry-After")).isEqualTo("60");

        clock.advance(Duration.ofSeconds(59));
        MockHttpServletResponse nearWindowEnd = post(AuthRateLimitFilter.LOGIN_PATH, "192.0.2.40");
        assertThat(nearWindowEnd.getStatus()).isEqualTo(429);
        assertThat(nearWindowEnd.getHeader("Retry-After")).isEqualTo("1");

        clock.advance(Duration.ofMillis(999));
        MockHttpServletResponse lastMillisecond = post(AuthRateLimitFilter.LOGIN_PATH, "192.0.2.40");
        assertThat(lastMillisecond.getStatus()).isEqualTo(429);
        assertThat(lastMillisecond.getHeader("Retry-After")).isEqualTo("1");
    }

    @Test
    void forwardedHeadersDoNotChooseTheBucket() throws Exception {
        for (int i = 0; i < 10; i++) {
            assertThat(post(AuthRateLimitFilter.LOGIN_PATH, "192.0.2.10", "203.0.113." + i).getStatus()).isEqualTo(200);
        }
        MockHttpServletResponse blocked = post(AuthRateLimitFilter.LOGIN_PATH, "192.0.2.10", "198.51.100.20");
        assertTooManyRequests(blocked);
        assertThat(post(AuthRateLimitFilter.LOGIN_PATH, "192.0.2.11", "198.51.100.20").getStatus()).isEqualTo(200);

        String source = Files.readString(Path.of(
                "src/main/java/lk/ijse/drras/security/filter/AuthRateLimitFilter.java"));
        assertThat(source).contains("getRemoteAddr()");
        assertThat(source).doesNotContain("getHeader(");
        assertThat(source).doesNotContain("X-Forwarded-For");
        assertThat(source).doesNotContain("X-Real-IP");
        assertThat(source).doesNotContain("Forwarded");
    }

    @Test
    void authenticatedStaffVictimReportsAreNotLimited() throws Exception {
        authenticate("ROLE_OFFICER");
        for (int i = 0; i < 20; i++) {
            assertThat(post(AuthRateLimitFilter.VICTIM_REQUEST_PATH, "10.1.1.1").getStatus()).isEqualTo(200);
        }
        SecurityContextHolder.clearContext();

        for (int i = 0; i < 10; i++) {
            assertThat(post(AuthRateLimitFilter.VICTIM_REQUEST_PATH, "10.1.1.1").getStatus()).isEqualTo(200);
        }
        assertTooManyRequests(post(AuthRateLimitFilter.VICTIM_REQUEST_PATH, "10.1.1.1"));
        verify(chain, times(30)).doFilter(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void publicRoleAndOtherPathsFollowThePublicRules() throws Exception {
        authenticate("ROLE_ADMIN");
        for (int i = 0; i < 12; i++) {
            assertThat(post(AuthRateLimitFilter.VICTIM_REQUEST_PATH, "10.4.4.4").getStatus()).isEqualTo(200);
        }
        SecurityContextHolder.clearContext();
        authenticate("ROLE_PUBLIC");
        for (int i = 0; i < 10; i++) {
            assertThat(post(AuthRateLimitFilter.VICTIM_REQUEST_PATH, "10.4.4.4").getStatus()).isEqualTo(200);
        }
        assertTooManyRequests(post(AuthRateLimitFilter.VICTIM_REQUEST_PATH, "10.4.4.4"));

        for (int i = 0; i < 6; i++) {
            assertThat(post(AuthRateLimitFilter.WEATHER_CURRENT_PATH, "10.4.4.4").getStatus()).isEqualTo(200);
        }
        assertTooManyRequests(post(AuthRateLimitFilter.WEATHER_CURRENT_PATH, "10.4.4.4"));
        assertThat(post(AuthRateLimitFilter.WEATHER_CURRENT_PATH, "10.9.9.9").getStatus()).isEqualTo(200);

        for (int i = 0; i < 12; i++) {
            assertThat(send("GET", AuthRateLimitFilter.LOGIN_PATH, "10.4.4.4").getStatus()).isEqualTo(200);
            assertThat(post("/api/v1/victim-requests/emergency", "10.4.4.4").getStatus()).isEqualTo(200);
            assertThat(post("/api/v1/inventory/ID001/receipts", "10.4.4.4").getStatus()).isEqualTo(200);
        }
    }

    private MockHttpServletResponse post(String path, String address) throws Exception {
        return post(path, address, null);
    }

    private MockHttpServletResponse post(String path, String address, String forwardedFor) throws Exception {
        return send("POST", path, address, forwardedFor);
    }

    private MockHttpServletResponse send(String method, String path, String address) throws Exception {
        return send(method, path, address, null);
    }

    private MockHttpServletResponse send(String method, String path, String address, String forwardedFor) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        request.setRemoteAddr(address);
        request.setContent("{\"password\":\"submitted-secret\"}".getBytes(StandardCharsets.UTF_8));
        if (forwardedFor != null) {
            request.addHeader("X-Forwarded-For", forwardedFor);
            request.addHeader("X-Real-IP", "203.0.113.8");
            request.addHeader("Forwarded", "for=203.0.113.9");
        }
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, chain);
        assertThat(response.getContentAsString()).doesNotContain("submitted-secret");
        return response;
    }

    private void assertTooManyRequests(MockHttpServletResponse response) throws Exception {
        assertThat(response.getStatus()).isEqualTo(429);
        assertThat(response.getContentType()).startsWith("application/json");
        assertThat(response.getHeader("Cache-Control")).isEqualTo("no-store");
        assertThat(response.getHeader("Retry-After")).isNotBlank();
        JsonNode body = objectMapper.readTree(response.getContentAsString());
        assertThat(body.get("status").asInt()).isEqualTo(429);
        assertThat(body.get("message").asText()).isEqualTo("Too many requests");
        assertThat(body.get("data").isNull()).isTrue();
        assertThat(response.getContentAsString()).doesNotContain("submitted-secret");
    }

    private static void authenticate(String authority) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "caller@drras.example",
                null,
                List.of(new SimpleGrantedAuthority(authority))));
    }

    private static final class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        private void advance(Duration duration) {
            instant = instant.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
