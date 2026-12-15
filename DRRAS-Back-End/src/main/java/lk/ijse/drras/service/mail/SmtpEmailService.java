package lk.ijse.drras.service.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@Slf4j
public class SmtpEmailService implements EmailService {

    private final JavaMailSender mailSender;
    private final String host;
    private final String from;

    public SmtpEmailService(
            JavaMailSender mailSender,
            @Value("${spring.mail.host:}") String host,
            @Value("${drras.mail.from:}") String from) {
        this.mailSender = mailSender;
        this.host = host;
        this.from = from;
    }

    @Override
    public boolean isConfigured() {
        return !blank(host) && !blank(from);
    }

    @Override
    public boolean send(EmailMessage message) {
        if (!isConfigured()) {
            log.info("Transactional email was not sent because mail is not configured");
            return false;
        }
        if (message == null || blank(message.to()) || blank(message.subject()) || message.text() == null) {
            log.info("Transactional email was not sent because the message is incomplete");
            return false;
        }
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            boolean html = !blank(message.html());
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, html, StandardCharsets.UTF_8.name());
            helper.setFrom(from.trim());
            helper.setTo(message.to().trim());
            helper.setSubject(message.subject().trim());
            if (html) {
                helper.setText(message.text(), message.html());
            } else {
                helper.setText(message.text(), false);
            }
            mailSender.send(mimeMessage);
            return true;
        } catch (MailException | MessagingException exception) {
            log.warn("Transactional email was not delivered ({})", exception.getClass().getSimpleName());
            return false;
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
