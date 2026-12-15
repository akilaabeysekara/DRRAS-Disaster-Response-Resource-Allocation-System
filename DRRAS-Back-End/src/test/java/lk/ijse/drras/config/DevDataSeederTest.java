package lk.ijse.drras.config;

import lk.ijse.drras.dto.user.UserDTO;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DevDataSeederTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @Test
    void createsOneAccountPerRoleWhenPasswordsAreSet() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("DEV_ADMIN_PASSWORD", "admin-pass-123")
                .withProperty("DEV_OFFICER_PASSWORD", "officer-pass-123")
                .withProperty("DEV_PUBLIC_PASSWORD", "public-pass-123");
        when(userRepository.existsByEmail(anyString())).thenReturn(false);

        new DevDataSeeder(userRepository, userService, environment).run(null);

        ArgumentCaptor<UserDTO> captor = ArgumentCaptor.forClass(UserDTO.class);
        verify(userService, times(3)).createUser(captor.capture());
        assertThat(captor.getAllValues()).extracting(UserDTO::getRole)
                .containsExactly(UserRole.ADMIN, UserRole.OFFICER, UserRole.PUBLIC);
        assertThat(captor.getAllValues().get(0).getPassword()).isEqualTo("admin-pass-123");
    }

    @Test
    void existingAccountsAreNotModified() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("DEV_ADMIN_PASSWORD", "admin-pass-123")
                .withProperty("DEV_OFFICER_PASSWORD", "officer-pass-123")
                .withProperty("DEV_PUBLIC_PASSWORD", "public-pass-123");
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        new DevDataSeeder(userRepository, userService, environment).run(null);

        verify(userService, never()).createUser(any());
    }

    @Test
    void accountWithoutPasswordIsSkipped() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("DEV_ADMIN_PASSWORD", "admin-pass-123")
                .withProperty("DEV_OFFICER_PASSWORD", " ");
        when(userRepository.existsByEmail(anyString())).thenReturn(false);

        new DevDataSeeder(userRepository, userService, environment).run(null);

        ArgumentCaptor<UserDTO> captor = ArgumentCaptor.forClass(UserDTO.class);
        verify(userService, times(1)).createUser(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo(UserRole.ADMIN);
    }
}
