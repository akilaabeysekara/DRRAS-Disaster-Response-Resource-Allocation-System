package lk.ijse.drras.service.user;
import lk.ijse.drras.service.user.AuthServiceImpl;


import lk.ijse.drras.dto.user.LoginDTO;
import lk.ijse.drras.dto.user.RegisterRequestDTO;
import lk.ijse.drras.dto.user.UserDTO;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.security.jwt.JwtUtil;
import lk.ijse.drras.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void unknownEmailThrowsBadCredentials() {
        when(userRepository.findByEmail("nobody@drras.lk")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(loginRequest("nobody@drras.lk", "secret")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid email or password");

        verify(passwordEncoder).matches("secret", AuthServiceImpl.UNKNOWN_USER_PASSWORD_HASH);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void wrongPasswordThrowsBadCredentials() {
        when(userRepository.findByEmail("admin@drras.lk")).thenReturn(Optional.of(existingUser(true)));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(loginRequest("admin@drras.lk", "wrong")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid email or password");

        verifyNoInteractions(jwtUtil);
    }

    @Test
    void disabledAccountWithCorrectPasswordIsRejected() {
        when(userRepository.findByEmail("admin@drras.lk")).thenReturn(Optional.of(existingUser(false)));
        when(passwordEncoder.matches("secret", "hashed")).thenReturn(true);

        assertThatThrownBy(() -> authService.login(loginRequest("admin@drras.lk", "secret")))
                .isInstanceOf(DisabledException.class)
                .hasMessage("Account is disabled");

        verifyNoInteractions(jwtUtil);
    }

    @Test
    void disabledAccountWithWrongPasswordDoesNotRevealStatus() {
        when(userRepository.findByEmail("admin@drras.lk")).thenReturn(Optional.of(existingUser(false)));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(loginRequest("admin@drras.lk", "wrong")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid email or password");
    }

    @Test
    void validCredentialsReturnToken() {
        when(userRepository.findByEmail("admin@drras.lk")).thenReturn(Optional.of(existingUser(true)));
        when(passwordEncoder.matches("secret", "hashed")).thenReturn(true);
        when(jwtUtil.generateToken("admin@drras.lk", "ADMIN", 0)).thenReturn("jwt-token");

        LoginDTO response = authService.login(loginRequest("admin@drras.lk", "secret"));

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getUsername()).isEqualTo("admin");
        assertThat(response.getRole()).isEqualTo("ADMIN");
        assertThat(response.getPassword()).isNull();
    }

    @Test
    void registrationAlwaysCreatesPublicUser() {
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setUsername("nimal_p");
        request.setEmail("nimal@example.com");
        request.setPassword("secret123");
        request.setPhone("0771234567");

        UserDTO created = new UserDTO();
        created.setRole(UserRole.PUBLIC);
        ArgumentCaptor<UserDTO> captor = ArgumentCaptor.forClass(UserDTO.class);
        when(userService.createUser(captor.capture())).thenReturn(created);

        UserDTO result = authService.register(request);

        UserDTO passedToUserService = captor.getValue();
        assertThat(passedToUserService.getRole()).isEqualTo(UserRole.PUBLIC);
        assertThat(passedToUserService.getUsername()).isEqualTo("nimal_p");
        assertThat(passedToUserService.getEmail()).isEqualTo("nimal@example.com");
        assertThat(passedToUserService.getPassword()).isEqualTo("secret123");
        assertThat(passedToUserService.getPhone()).isEqualTo("0771234567");
        assertThat(result).isSameAs(created);
        verify(userService).createUser(passedToUserService);
    }

    @Test
    void authenticationLogsDoNotIncludePasswordsOrTokens() throws Exception {
        String source = Files.readString(Path.of("src/main/java/lk/ijse/drras/service/user/AuthServiceImpl.java"));
        for (String line : source.split("\n")) {
            if (line.contains("log.")) {
                assertThat(line).doesNotContain("getPassword()").doesNotContain("getToken()").doesNotContain("secret");
            }
        }
    }

    private LoginDTO loginRequest(String email, String password) {
        LoginDTO dto = new LoginDTO();
        dto.setEmail(email);
        dto.setPassword(password);
        return dto;
    }

    private User existingUser(boolean active) {
        User user = new User();
        user.setUsername("admin");
        user.setEmail("admin@drras.lk");
        user.setPassword("hashed");
        user.setRole(UserRole.ADMIN);
        user.setActive(active);
        return user;
    }
}
