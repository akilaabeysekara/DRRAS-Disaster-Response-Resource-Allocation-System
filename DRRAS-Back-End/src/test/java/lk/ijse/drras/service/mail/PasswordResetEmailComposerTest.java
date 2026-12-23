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
        assertThat(message.html()).contains("width=device-width");
        assertThat(message.html()).contains("cid:drras-logo");
        assertThat(message.html()).contains("align=\"right\"");
        assertThat(message.html()).contains("Disaster Response &amp; Resource Allocation System");
        assertThat(message.html()).doesNotContain("https://drras.akilaabeysekara.com/images/drras-logo.png");
        assertThat(message.html().split("<img", -1)).hasSize(2);
        assertThat(message.html()).contains("href=\"" + url + "\"");
        assertThat(message.html().split(java.util.regex.Pattern.quote(url), -1)).hasSize(4);
        assertThat(message.text()).contains(url);
        assertThat(message.text()).doesNotContain("new-password");
        assertThat(message.html()).doesNotContain("new-password");
    }

    @Test
    void escapesTheResetLinkInHtmlAndLeavesThePlainTextLinkIntact() {
        EmailMessage message = PasswordResetEmailComposer.compose(
                "ada@drras.dev",
                "https://drras.example/reset-password?token=a&b<c>",
                "20 minutes");

        assertThat(message.html()).contains("token=a&amp;b&lt;c&gt;");
        assertThat(message.html()).doesNotContain("token=a&b<c>");
        assertThat(message.text()).contains("token=a&b<c>");
    }
}
