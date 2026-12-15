package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.donation.PublicDonorLink;
import lk.ijse.drras.service.user.impl.UserServiceImpl;


import lk.ijse.drras.dto.user.UserDTO;
import lk.ijse.drras.dto.user.UserUpdateDTO;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private static final UUID ADMIN_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1");
    private static final UUID OTHER_ADMIN_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2");
    private static final UUID OFFICER_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1");

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private PublicDonorLink publicDonorLink;

    private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserServiceImpl(userRepository, new ModelMapper(), passwordEncoder, publicDonorLink);
    }

    @Test
    void updateWithoutPasswordKeepsTheExistingHash() {
        User admin = admin(ADMIN_ID, "admin_one", "0770000001");
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(admin, admin(OTHER_ADMIN_ID, "admin_two", "0770000002")));
        when(userRepository.findByIdForUpdate(ADMIN_ID)).thenReturn(Optional.of(admin));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserUpdateDTO update = new UserUpdateDTO();
        update.setUsername("admin_renamed");
        UserDTO result = service.updateUser(ADMIN_ID, update);

        assertThat(result.getPassword()).isNull();
        assertThat(result.getUsername()).isEqualTo("admin_renamed");
        assertThat(saved().getPassword()).isEqualTo("hashed-secret");
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void updateRoleWithoutPasswordKeepsTheExistingHash() {
        User officer = officer();
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(admin(ADMIN_ID, "admin_one", "0770000001")));
        when(userRepository.findByIdForUpdate(OFFICER_ID)).thenReturn(Optional.of(officer));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserUpdateDTO update = new UserUpdateDTO();
        update.setRole(UserRole.ADMIN);
        UserDTO result = service.updateUser(OFFICER_ID, update);

        assertThat(result.getRole()).isEqualTo(UserRole.ADMIN);
        assertThat(result.getPassword()).isNull();
        assertThat(saved().getPassword()).isEqualTo("hashed-secret");
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void suppliedPasswordIsEncodedAndNotReturned() {
        User officer = officer();
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(admin(ADMIN_ID, "admin_one", "0770000001")));
        when(userRepository.findByIdForUpdate(OFFICER_ID)).thenReturn(Optional.of(officer));
        when(passwordEncoder.encode("newSecret1234")).thenReturn("encoded-new");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserUpdateDTO update = new UserUpdateDTO();
        update.setPassword("newSecret1234");
        UserDTO result = service.updateUser(OFFICER_ID, update);

        assertThat(result.getPassword()).isNull();
        assertThat(saved().getPassword()).isEqualTo("encoded-new");
        assertThat(saved().getTokenVersion()).isEqualTo(1);
    }

    @Test
    void unchangedUsernameDoesNotConflictWithTheSameUser() {
        User officer = officer();
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(admin(ADMIN_ID, "admin_one", "0770000001")));
        when(userRepository.findByIdForUpdate(OFFICER_ID)).thenReturn(Optional.of(officer));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserUpdateDTO update = new UserUpdateDTO();
        update.setUsername("officer_one");
        update.setPhone("0771111111");

        service.updateUser(OFFICER_ID, update);

        assertThat(saved().getUsername()).isEqualTo("officer_one");
        verify(userRepository, never()).existsByUsername(any());
    }

    @Test
    void unchangedPhoneDoesNotConflictWithTheSameUser() {
        User officer = officer();
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(admin(ADMIN_ID, "admin_one", "0770000001")));
        when(userRepository.findByIdForUpdate(OFFICER_ID)).thenReturn(Optional.of(officer));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserUpdateDTO update = new UserUpdateDTO();
        update.setPhone("0771111111");
        update.setUsername("officer_renamed");

        service.updateUser(OFFICER_ID, update);

        assertThat(saved().getPhone()).isEqualTo("0771111111");
        verify(userRepository, never()).existsByPhone(any());
    }

    @Test
    void duplicateUsernameIsRejected() {
        User officer = officer();
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(admin(ADMIN_ID, "admin_one", "0770000001")));
        when(userRepository.findByIdForUpdate(OFFICER_ID)).thenReturn(Optional.of(officer));
        when(userRepository.existsByUsername("taken_name")).thenReturn(true);

        UserUpdateDTO update = new UserUpdateDTO();
        update.setUsername("taken_name");

        assertThatThrownBy(() -> service.updateUser(OFFICER_ID, update))
                .isInstanceOf(CustomException.class)
                .hasMessage("Username already exists");
        verify(userRepository, never()).save(any());
    }

    @Test
    void duplicatePhoneIsRejected() {
        User officer = officer();
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(admin(ADMIN_ID, "admin_one", "0770000001")));
        when(userRepository.findByIdForUpdate(OFFICER_ID)).thenReturn(Optional.of(officer));
        when(userRepository.existsByPhone("0779999999")).thenReturn(true);

        UserUpdateDTO update = new UserUpdateDTO();
        update.setPhone("0779999999");

        assertThatThrownBy(() -> service.updateUser(OFFICER_ID, update))
                .isInstanceOf(CustomException.class)
                .hasMessage("Phone already exists");
        verify(userRepository, never()).save(any());
    }

    @Test
    void missingUserOnUpdateReturnsNotFound() {
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(admin(ADMIN_ID, "admin_one", "0770000001")));
        when(userRepository.findByIdForUpdate(OFFICER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateUser(OFFICER_ID, new UserUpdateDTO()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found");
    }

    @Test
    void missingUserOnReadReturnsNotFound() {
        when(userRepository.findById(OFFICER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getUserById(OFFICER_ID))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found");
    }

    @Test
    void lastActiveAdminCannotBeDeleted() {
        User admin = admin(ADMIN_ID, "admin_one", "0770000001");
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(admin));
        when(userRepository.findByIdForUpdate(ADMIN_ID)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> service.deleteUser(ADMIN_ID))
                .isInstanceOf(CustomException.class)
                .hasMessage("The last active administrator cannot be deleted");
        verify(userRepository, never()).delete(any());
    }

    @Test
    void lastActiveAdminCannotBeDisabled() {
        User admin = admin(ADMIN_ID, "admin_one", "0770000001");
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(admin));
        when(userRepository.findByIdForUpdate(ADMIN_ID)).thenReturn(Optional.of(admin));

        UserUpdateDTO update = new UserUpdateDTO();
        update.setActive(false);

        assertThatThrownBy(() -> service.updateUser(ADMIN_ID, update))
                .isInstanceOf(CustomException.class)
                .hasMessage("The last active administrator cannot be disabled");
        verify(userRepository, never()).save(any());
    }

    @Test
    void lastActiveAdminCannotBeDemoted() {
        User admin = admin(ADMIN_ID, "admin_one", "0770000001");
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(admin));
        when(userRepository.findByIdForUpdate(ADMIN_ID)).thenReturn(Optional.of(admin));

        UserUpdateDTO update = new UserUpdateDTO();
        update.setRole(UserRole.OFFICER);

        assertThatThrownBy(() -> service.updateUser(ADMIN_ID, update))
                .isInstanceOf(CustomException.class)
                .hasMessage("The last active administrator cannot be demoted");
        verify(userRepository, never()).save(any());
    }

    @Test
    void adminCanBeDemotedWhenAnotherActiveAdminExists() {
        User admin = admin(ADMIN_ID, "admin_one", "0770000001");
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(
                admin, admin(OTHER_ADMIN_ID, "admin_two", "0770000002")));
        when(userRepository.findByIdForUpdate(ADMIN_ID)).thenReturn(Optional.of(admin));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserUpdateDTO update = new UserUpdateDTO();
        update.setRole(UserRole.OFFICER);
        UserDTO result = service.updateUser(ADMIN_ID, update);

        assertThat(result.getRole()).isEqualTo(UserRole.OFFICER);
        assertThat(saved().getPassword()).isEqualTo("hashed-secret");
    }

    @Test
    void adminCanBeDisabledWhenAnotherActiveAdminExists() {
        User admin = admin(ADMIN_ID, "admin_one", "0770000001");
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(
                admin, admin(OTHER_ADMIN_ID, "admin_two", "0770000002")));
        when(userRepository.findByIdForUpdate(ADMIN_ID)).thenReturn(Optional.of(admin));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserUpdateDTO update = new UserUpdateDTO();
        update.setActive(false);

        service.updateUser(ADMIN_ID, update);

        assertThat(saved().getActive()).isFalse();
        assertThat(saved().getRole()).isEqualTo(UserRole.ADMIN);
    }

    @Test
    void adminCanBeDeletedWhenAnotherActiveAdminExists() {
        User admin = admin(ADMIN_ID, "admin_one", "0770000001");
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(
                admin, admin(OTHER_ADMIN_ID, "admin_two", "0770000002")));
        when(userRepository.findByIdForUpdate(ADMIN_ID)).thenReturn(Optional.of(admin));

        service.deleteUser(ADMIN_ID);

        verify(userRepository).delete(admin);
    }

    @Test
    void officerChangesAreNotBlockedByTheLastAdminRule() {
        User officer = officer();
        when(userRepository.lockActiveAdmins(UserRole.ADMIN)).thenReturn(List.of(admin(ADMIN_ID, "admin_one", "0770000001")));
        when(userRepository.findByIdForUpdate(OFFICER_ID)).thenReturn(Optional.of(officer));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserUpdateDTO update = new UserUpdateDTO();
        update.setRole(UserRole.PUBLIC);
        update.setActive(false);

        service.updateUser(OFFICER_ID, update);

        assertThat(saved().getRole()).isEqualTo(UserRole.PUBLIC);
        assertThat(saved().getActive()).isFalse();
    }

    private User saved() {
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        return captor.getValue();
    }

    private static User admin(UUID id, String username, String phone) {
        return user(id, username, phone, UserRole.ADMIN);
    }

    private static User officer() {
        return user(OFFICER_ID, "officer_one", "0771111111", UserRole.OFFICER);
    }

    private static User user(UUID id, String username, String phone, UserRole role) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setEmail(username + "@drras.dev");
        user.setPhone(phone);
        user.setPassword("hashed-secret");
        user.setRole(role);
        user.setActive(true);
        return user;
    }
}
