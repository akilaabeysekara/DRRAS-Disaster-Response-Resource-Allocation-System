package lk.ijse.drras.service.mail;

import lk.ijse.drras.service.mail.EmailMessage;
import lk.ijse.drras.service.mail.PasswordResetEmailComposer;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordResetEmailComposerTest {

    @Test
    void includesBrandingInstructionsExpiryAndAWarning() {
        String url = "https://drras.example/reset-password?token=abc_def-123";
        EmailMessage message = PasswordResetEmailComposer.compose("ada@drras.dev", url, "20 minutes");

        assertThat(message.to()).isEqualTo("ada@drras.dev");
        assertThat(message.subject()).isEqualTo("Reset your DRRAS password");
        assertThat(message.text())
                .contains("DRRAS")
                .contains(url)
                .contains("20 minutes")
                .contains("only once")
                .contains("If you did not request a password reset");
        assertThat(message.html())
                .contains("DRRAS")
                .contains("https://drras.example/reset-password?token=abc_def-123")
                .contains("20 minutes")
                .contains("If you did not request a password reset");
        assertThat(message.text()).doesNotContain("new-password");
        assertThat(message.html()).doesNotContain("new-password");
    }
}
