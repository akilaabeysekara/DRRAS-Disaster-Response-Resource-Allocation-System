package lk.ijse.drras.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private static final String TEST_SECRET = "test-only-jwt-secret-for-drras-unit-tests-0123456789";

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = newJwtUtil(TEST_SECRET, 3_600_000);
    }

    @Test
    void generatedTokenIsValidAndCarriesSubjectAndRole() {
        String token = jwtUtil.generateToken("officer@drras.lk", "OFFICER");

        Optional<Claims> claims = jwtUtil.parseValidClaims(token);

        assertThat(claims).isPresent();
        assertThat(claims.get().getSubject()).isEqualTo("officer@drras.lk");
        assertThat(claims.get().get("role", String.class)).isEqualTo("OFFICER");
        assertThat(claims.get().get("tv")).isNull();
        assertThat(jwtUtil.validateToken(token)).isTrue();
    }

    @Test
    void versionedTokenCarriesTheTokenVersion() {
        String token = jwtUtil.generateToken("officer@drras.lk", "OFFICER", 4);

        Optional<Claims> claims = jwtUtil.parseValidClaims(token);

        assertThat(claims).isPresent();
        assertThat(claims.get().get("tv", Integer.class)).isEqualTo(4);
    }

    @Test
    void expiredTokenIsInvalid() {
        JwtUtil alreadyExpired = newJwtUtil(TEST_SECRET, -120_000);

        String token = alreadyExpired.generateToken("officer@drras.lk", "OFFICER");

        assertThat(jwtUtil.parseValidClaims(token)).isEmpty();
    }

    @Test
    void tokenInsideClockSkewIsStillValid() {
        JwtUtil slightlyExpired = newJwtUtil(TEST_SECRET, -10_000);

        String token = slightlyExpired.generateToken("officer@drras.lk", "OFFICER");

        assertThat(jwtUtil.parseValidClaims(token)).isPresent();
    }

    @Test
    void clockSkewBoundaryIsThirtySeconds() {
        String inside = newJwtUtil(TEST_SECRET, -28_000).generateToken("officer@drras.lk", "OFFICER");
        String outside = newJwtUtil(TEST_SECRET, -31_000).generateToken("officer@drras.lk", "OFFICER");

        assertThat(jwtUtil.parseValidClaims(inside)).isPresent();
        assertThat(jwtUtil.parseValidClaims(outside)).isEmpty();
    }

    @Test
    void tokenSignedWithDifferentSecretIsInvalid() {
        String token = Jwts.builder()
                .setSubject("admin@drras.lk")
                .setExpiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor("another-secret-that-is-long-enough-0123456789".getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                .compact();

        assertThat(jwtUtil.parseValidClaims(token)).isEmpty();
    }

    @Test
    void tamperedTokenIsInvalid() {
        String token = jwtUtil.generateToken("public@drras.lk", "PUBLIC");
        String[] parts = token.split("\\.");
        String tamperedPayload = parts[1].substring(0, parts[1].length() - 2) + (parts[1].endsWith("A") ? "BB" : "AA");

        assertThat(jwtUtil.parseValidClaims(parts[0] + "." + tamperedPayload + "." + parts[2])).isEmpty();
    }

    @Test
    void garbageAndEmptyTokensAreInvalid() {
        assertThat(jwtUtil.parseValidClaims("not.a.jwt")).isEmpty();
        assertThat(jwtUtil.parseValidClaims("")).isEmpty();
    }

    @Test
    void secretShorterThan32BytesFailsAtStartup() {
        assertThatThrownBy(() -> newJwtUtil("too-short", 3_600_000))
                .isInstanceOf(WeakKeyException.class);
    }

    private JwtUtil newJwtUtil(String secret, long expiration) {
        JwtUtil util = new JwtUtil();
        ReflectionTestUtils.setField(util, "secret", secret);
        ReflectionTestUtils.setField(util, "expiration", expiration);
        util.init();
        return util;
    }
}
