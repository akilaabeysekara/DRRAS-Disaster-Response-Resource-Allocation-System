package lk.ijse.drras.config;

import lk.ijse.drras.service.mail.MailTransport;
import lk.ijse.drras.service.mail.MailTransportSettings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.mail.MailProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

/**
 * Builds the SMTP transport. Brevo credentials are {@code BREVO_SMTP_USERNAME} and
 * {@code BREVO_SMTP_KEY}. {@code MAIL_USERNAME} and {@code MAIL_PASSWORD} stay as the fallback.
 * When those Brevo values are set and no host is configured, the relay is smtp-relay.brevo.com.
 */
@Configuration
@EnableConfigurationProperties(MailProperties.class)
public class SmtpMailConfiguration {

    @Bean
    MailTransportSettings mailTransportSettings(
            @Value("${MAIL_HOST:}") String mailHost,
            @Value("${spring.mail.host:}") String springMailHost,
            @Value("${BREVO_SMTP_USERNAME:}") String brevoUsername,
            @Value("${BREVO_SMTP_KEY:}") String brevoKey,
            @Value("${drras.mail.from:}") String from,
            @Value("${drras.mail.from-name:DRRAS}") String fromName) {
        return new MailTransportSettings(
                MailTransport.resolveHost(mailHost, springMailHost, brevoUsername, brevoKey),
                from,
                fromName);
    }

    @Bean
    JavaMailSender javaMailSender(MailProperties mailProperties, MailTransportSettings settings) {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        if (!settings.host().isEmpty()) {
            sender.setHost(settings.host());
        }
        if (mailProperties.getPort() != null && mailProperties.getPort() > 0) {
            sender.setPort(mailProperties.getPort());
        }
        sender.setUsername(mailProperties.getUsername());
        sender.setPassword(mailProperties.getPassword());
        sender.setProtocol(mailProperties.getProtocol());
        if (mailProperties.getDefaultEncoding() != null) {
            sender.setDefaultEncoding(mailProperties.getDefaultEncoding().name());
        }
        Properties javaMail = new Properties();
        javaMail.putAll(mailProperties.getProperties());
        sender.setJavaMailProperties(javaMail);
        return sender;
    }
}
