package lk.ijse.drras.service.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

@Service
@Slf4j
public class SmtpEmailService implements EmailService {

    private final JavaMailSender mailSender;
    private final String host;
    private final String from;
    private final String fromName;

    @Autowired
    public SmtpEmailService(JavaMailSender mailSender, MailTransportSettings settings) {
        this(mailSender, settings.host(), settings.from(), settings.fromName());
    }

    public SmtpEmailService(JavaMailSender mailSender, String host, String from) {
        this(mailSender, host, from, "DRRAS");
    }

    public SmtpEmailService(JavaMailSender mailSender, String host, String from, String fromName) {
        this.mailSender = mailSender;
        this.host = host;
        this.from = from;
        this.fromName = fromName;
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
            if (blank(fromName)) {
                helper.setFrom(from.trim());
            } else {
                helper.setFrom(from.trim(), fromName.trim());
            }
            helper.setTo(message.to().trim());
            helper.setSubject(message.subject().trim());
            if (html) {
                helper.setText(message.text(), message.html());
            } else {
                helper.setText(message.text(), false);
            }
            mailSender.send(mimeMessage);
            log.info("Transactional email accepted");
            return true;
        } catch (MailException | MessagingException | UnsupportedEncodingException exception) {
            log.warn("Transactional email was not delivered ({})", exception.getClass().getSimpleName());
            return false;
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
