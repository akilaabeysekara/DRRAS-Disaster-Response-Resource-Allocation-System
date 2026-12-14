package lk.ijse.drras.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ResetTokensTest {

    @Test
    void tokensAreUniqueUrlSafeAndOnlyTheHashIsComparable() {
        String first = ResetTokens.newToken();
        String second = ResetTokens.newToken();

        assertThat(first).isNotEqualTo(second);
        assertThat(first).hasSize(43);
        assertThat(second).hasSize(43);
        assertThat(first).matches("^[A-Za-z0-9_-]+$");

        String hash = ResetTokens.sha256(first);
        assertThat(hash).hasSize(64).matches("^[0-9a-f]{64}$");
        assertThat(hash).isNotEqualTo(first);
        assertThat(ResetTokens.sha256(first)).isEqualTo(hash);
        assertThat(ResetTokens.sha256(second)).isNotEqualTo(hash);
    }
}
