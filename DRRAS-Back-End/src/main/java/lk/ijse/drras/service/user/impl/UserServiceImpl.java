package lk.ijse.drras.service.user.impl;
import lk.ijse.drras.service.donation.PublicDonorLink;


import lk.ijse.drras.service.user.UserService;
import lk.ijse.drras.dto.user.UserDTO;
import lk.ijse.drras.dto.user.UserUpdateDTO;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.security.PasswordPolicy;


import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final PublicDonorLink publicDonorLink;

    @Override
    @Transactional
    public UserDTO createUser(UserDTO dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new CustomException("Email already exists");
        }

        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new CustomException("Username already exists");
        }

        if (userRepository.existsByPhone(dto.getPhone())) {
            throw new CustomException("PhoneNumber already exists");
        }

        PasswordPolicy.require(dto.getPassword());

        User user = modelMapper.map(dto, User.class);

        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setTokenVersion(0);

        user.setActive(true);

        User savedUser = userRepository.save(user);
        publicDonorLink.ensure(savedUser);

        return convertToDTO(savedUser);
    }

    @Override
    @Transactional
    public UserDTO updateUser(UUID id, UserUpdateDTO dto) {
        validatePassword(dto.getPassword());
        List<User> activeAdmins = userRepository.lockActiveAdmins(UserRole.ADMIN);
        User user = userRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (changed(dto.getUsername(), user.getUsername()) && userRepository.existsByUsername(dto.getUsername())) {
            throw new CustomException("Username already exists");
        }
        if (changed(dto.getEmail(), user.getEmail()) && userRepository.existsByEmail(dto.getEmail())) {
            throw new CustomException("Email already exists");
        }
        if (changed(dto.getPhone(), user.getPhone()) && userRepository.existsByPhone(dto.getPhone())) {
            throw new CustomException("Phone already exists");
        }

        UserRole nextRole = dto.getRole() == null ? user.getRole() : dto.getRole();
        boolean nextActive = dto.getActive() == null ? Boolean.TRUE.equals(user.getActive()) : dto.getActive();
        if (isActiveAdmin(user) && !(nextRole == UserRole.ADMIN && nextActive)) {
            rejectLastActiveAdmin(activeAdmins, user.getId(), removalAction(nextRole, nextActive));
        }

        if (dto.getUsername() != null) {
            user.setUsername(dto.getUsername());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getRole() != null) {
            user.setRole(dto.getRole());
        }
        if (dto.getActive() != null) {
            user.setActive(dto.getActive());
        }
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
            user.setTokenVersion(user.getTokenVersion() + 1);
        }

        User savedUser = userRepository.save(user);
        publicDonorLink.ensure(savedUser);
        return convertToDTO(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserById(UUID id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return convertToDTO(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional
    public void deleteUser(UUID id) {
        List<User> activeAdmins = userRepository.lockActiveAdmins(UserRole.ADMIN);
        User user = userRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (isActiveAdmin(user)) {
            rejectLastActiveAdmin(activeAdmins, user.getId(), "deleted");
        }
        userRepository.delete(user);
    }

    private void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            return;
        }
        PasswordPolicy.require(password);
    }

    private static boolean changed(String requested, String current) {
        return requested != null && !requested.equals(current);
    }

    private static boolean isActiveAdmin(User user) {
        return user.getRole() == UserRole.ADMIN && Boolean.TRUE.equals(user.getActive());
    }

    private static void rejectLastActiveAdmin(List<User> activeAdmins, UUID userId, String action) {
        boolean another = activeAdmins.stream().anyMatch(admin -> !userId.equals(admin.getId()));
        if (!another) {
            throw new CustomException("The last active administrator cannot be " + action);
        }
    }

    private static String removalAction(UserRole nextRole, boolean nextActive) {
        boolean demoted = nextRole != UserRole.ADMIN;
        boolean disabled = !nextActive;
        if (demoted && disabled) {
            return "removed";
        }
        if (demoted) {
            return "demoted";
        }
        return "disabled";
    }

    private UserDTO convertToDTO(User user) {

        UserDTO dto = new UserDTO();

        dto.setId(user.getId().toString());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole());
        dto.setActive(user.getActive());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());

        return dto;
    }
}
