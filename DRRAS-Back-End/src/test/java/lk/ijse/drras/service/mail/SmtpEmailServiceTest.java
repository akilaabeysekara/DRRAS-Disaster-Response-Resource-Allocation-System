package lk.ijse.drras.service.mail;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import lk.ijse.drras.service.mail.EmailMessage;
import lk.ijse.drras.service.mail.PasswordResetEmailComposer;
import lk.ijse.drras.service.mail.SmtpEmailService;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SmtpEmailServiceTest {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);

    @Test
    void sendsPlainTextWhenMailIsConfigured() throws Exception {
        MimeMessage mime = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mime);
        SmtpEmailService service = new SmtpEmailService(mailSender, "smtp.example.com", "no-reply@drras.dev");

        boolean sent = service.send(EmailMessage.text("ada@drras.dev", "Hello", "Plain body"));

        assertThat(sent).isTrue();
        assertThat(service.isConfigured()).isTrue();
        verify(mailSender).send(mime);
        assertThat(mime.getSubject()).isEqualTo("Hello");
        assertThat(mime.getFrom()[0].toString()).contains("DRRAS").contains("no-reply@drras.dev");
        assertThat(mime.getAllRecipients()[0].toString()).isEqualTo("ada@drras.dev");
    }

    @Test
    void sendsHtmlAndUsesAConfiguredSenderName() throws Exception {
        MimeMessage mime = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mime);
        SmtpEmailService service = new SmtpEmailService(
                mailSender, "smtp-relay.brevo.com", "noreply@mail.drras.akilaabeysekara.com", "DRRAS Alerts");

        boolean sent = service.send(PasswordResetEmailComposer.compose(
                "ada@drras.dev",
                "https://drras.example/reset-password?token=secret-token",
                "20 minutes"));

        assertThat(sent).isTrue();
        assertThat(mime.getFrom()[0].toString()).contains("DRRAS Alerts");
        mime.saveChanges();
        assertThat(mime.getContentType()).contains("multipart");
        verify(mailSender).send(mime);
    }

    @Test
    void doesNotSendWhenTheHostOrSenderIsMissing() {
        SmtpEmailService service = new SmtpEmailService(mailSender, " ", "");

        assertThat(service.isConfigured()).isFalse();
        assertThat(service.send(EmailMessage.text("ada@drras.dev", "Hello", "Plain body"))).isFalse();
        verify(mailSender, never()).createMimeMessage();
        verify(mailSender, never()).send(any(MimeMessage.class));
    }

    @Test
    void reportsFailureWhenTheTransportRejectsTheMessage() throws Exception {
        MimeMessage mime = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mime);
        doThrow(new MailSendException("535 authentication failed")).when(mailSender).send(any(MimeMessage.class));
        SmtpEmailService service = new SmtpEmailService(mailSender, "smtp.example.com", "no-reply@drras.dev");

        assertThat(service.send(PasswordResetEmailComposer.compose(
                "ada@drras.dev",
                "https://drras.example/reset-password?token=secret-token",
                "20 minutes"))).isFalse();
    }

    @Test
    void deliveryLogsDoNotIncludeTheMessageBody() throws Exception {
        String source = Files.readString(Path.of("src/main/java/lk/ijse/drras/service/mail/SmtpEmailService.java"));
        for (String line : source.split("\n")) {
            if (line.contains("log.")) {
                assertThat(line).doesNotContain("getMessage()").doesNotContain("text()").doesNotContain("html()");
            }
        }
    }
}
