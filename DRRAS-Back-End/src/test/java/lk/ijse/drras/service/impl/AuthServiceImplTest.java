package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.LoginDTO;
import lk.ijse.drras.entity.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.repository.UserRepository;
import lk.ijse.drras.security.jwt.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void unknownEmailThrowsBadCredentials() {
        when(userRepository.findByEmail("nobody@drras.lk")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(loginRequest("nobody@drras.lk", "secret")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid email or password");

        verifyNoInteractions(jwtUtil);
    }

    @Test
    void wrongPasswordThrowsBadCredentials() {
        when(userRepository.findByEmail("admin@drras.lk")).thenReturn(Optional.of(existingUser()));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(loginRequest("admin@drras.lk", "wrong")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid email or password");

        verifyNoInteractions(jwtUtil);
    }

    @Test
    void validCredentialsReturnToken() {
        when(userRepository.findByEmail("admin@drras.lk")).thenReturn(Optional.of(existingUser()));
        when(passwordEncoder.matches("secret", "hashed")).thenReturn(true);
        when(jwtUtil.generateToken("admin@drras.lk", "ADMIN")).thenReturn("jwt-token");

        LoginDTO response = authService.login(loginRequest("admin@drras.lk", "secret"));

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getUsername()).isEqualTo("admin");
        assertThat(response.getRole()).isEqualTo("ADMIN");
    }

    private LoginDTO loginRequest(String email, String password) {
        LoginDTO dto = new LoginDTO();
        dto.setEmail(email);
        dto.setPassword(password);
        return dto;
    }

    private User existingUser() {
        User user = new User();
        user.setUsername("admin");
        user.setEmail("admin@drras.lk");
        user.setPassword("hashed");
        user.setRole(UserRole.ADMIN);
        return user;
    }
}
