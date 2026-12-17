package lk.ijse.drras.config;

import lk.ijse.drras.service.mail.MailTransport;
import lk.ijse.drras.service.mail.MailTransportSettings;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.mail.MailProperties;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class SmtpMailConfigurationTest {

    @Test
    void propertiesPreferBrevoCredentialsAndKeepTheGenericFallback() throws Exception {
        String properties = Files.readString(Path.of("src/main/resources/application.properties"));

        assertThat(properties).contains("spring.mail.host=${MAIL_HOST:}");
        assertThat(properties).contains("spring.mail.port=${MAIL_PORT:587}");
        assertThat(properties).contains("spring.mail.username=${BREVO_SMTP_USERNAME:${MAIL_USERNAME:}}");
        assertThat(properties).contains("spring.mail.password=${BREVO_SMTP_KEY:${MAIL_PASSWORD:}}");
        assertThat(properties).contains("spring.mail.properties.mail.smtp.auth=${MAIL_SMTP_AUTH:true}");
        assertThat(properties).contains("spring.mail.properties.mail.smtp.starttls.enable=${MAIL_SMTP_STARTTLS:true}");
        assertThat(properties).contains("spring.mail.properties.mail.smtp.starttls.required=${MAIL_SMTP_STARTTLS:true}");
        assertThat(properties).contains("drras.mail.from=${MAIL_FROM:${MAIL_USERNAME:}}");
        assertThat(properties).contains("drras.mail.from-name=${MAIL_FROM_NAME:DRRAS}");
        assertThat(properties).doesNotContain("xsmtpsib-");
    }

    @Test
    void senderUsesTheResolvedHostAndDoesNotRequireALiveConnection() {
        MailProperties properties = new MailProperties();
        properties.setPort(587);
        properties.setUsername("brevo-login");
        properties.setPassword("not-a-real-smtp-key");
        properties.getProperties().put("mail.smtp.auth", "true");
        properties.getProperties().put("mail.smtp.starttls.enable", "true");
        properties.getProperties().put("mail.smtp.starttls.required", "true");
        MailTransportSettings settings = new MailTransportSettings(
                MailTransport.BREVO_SMTP_HOST,
                "noreply@mail.drras.akilaabeysekara.com",
                "DRRAS");

        JavaMailSenderImpl sender = (JavaMailSenderImpl) new SmtpMailConfiguration().javaMailSender(properties, settings);

        assertThat(sender.getHost()).isEqualTo(MailTransport.BREVO_SMTP_HOST);
        assertThat(sender.getPort()).isEqualTo(587);
        assertThat(sender.getUsername()).isEqualTo("brevo-login");
        assertThat(sender.getPassword()).isEqualTo("not-a-real-smtp-key");
        assertThat(sender.getJavaMailProperties().getProperty("mail.smtp.starttls.enable")).isEqualTo("true");
        assertThat(sender.getJavaMailProperties().getProperty("mail.smtp.starttls.required")).isEqualTo("true");
        assertThat(sender.getDefaultEncoding()).isEqualTo(StandardCharsets.UTF_8.name());
    }
}
