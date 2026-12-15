package lk.ijse.drras.security.service;

import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.repository.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    @Test
    void roleIsExposedAsPrefixedAuthority() {
        when(userRepository.findByEmail("officer@drras.lk")).thenReturn(Optional.of(user(UserRole.OFFICER, true)));

        UserDetails details = service.loadUserByUsername("officer@drras.lk");

        assertThat(details.getAuthorities()).extracting(GrantedAuthority::getAuthority).containsExactly("ROLE_OFFICER");
        assertThat(details.isEnabled()).isTrue();
    }

    @Test
    void inactiveUserIsDisabled() {
        when(userRepository.findByEmail("officer@drras.lk")).thenReturn(Optional.of(user(UserRole.OFFICER, false)));

        assertThat(service.loadUserByUsername("officer@drras.lk").isEnabled()).isFalse();
    }

    @Test
    void unknownUserThrows() {
        when(userRepository.findByEmail("nobody@drras.lk")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("nobody@drras.lk"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    private User user(UserRole role, boolean active) {
        User user = new User();
        user.setEmail("officer@drras.lk");
        user.setPassword("hashed");
        user.setRole(role);
        user.setActive(active);
        return user;
    }
}
