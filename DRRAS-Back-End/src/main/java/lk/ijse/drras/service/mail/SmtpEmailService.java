package lk.ijse.drras.service.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import org.springframework.core.io.ByteArrayResource;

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
            boolean attachments = !message.attachments().isEmpty();
            MimeMessageHelper helper = helper(mimeMessage, html, attachments);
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
            for (EmailAttachment attachment : message.attachments()) {
                helper.addAttachment(
                        attachment.filename(),
                        namedPdf(attachment),
                        attachment.contentType());
            }
            mimeMessage.saveChanges();
            mailSender.send(mimeMessage);
            log.info("Transactional email accepted");
            return true;
        } catch (MailException | MessagingException | UnsupportedEncodingException exception) {
            log.warn(
                    "Transactional email was not delivered ({} / {})",
                    exception.getClass().getSimpleName(),
                    rootCause(exception).getClass().getSimpleName());
            return false;
        }
    }

    private static Throwable rootCause(Throwable exception) {
        Throwable current = exception;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current;
    }

    private static MimeMessageHelper helper(MimeMessage mimeMessage, boolean html, boolean attachments)
            throws MessagingException {
        if (html || attachments) {
            return new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());
        }
        return new MimeMessageHelper(mimeMessage, false, StandardCharsets.UTF_8.name());
    }

    private static ByteArrayResource namedPdf(EmailAttachment attachment) {
        return new ByteArrayResource(attachment.content()) {
            @Override
            public String getFilename() {
                return attachment.filename();
            }
        };
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
