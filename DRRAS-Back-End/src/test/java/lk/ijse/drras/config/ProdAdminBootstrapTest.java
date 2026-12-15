package lk.ijse.drras.config;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import lk.ijse.drras.dto.user.UserDTO;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.mock.env.MockEnvironment;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdAdminBootstrapTest {

    private static final String PASSWORD = "do-not-log-this-password9";

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @Test
    void existingAdministratorIsNotChangedEvenWhenThePasswordRemains() {
        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(true);
        List<String> messages = capture(() -> bootstrap(environment()).run(null));

        verify(userService, never()).createUser(any());
        assertThat(messages).anyMatch(message -> message.contains("already exists"));
        assertThat(messages).anyMatch(message -> message.contains("ADMIN_BOOTSTRAP_PASSWORD"));
        assertThat(messages).anyMatch(message -> message.contains("after initialization"));
        assertThat(messages).noneMatch(message -> message.contains(PASSWORD));
    }

    @Test
    void existingAdministratorDoesNotRequireBootstrapValues() {
        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(true);

        new ProdAdminBootstrap(userRepository, userService, new MockEnvironment()).run(null);

        verify(userService, never()).createUser(any());
    }

    @Test
    void missingBootstrapValueFailsStartupAndDoesNotCreateAnAccount() {
        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(false);
        MockEnvironment environment = environment();
        environment.setProperty(ProdAdminBootstrap.EMAIL, " ");

        assertThatThrownBy(() -> bootstrap(environment).run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ADMIN_BOOTSTRAP_EMAIL")
                .hasMessageNotContaining(PASSWORD);
        verify(userService, never()).createUser(any());
    }

    @Test
    void shortPasswordIsRejectedWithoutLoggingIt() {
        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(false);
        MockEnvironment environment = environment();
        environment.setProperty(ProdAdminBootstrap.PASSWORD, "12345678901");

        List<String> messages = capture(() -> assertThatThrownBy(() -> bootstrap(environment).run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("12 to 100 characters")
                .hasMessageNotContaining("12345678901"));

        verify(userService, never()).createUser(any());
        assertThat(messages).noneMatch(message -> message.contains("12345678901"));
    }

    @Test
    void invalidIdentityIsRejectedBeforeCreate() {
        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(false);
        MockEnvironment environment = environment();
        environment.setProperty(ProdAdminBootstrap.PHONE, "077");

        assertThatThrownBy(() -> bootstrap(environment).run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ADMIN_BOOTSTRAP_PHONE")
                .hasMessageNotContaining(PASSWORD);
        verify(userService, never()).createUser(any());
    }

    @Test
    void createsOnlyTheProductionAdministrator() {
        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(false);
        List<String> messages = capture(() -> bootstrap(environment()).run(null));

        ArgumentCaptor<UserDTO> captor = ArgumentCaptor.forClass(UserDTO.class);
        verify(userService).createUser(captor.capture());
        UserDTO created = captor.getValue();
        assertThat(created.getRole()).isEqualTo(UserRole.ADMIN);
        assertThat(created.getUsername()).isEqualTo("prod_admin");
        assertThat(created.getEmail()).isEqualTo("admin@drras.example");
        assertThat(created.getPhone()).isEqualTo("0712345678");
        assertThat(created.getPassword()).isEqualTo(PASSWORD);
        assertThat(captor.getAllValues()).extracting(UserDTO::getRole).containsOnly(UserRole.ADMIN);
        assertThat(messages).anyMatch(message -> message.contains("admin@drras.example"));
        assertThat(messages).anyMatch(message -> message.contains("ADMIN_BOOTSTRAP_PASSWORD"));
        assertThat(messages).anyMatch(message -> message.contains("after initialization"));
        assertThat(messages).noneMatch(message -> message.contains(PASSWORD));
    }

    @Test
    void createFailureDoesNotAddThePasswordToTheError() {
        when(userRepository.existsByRole(UserRole.ADMIN)).thenReturn(false);
        when(userService.createUser(any())).thenThrow(new CustomException("Email already exists"));

        assertThatThrownBy(() -> bootstrap(environment()).run(null))
                .isInstanceOf(CustomException.class)
                .hasMessage("Email already exists")
                .hasMessageNotContaining(PASSWORD);
    }

    private ProdAdminBootstrap bootstrap(MockEnvironment environment) {
        return new ProdAdminBootstrap(userRepository, userService, environment);
    }

    private static MockEnvironment environment() {
        return new MockEnvironment()
                .withProperty(ProdAdminBootstrap.USERNAME, "prod_admin")
                .withProperty(ProdAdminBootstrap.EMAIL, "admin@drras.example")
                .withProperty(ProdAdminBootstrap.PHONE, "0712345678")
                .withProperty(ProdAdminBootstrap.PASSWORD, PASSWORD);
    }

    private static List<String> capture(Runnable action) {
        Logger logger = (Logger) LoggerFactory.getLogger(ProdAdminBootstrap.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            action.run();
        } finally {
            logger.detachAppender(appender);
        }
        return appender.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
    }
}
