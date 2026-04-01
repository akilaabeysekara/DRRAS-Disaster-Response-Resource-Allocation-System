package lk.ijse.drras.service.user.impl;

import lk.ijse.drras.service.user.UserService;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.user.UserCreateDTO;
import lk.ijse.drras.dto.user.UserUpdateDTO;
import lk.ijse.drras.dto.user.UserResponseDTO;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.mapper.user.UserMapper;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper mapper;
    private final IdGenerator idGenerator;
    private final PasswordEncoder passwordEncoder;



    @Override
    public UserResponseDTO createUser(UserCreateDTO dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new CustomException("Email already exists");
        }

        User user = mapper.toEntity(dto);

        user.setId(idGenerator.generate("users", "USR"));
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setActive(true);

        User savedUser = userRepository.save(user);

        return mapper.toResponse(savedUser);
    }

    @Override
    public UserResponseDTO updateUser(String id, UserUpdateDTO dto) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new CustomException("User not found"));

        if (dto.getEmail() != null
                && userRepository.existsByEmail(dto.getEmail())
                && !dto.getEmail().equals(user.getEmail())) {

            throw new CustomException("Email already exists");
        }

        mapper.updateEntity(user, dto);

        return mapper.toResponse(user);
    }

    @Override
    public UserResponseDTO getUserById(String id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new CustomException("User not found"));

        return mapper.toResponse(user);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public void deleteUser(String id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new CustomException("User not found"));

        userRepository.delete(user);
    }
}