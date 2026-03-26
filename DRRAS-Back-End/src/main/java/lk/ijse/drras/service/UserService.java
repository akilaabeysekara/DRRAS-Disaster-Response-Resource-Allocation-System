package lk.ijse.drras.service;

import lk.ijse.drras.dto.user.request.UserRequestDTO;
import lk.ijse.drras.dto.user.request.UserUpdateDTO;
import lk.ijse.drras.dto.user.response.UserResponseDTO;

import java.util.List;

public interface UserService {

    UserResponseDTO createUser(UserRequestDTO dto);

    UserResponseDTO updateUser(String id, UserUpdateDTO dto);

    UserResponseDTO getUserById(String id);

    List<UserResponseDTO> getAllUsers();

    void deleteUser(String id);
}