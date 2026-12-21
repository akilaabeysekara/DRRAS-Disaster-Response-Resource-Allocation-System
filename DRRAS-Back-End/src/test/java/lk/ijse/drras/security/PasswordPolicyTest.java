package lk.ijse.drras.security;

import lk.ijse.drras.exception.CustomException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PasswordPolicyTest {

    @Test
    void acceptsAMixedPasswordInsideTheLengthBounds() {
        assertThat(PasswordPolicy.accepts("shelter-map-19")).isTrue();
        assertThat(PasswordPolicy.accepts("short1")).isTrue();
    }

    @Test
    void rejectsShortLetterOnlyAndDigitOnlyPasswords() {
        assertThat(PasswordPolicy.accepts("ab12")).isFalse();
        assertThat(PasswordPolicy.accepts("letters-only-here")).isFalse();
        assertThat(PasswordPolicy.accepts("123456789012")).isFalse();
        assertThat(PasswordPolicy.accepts(null)).isFalse();
    }

    @Test
    void requireUsesThePublicMessage() {
        assertThatThrownBy(() -> PasswordPolicy.require("letters-only-here"))
                .isInstanceOf(CustomException.class)
                .hasMessage(PasswordPolicy.MESSAGE);
    }
}
