package lk.ijse.drras.config;

import lk.ijse.drras.dto.user.UserDTO;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.security.PasswordPolicy;
import lk.ijse.drras.service.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Creates the first production administrator. An existing ADMIN account is left unchanged,
 * including when the bootstrap password is still present. The password is never written to a log.
 * Remove ADMIN_BOOTSTRAP_USERNAME, ADMIN_BOOTSTRAP_EMAIL, ADMIN_BOOTSTRAP_PHONE, and
 * ADMIN_BOOTSTRAP_PASSWORD from the environment after the first successful start.
 */
@Slf4j
@Component
@Profile("prod")
@RequiredArgsConstructor
public class ProdAdminBootstrap implements ApplicationRunner {

    static final String USERNAME = "ADMIN_BOOTSTRAP_USERNAME";
    static final String EMAIL = "ADMIN_BOOTSTRAP_EMAIL";
    static final String PHONE = "ADMIN_BOOTSTRAP_PHONE";
    static final String PASSWORD = "ADMIN_BOOTSTRAP_PASSWORD";
    static final String REMOVAL_REMINDER =
            "Remove ADMIN_BOOTSTRAP_USERNAME, ADMIN_BOOTSTRAP_EMAIL, ADMIN_BOOTSTRAP_PHONE, "
                    + "and ADMIN_BOOTSTRAP_PASSWORD from the environment after initialization.";

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,50}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{10}$");

    private final UserRepository userRepository;
    private final UserService userService;
    private final Environment environment;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRole(UserRole.ADMIN)) {
            log.info("Production administrator already exists. Bootstrap did not change any account. {}",
                    REMOVAL_REMINDER);
            return;
        }

        String username = requiredText(USERNAME);
        String email = requiredText(EMAIL);
        String phone = requiredText(PHONE);
        String password = requiredPassword();
        validate(username, email, phone, password);

        UserDTO user = new UserDTO();
        user.setUsername(username);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(password);
        user.setRole(UserRole.ADMIN);
        userService.createUser(user);
        log.info("Created the production administrator {}. {}", email, REMOVAL_REMINDER);
    }

    private String requiredText(String name) {
        String value = environment.getProperty(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(name + " must be set before the production administrator can be created.");
        }
        return value.trim();
    }

    private String requiredPassword() {
        String value = environment.getProperty(PASSWORD);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(PASSWORD + " must be set before the production administrator can be created.");
        }
        return value;
    }

    private static void validate(String username, String email, String phone, String password) {
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new IllegalStateException(USERNAME + " must be 3 to 50 letters, numbers, or underscores.");
        }
        if (email.length() > 100 || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalStateException(EMAIL + " must be a valid email address.");
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new IllegalStateException(PHONE + " must be 10 digits, with an optional leading plus.");
        }
        if (!PasswordPolicy.accepts(password)) {
            throw new IllegalStateException(PASSWORD + " must be 12 to 100 characters and include a letter and a digit.");
        }
    }
}
