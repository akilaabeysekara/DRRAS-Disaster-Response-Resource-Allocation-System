package lk.ijse.drras.service.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.user.request.UserRequestDTO;
import lk.ijse.drras.dto.user.request.UserUpdateDTO;
import lk.ijse.drras.dto.user.response.UserResponseDTO;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.mapper.UserMapper;
import lk.ijse.drras.repository.UserRepository;
import lk.ijse.drras.service.UserService;
import lk.ijse.drras.util.IdGenerator;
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


    @Override
    public UserResponseDTO createUser(UserRequestDTO dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new CustomException("Email already exists");
        }

        User user = mapper.toEntity(dto);

        user.setId(idGenerator.generate("users", "USR"));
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