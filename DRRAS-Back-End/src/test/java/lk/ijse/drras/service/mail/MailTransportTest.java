package lk.ijse.drras.service.mail;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MailTransportTest {

    @Test
    void explicitHostWinsOverTheBrevoRelay() {
        assertThat(MailTransport.resolveHost(
                "smtp.example.com",
                "",
                "brevo-login",
                "brevo-key")).isEqualTo("smtp.example.com");
    }

    @Test
    void brevoCredentialsSelectTheBrevoRelayWhenNoHostIsSet() {
        assertThat(MailTransport.resolveHost("", " ", "  brevo-login  ", "brevo-key"))
                .isEqualTo(MailTransport.BREVO_SMTP_HOST);
    }

    @Test
    void missingHostAndMissingBrevoCredentialsStayUnconfigured() {
        assertThat(MailTransport.resolveHost(null, "", "", "brevo-key")).isEmpty();
        assertThat(MailTransport.resolveHost("", "", "brevo-login", " ")).isEmpty();
        assertThat(new MailTransportSettings("", "noreply@mail.drras.akilaabeysekara.com", "DRRAS").configured())
                .isFalse();
        assertThat(new MailTransportSettings(MailTransport.BREVO_SMTP_HOST, " ", "DRRAS").configured()).isFalse();
        assertThat(new MailTransportSettings(
                MailTransport.BREVO_SMTP_HOST,
                "noreply@mail.drras.akilaabeysekara.com",
                "DRRAS").configured()).isTrue();
    }
}
