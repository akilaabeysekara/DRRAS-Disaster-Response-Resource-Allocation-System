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

import java.util.List;

/**
 * Creates one account per role for local development (dev profile only).
 * Passwords come from DEV_*_PASSWORD environment variables (.env); an account is skipped when its
 * password is not set, and existing accounts are never modified.
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataSeeder implements ApplicationRunner {

    record SeedAccount(UserRole role, String username, String email, String phone, String passwordVariable) {}

    static final List<SeedAccount> ACCOUNTS = List.of(
            new SeedAccount(UserRole.ADMIN, "dev_admin", "admin@drras.dev", "0700000001", "DEV_ADMIN_PASSWORD"),
            new SeedAccount(UserRole.OFFICER, "dev_officer", "officer@drras.dev", "0700000002", "DEV_OFFICER_PASSWORD"),
            new SeedAccount(UserRole.PUBLIC, "dev_public", "public@drras.dev", "0700000003", "DEV_PUBLIC_PASSWORD")
    );

    private final UserRepository userRepository;
    private final UserService userService;
    private final Environment environment;

    @Override
    public void run(ApplicationArguments args) {

        for (SeedAccount account : ACCOUNTS) {

            if (userRepository.existsByEmail(account.email())) {
                continue;
            }

            String password = environment.getProperty(account.passwordVariable());

            if (password == null || password.isBlank()) {
                log.warn("Skipping dev {} account: {} is not set", account.role(), account.passwordVariable());
                continue;
            }
            if (!PasswordPolicy.accepts(password)) {
                log.warn("Skipping dev {} account: {} does not meet the password policy", account.role(), account.passwordVariable());
                continue;
            }

            UserDTO user = new UserDTO();
            user.setUsername(account.username());
            user.setEmail(account.email());
            user.setPhone(account.phone());
            user.setPassword(password);
            user.setRole(account.role());

            userService.createUser(user);
            log.info("Created dev {} account {}", account.role(), account.email());
        }
    }
}
