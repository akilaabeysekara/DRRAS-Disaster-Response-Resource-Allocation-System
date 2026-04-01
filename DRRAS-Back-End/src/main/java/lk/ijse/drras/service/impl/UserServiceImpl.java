package lk.ijse.drras.service.impl;

import lk.ijse.drras.service.UserService;
import lk.ijse.drras.dto.UserDTO;
import lk.ijse.drras.entity.User;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.UserRepository;


import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final IdGenerator idGenerator;
    private final PasswordEncoder passwordEncoder;

    //Create user
    @Override
    public UserDTO createUser(UserDTO dto) {

        //Check duplicate email
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new CustomException("Email already exists");
        }

        //Check duplicate username
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new CustomException("Username already exists");
        }

        //Check duplicate phone number
        if (userRepository.existsByPhone(dto.getPhone())) {
            throw new CustomException("PhoneNumber already exists");
        }

        User user = modelMapper.map(dto, User.class);

        user.setId(idGenerator.generate("users", "USR"));

        //Encrypt password
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        //Set default active state
        user.setActive(true);

        User savedUser = userRepository.save(user);

        return convertToDTO(savedUser);
    }

    //Update user
    @Override
    public UserDTO updateUser(String id, UserDTO dto) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new CustomException("User not found"));

        //Check duplicate email
        if (dto.getEmail() != null &&
                userRepository.existsByEmail(dto.getEmail()) &&
                !dto.getEmail().equals(user.getEmail())) {

            throw new CustomException("Email already exists");
        }

        //Check duplicate username
        if (dto.getPhone() != null &&
                userRepository.existsByUsername(dto.getUsername()) &&
                !dto.getUsername().equals(user.getUsername())) {

            throw new CustomException("Username already exists");
        }

        //Check duplicate phone number
        if (dto.getUsername() != null &&
                userRepository.existsByPhone(dto.getPhone()) &&
                !dto.getPhone().equals(user.getPhone())) {

            throw new CustomException("Phone already exists");
        }

        //Update fields safely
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

        //Update password safely
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        User updatedUser = userRepository.save(user);

        return convertToDTO(updatedUser);
    }

    //Get user by ID
    @Override
    public UserDTO getUserById(String id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new CustomException("User not found"));

        return convertToDTO(user);
    }

    //Get all users
    @Override
    public List<UserDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Delete user
    @Override
    public void deleteUser(String id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new CustomException("User not found"));

        userRepository.delete(user);
    }

    //Convert Entity -> DTO
    private UserDTO convertToDTO(User user) {

        UserDTO dto = new UserDTO();

        dto.setId(user.getId());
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