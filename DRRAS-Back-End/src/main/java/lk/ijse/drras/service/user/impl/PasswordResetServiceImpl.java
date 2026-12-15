package lk.ijse.drras.service.user.impl;

import lk.ijse.drras.dto.user.ResetPasswordRequest;
import lk.ijse.drras.entity.user.PasswordResetToken;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.service.mail.EmailService;
import lk.ijse.drras.service.mail.PasswordResetEmailComposer;
import lk.ijse.drras.repository.user.PasswordResetTokenRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.security.PasswordPolicy;
import lk.ijse.drras.security.ResetTokens;
import lk.ijse.drras.service.user.PasswordResetMessages;
import lk.ijse.drras.service.user.PasswordResetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final Duration ttl;
    private final String frontendBaseUrl;
    private final Clock clock;

    @Autowired
    public PasswordResetServiceImpl(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            @Value("${drras.password-reset.ttl:20m}") Duration ttl,
            @Value("${drras.frontend.base-url:http://localhost:5173}") String frontendBaseUrl) {
        this(userRepository, tokenRepository, passwordEncoder, emailService, ttl, frontendBaseUrl, Clock.systemDefaultZone());
    }

    PasswordResetServiceImpl(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            Duration ttl,
            String frontendBaseUrl,
            Clock clock) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.ttl = ttl;
        this.frontendBaseUrl = frontendBaseUrl;
        this.clock = clock;
    }

    @Override
    @Transactional
    public String requestReset(String email) {
        if (!emailService.isConfigured() || !frontendBaseUrlAcceptable()) {
            log.warn("Password reset email was not sent because mail or the frontend address is not configured");
            throw new CustomException(PasswordResetMessages.MAIL_UNAVAILABLE);
        }

        String normalized = email == null ? "" : email.trim();
        if (normalized.isEmpty() || containsLineBreak(normalized)) {
            return PasswordResetMessages.REQUEST_ACCEPTED;
        }

        // The same token work runs when the address is unknown, so the public response stays uniform.
        String rawToken = ResetTokens.newToken();
        String tokenHash = ResetTokens.sha256(rawToken);
        User user = userRepository.findByEmail(normalized).orElse(null);
        if (user == null) {
            log.info("Password reset request accepted for {}", account(normalized));
            return PasswordResetMessages.REQUEST_ACCEPTED;
        }

        PasswordResetToken token = new PasswordResetToken();
        token.setUser(user);
        token.setTokenHash(tokenHash);
        token.setExpiresAt(LocalDateTime.now(clock).plus(ttl));
        PasswordResetToken saved = tokenRepository.saveAndFlush(token);

        boolean sent = emailService.send(PasswordResetEmailComposer.compose(
                user.getEmail(),
                resetUrl(rawToken),
                lifetime(ttl)));
        if (!sent) {
            tokenRepository.delete(saved);
            log.warn("Password reset email was not delivered for {}", account(user.getEmail()));
            return PasswordResetMessages.REQUEST_ACCEPTED;
        }

        tokenRepository.consumeOtherUnused(user.getId(), saved.getId(), LocalDateTime.now(clock));
        log.info("Password reset request accepted for {}", account(user.getEmail()));
        return PasswordResetMessages.REQUEST_ACCEPTED;
    }

    @Override
    @Transactional
    public String resetPassword(ResetPasswordRequest request) {
        if (request.getNewPassword() == null || !request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new CustomException("Passwords do not match");
        }
        PasswordPolicy.require(request.getNewPassword());

        String presented = request.getToken() == null ? "" : request.getToken().trim();
        if (presented.isEmpty() || containsLineBreak(presented)) {
            throw new CustomException(PasswordResetMessages.INVALID_TOKEN);
        }

        PasswordResetToken token = tokenRepository.findByTokenHash(ResetTokens.sha256(presented))
                .orElseThrow(() -> new CustomException(PasswordResetMessages.INVALID_TOKEN));
        if (token.getUsedAt() != null) {
            throw new CustomException(PasswordResetMessages.USED_TOKEN);
        }
        if (!token.getExpiresAt().isAfter(LocalDateTime.now(clock))) {
            throw new CustomException(PasswordResetMessages.EXPIRED_TOKEN);
        }

        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.saveAndFlush(user);
        tokenRepository.consumeUnused(user.getId(), LocalDateTime.now(clock));
        log.info("Password reset completed for {}", account(user.getEmail()));
        return PasswordResetMessages.RESET_COMPLETE;
    }

    private String resetUrl(String rawToken) {
        return normalizedBase() + "/reset-password?token=" + rawToken;
    }

    private boolean frontendBaseUrlAcceptable() {
        String base = normalizedBase();
        if (base.chars().anyMatch(Character::isWhitespace)) {
            return false;
        }
        boolean https = base.startsWith("https://") && base.length() > "https://".length();
        boolean http = base.startsWith("http://") && base.length() > "http://".length();
        return https || http;
    }

    private String normalizedBase() {
        String base = frontendBaseUrl == null ? "" : frontendBaseUrl.trim();
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base;
    }

    private static String lifetime(Duration ttl) {
        long minutes = ttl.toMinutes();
        if (minutes >= 1) {
            return minutes == 1 ? "1 minute" : minutes + " minutes";
        }
        long seconds = Math.max(1, ttl.toSeconds());
        return seconds == 1 ? "1 second" : seconds + " seconds";
    }

    private static boolean containsLineBreak(String value) {
        return value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0;
    }

    private static String account(String email) {
        if (email == null || email.isBlank()) {
            return "unknown";
        }
        return email.replace('\r', ' ').replace('\n', ' ');
    }
}
