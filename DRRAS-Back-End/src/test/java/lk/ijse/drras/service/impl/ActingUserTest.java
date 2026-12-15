package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.user.ActingUser;


import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActingUserTest {

    @Mock private UserRepository userRepository;

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void requireUsesTheAuthenticatedEmail() {
        User user = new User();
        user.setId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        user.setEmail("officer@drras.test");
        user.setRole(UserRole.OFFICER);
        when(userRepository.findByEmail("officer@drras.test")).thenReturn(Optional.of(user));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("officer@drras.test", null,
                        List.of(new SimpleGrantedAuthority("ROLE_OFFICER"))));

        assertThat(new ActingUser(userRepository).require().getId()).isEqualTo(user.getId());
    }

    @Test
    void anonymousCallerIsRejected() {
        SecurityContextHolder.getContext().setAuthentication(
                new AnonymousAuthenticationToken("key", "anonymousUser",
                        List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))));

        assertThatThrownBy(() -> new ActingUser(userRepository).require())
                .isInstanceOf(CustomException.class)
                .hasMessage("Authenticated staff user is required");
    }

    @Test
    void missingAccountIsNotFound() {
        when(userRepository.findByEmail("missing@drras.test")).thenReturn(Optional.empty());
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("missing@drras.test", null,
                        List.of(new SimpleGrantedAuthority("ROLE_OFFICER"))));

        assertThatThrownBy(() -> new ActingUser(userRepository).require())
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found");
    }
}
