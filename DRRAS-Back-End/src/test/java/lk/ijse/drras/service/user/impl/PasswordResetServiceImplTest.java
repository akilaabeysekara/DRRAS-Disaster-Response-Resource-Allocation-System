package lk.ijse.drras.service.user.impl;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import lk.ijse.drras.dto.user.ResetPasswordRequest;
import lk.ijse.drras.entity.user.PasswordResetToken;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.service.mail.EmailMessage;
import lk.ijse.drras.service.mail.EmailService;
import lk.ijse.drras.repository.user.PasswordResetTokenRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.security.PasswordPolicy;
import lk.ijse.drras.security.ResetTokens;
import lk.ijse.drras.service.user.PasswordResetMessages;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceImplTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-14T04:30:00Z"), ZoneOffset.UTC);
    private static final Duration TTL = Duration.ofMinutes(20);
    private static final String BASE_URL = "https://drras.example";

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordResetTokenRepository tokenRepository;
    @Mock
    private EmailService emailService;

    private PasswordEncoder passwordEncoder;
    private PasswordResetServiceImpl service;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(4);
        service = serviceWith(passwordEncoder);
    }

    @Test
    void onlyRegisteredAddressesReceiveTheAcceptanceAndResetEmail() {
        when(emailService.isConfigured()).thenReturn(true);
        when(userRepository.findByEmail("ada@drras.dev")).thenReturn(Optional.of(user()));
        when(userRepository.findByEmail("missing@drras.dev")).thenReturn(Optional.empty());
        when(emailService.send(any(EmailMessage.class))).thenReturn(true);
        when(tokenRepository.saveAndFlush(any(PasswordResetToken.class))).thenAnswer(invocation -> {
            PasswordResetToken token = invocation.getArgument(0);
            token.setId(UUID.randomUUID());
            return token;
        });

        String registered = service.requestReset("ada@drras.dev");

        assertThat(registered).isEqualTo(PasswordResetMessages.REQUEST_ACCEPTED);
        assertThatThrownBy(() -> service.requestReset(" missing@drras.dev "))
                .isInstanceOf(CustomException.class)
                .hasMessage(PasswordResetMessages.EMAIL_NOT_REGISTERED);
        verify(emailService, org.mockito.Mockito.times(1)).send(any(EmailMessage.class));
        verify(tokenRepository, org.mockito.Mockito.times(1)).saveAndFlush(any(PasswordResetToken.class));
    }

    @Test
    void storesOnlyTheHashAndEmailsTheRawTokenOnce() {
        when(emailService.isConfigured()).thenReturn(true);
        when(userRepository.findByEmail("ada@drras.dev")).thenReturn(Optional.of(user()));
        when(emailService.send(any(EmailMessage.class))).thenReturn(true);
        when(tokenRepository.saveAndFlush(any(PasswordResetToken.class))).thenAnswer(invocation -> {
            PasswordResetToken token = invocation.getArgument(0);
            token.setId(UUID.randomUUID());
            return token;
        });

        service.requestReset(" ada@drras.dev ");
        service.requestReset("ada@drras.dev");

        ArgumentCaptor<PasswordResetToken> saved = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(tokenRepository, org.mockito.Mockito.times(2)).saveAndFlush(saved.capture());
        ArgumentCaptor<EmailMessage> mailed = ArgumentCaptor.forClass(EmailMessage.class);
        verify(emailService, org.mockito.Mockito.times(2)).send(mailed.capture());

        String firstToken = tokenFrom(mailed.getAllValues().get(0));
        String secondToken = tokenFrom(mailed.getAllValues().get(1));
        assertThat(firstToken).isNotEqualTo(secondToken);
        assertThat(saved.getAllValues().get(0).getTokenHash()).isEqualTo(ResetTokens.sha256(firstToken));
        assertThat(saved.getAllValues().get(0).getTokenHash()).isNotEqualTo(firstToken);
        assertThat(saved.getAllValues().get(0).getExpiresAt())
                .isEqualTo(LocalDateTime.now(CLOCK).plus(TTL));
        assertThat(mailed.getAllValues().get(0).text()).doesNotContain(saved.getAllValues().get(0).getTokenHash());
        verify(tokenRepository, org.mockito.Mockito.atLeastOnce()).consumeOtherUnused(any(), any(), any());
    }

    @Test
    void unknownAddressesAreRejectedBeforeCheckingMailConfiguration() {
        when(emailService.isConfigured()).thenReturn(false);
        when(userRepository.findByEmail("ada@drras.dev")).thenReturn(Optional.of(user()));
        when(userRepository.findByEmail("missing@drras.dev")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.requestReset("ada@drras.dev"))
                .isInstanceOf(CustomException.class)
                .hasMessage(PasswordResetMessages.MAIL_UNAVAILABLE);
        assertThatThrownBy(() -> service.requestReset("missing@drras.dev"))
                .isInstanceOf(CustomException.class)
                .hasMessage(PasswordResetMessages.EMAIL_NOT_REGISTERED);

        verify(userRepository).findByEmail("ada@drras.dev");
        verify(userRepository).findByEmail("missing@drras.dev");
        verify(tokenRepository, never()).saveAndFlush(any());
        verify(emailService, never()).send(any());
    }

    @Test
    void mailDeliveryFailureKeepsTheAcceptanceAndUnknownAddressesDoNotCreateTokens() {
        when(emailService.isConfigured()).thenReturn(true);
        when(userRepository.findByEmail("ada@drras.dev")).thenReturn(Optional.of(user()));
        when(userRepository.findByEmail("missing@drras.dev")).thenReturn(Optional.empty());
        when(emailService.send(any(EmailMessage.class))).thenReturn(false);
        when(tokenRepository.saveAndFlush(any(PasswordResetToken.class))).thenAnswer(invocation -> {
            PasswordResetToken token = invocation.getArgument(0);
            token.setId(UUID.randomUUID());
            return token;
        });

        String failed = service.requestReset("ada@drras.dev");

        assertThat(failed).isEqualTo(PasswordResetMessages.REQUEST_ACCEPTED);
        assertThat(failed).doesNotContain("smtp").doesNotContain("535");
        assertThatThrownBy(() -> service.requestReset("missing@drras.dev"))
                .isInstanceOf(CustomException.class)
                .hasMessage(PasswordResetMessages.EMAIL_NOT_REGISTERED);
        verify(tokenRepository, org.mockito.Mockito.times(1)).saveAndFlush(any(PasswordResetToken.class));
        verify(tokenRepository).delete(any(PasswordResetToken.class));
        verify(emailService, org.mockito.Mockito.times(1)).send(any(EmailMessage.class));
        verify(tokenRepository, never()).consumeOtherUnused(any(), any(), any());
    }

    @Test
    void resetRejectsAnUnknownExpiredOrUsedToken() {
        ResetPasswordRequest request = resetRequest("missing-token", "shelter-map-19", "shelter-map-19");
        when(tokenRepository.findByTokenHash(ResetTokens.sha256("missing-token"))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.resetPassword(request))
                .isInstanceOf(CustomException.class)
                .hasMessage(PasswordResetMessages.INVALID_TOKEN);

        PasswordResetToken expired = tokenFor(user());
        expired.setExpiresAt(LocalDateTime.now(CLOCK).minusMinutes(1));
        when(tokenRepository.findByTokenHash(ResetTokens.sha256("expired-token")))
                .thenReturn(Optional.of(expired));
        assertThatThrownBy(() -> service.resetPassword(resetRequest("expired-token", "shelter-map-19", "shelter-map-19")))
                .isInstanceOf(CustomException.class)
                .hasMessage(PasswordResetMessages.EXPIRED_TOKEN);

        PasswordResetToken used = tokenFor(user());
        used.setUsedAt(LocalDateTime.now(CLOCK).minusMinutes(5));
        when(tokenRepository.findByTokenHash(ResetTokens.sha256("used-token"))).thenReturn(Optional.of(used));
        assertThatThrownBy(() -> service.resetPassword(resetRequest("used-token", "shelter-map-19", "shelter-map-19")))
                .isInstanceOf(CustomException.class)
                .hasMessage(PasswordResetMessages.USED_TOKEN);

        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void resetStoresABcryptHashIncrementsTheTokenVersionAndConsumesTheLink() {
        User account = user();
        account.setTokenVersion(3);
        account.setPassword(passwordEncoder.encode("old-password-19"));
        PasswordResetToken token = tokenFor(account);
        when(tokenRepository.findByTokenHash(ResetTokens.sha256("valid-token"))).thenReturn(Optional.of(token));
        when(userRepository.saveAndFlush(account)).thenReturn(account);

        String message = service.resetPassword(resetRequest("valid-token", "shelter-map-19", "shelter-map-19"));

        assertThat(message).isEqualTo(PasswordResetMessages.RESET_COMPLETE);
        assertThat(account.getPassword()).doesNotContain("shelter-map-19");
        assertThat(passwordEncoder.matches("shelter-map-19", account.getPassword())).isTrue();
        assertThat(passwordEncoder.matches("old-password-19", account.getPassword())).isFalse();
        assertThat(account.getTokenVersion()).isEqualTo(4);
        verify(tokenRepository).consumeUnused(account.getId(), LocalDateTime.now(CLOCK));
    }

    @Test
    void resetRejectsAMismatchAndAWeakPassword() {
        assertThatThrownBy(() -> service.resetPassword(resetRequest("valid-token", "shelter-map-19", "shelter-map-20")))
                .isInstanceOf(CustomException.class)
                .hasMessage("Passwords do not match");
        assertThatThrownBy(() -> service.resetPassword(resetRequest("valid-token", "letters-only-here", "letters-only-here")))
                .isInstanceOf(CustomException.class)
                .hasMessage(PasswordPolicy.MESSAGE);
        verify(tokenRepository, never()).findByTokenHash(any());
    }

    @Test
    void beanValidationMatchesThePasswordPolicyAndConfirmation() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        ResetPasswordRequest mismatch = resetRequest("token", "shelter-map-19", "shelter-map-20");
        ResetPasswordRequest weak = resetRequest("token", "short", "short");
        ResetPasswordRequest accepted = resetRequest("token", "shelter-map-19", "shelter-map-19");

        assertThat(validator.validate(mismatch)).anyMatch(violation -> violation.getMessage().equals("Passwords do not match"));
        assertThat(validator.validate(weak)).isNotEmpty();
        assertThat(validator.validate(accepted)).isEmpty();
    }

    @Test
    void localResetEmailUsesTheDevelopmentFrontendAndKeepsTheToken() {
        assertResetEmailUsesFrontend("http://localhost:5173");
    }

    @Test
    void productionResetEmailUsesTheConfiguredFrontendAndKeepsTheToken() {
        assertResetEmailUsesFrontend("https://drras.akilaabeysekara.com/");
    }

    @Test
    void javaSourceDoesNotHardcodeAProductionFrontendUrl() throws Exception {
        String source = Files.readString(Path.of("src/main/java/lk/ijse/drras/service/user/impl/PasswordResetServiceImpl.java"));
        String composer = Files.readString(Path.of("src/main/java/lk/ijse/drras/service/mail/PasswordResetEmailComposer.java"));

        assertThat(source).contains("${app.frontend.url:http://localhost:5173}");
        assertThat(source).doesNotContain("https://akilaabeysekara.com");
        assertThat(source).doesNotContain("https://drras.akilaabeysekara.com");
        assertThat(source).doesNotContain("drras.frontend.base-url");
        assertThat(composer).doesNotContain("https://akilaabeysekara.com");
        assertThat(composer).doesNotContain("https://drras.akilaabeysekara.com");
        assertThat(composer).doesNotContain("http://localhost:5173");
    }

    @Test
    void logsDoNotIncludePasswordsOrResetTokens() throws Exception {
        String source = Files.readString(Path.of("src/main/java/lk/ijse/drras/service/user/impl/PasswordResetServiceImpl.java"));
        for (String line : source.split("\n")) {
            if (line.contains("log.")) {
                assertThat(line)
                        .doesNotContain("rawToken")
                        .doesNotContain("getNewPassword()")
                        .doesNotContain("tokenHash")
                        .doesNotContain("resetUrl");
            }
        }
    }

    private PasswordResetServiceImpl serviceWith(PasswordEncoder encoder) {
        return serviceWith(encoder, BASE_URL);
    }

    private PasswordResetServiceImpl serviceWith(PasswordEncoder encoder, String frontendBaseUrl) {
        return new PasswordResetServiceImpl(
                userRepository,
                tokenRepository,
                encoder,
                emailService,
                TTL,
                frontendBaseUrl,
                CLOCK);
    }

    private void assertResetEmailUsesFrontend(String frontendBaseUrl) {
        when(emailService.isConfigured()).thenReturn(true);
        when(userRepository.findByEmail("ada@drras.dev")).thenReturn(Optional.of(user()));
        when(emailService.send(any(EmailMessage.class))).thenReturn(true);
        when(tokenRepository.saveAndFlush(any(PasswordResetToken.class))).thenAnswer(invocation -> {
            PasswordResetToken token = invocation.getArgument(0);
            token.setId(UUID.randomUUID());
            return token;
        });

        PasswordResetServiceImpl resetService = serviceWith(passwordEncoder, frontendBaseUrl);
        resetService.requestReset("ada@drras.dev");

        ArgumentCaptor<EmailMessage> mailed = ArgumentCaptor.forClass(EmailMessage.class);
        verify(emailService).send(mailed.capture());
        EmailMessage message = mailed.getValue();
        String token = tokenFrom(message);
        String expectedBase = frontendBaseUrl.endsWith("/")
                ? frontendBaseUrl.substring(0, frontendBaseUrl.length() - 1)
                : frontendBaseUrl;
        String expectedUrl = expectedBase + "/reset-password?token=" + token;

        assertThat(token).isNotBlank();
        assertThat(message.text()).contains(expectedUrl);
        assertThat(message.html()).contains("href=\"" + expectedUrl + "\"");
        assertThat(message.html().split(java.util.regex.Pattern.quote(expectedUrl), -1)).hasSize(4);
        assertThat(message.text()).contains("20 minutes");
        assertThat(message.html()).doesNotContain("https://akilaabeysekara.com/reset-password");
    }

    private static User user() {
        User user = new User();
        user.setId(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1"));
        user.setEmail("ada@drras.dev");
        user.setUsername("ada");
        user.setActive(true);
        user.setPassword("stored-hash");
        user.setTokenVersion(0);
        return user;
    }

    private static PasswordResetToken tokenFor(User user) {
        PasswordResetToken token = new PasswordResetToken();
        token.setId(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1"));
        token.setUser(user);
        token.setTokenHash(ResetTokens.sha256("placeholder"));
        token.setExpiresAt(LocalDateTime.now(CLOCK).plusMinutes(10));
        return token;
    }

    private static ResetPasswordRequest resetRequest(String token, String password, String confirm) {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken(token);
        request.setNewPassword(password);
        request.setConfirmPassword(confirm);
        return request;
    }

    private static String tokenFrom(EmailMessage message) {
        String marker = "token=";
        int start = message.text().indexOf(marker);
        assertThat(start).isGreaterThanOrEqualTo(0);
        String rest = message.text().substring(start + marker.length());
        int end = rest.indexOf('\n');
        return (end < 0 ? rest : rest.substring(0, end)).trim();
    }
}
