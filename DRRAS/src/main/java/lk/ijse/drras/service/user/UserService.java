package lk.ijse.drras.service.user;

import lk.ijse.drras.dto.user.UserCreateDTO;
import lk.ijse.drras.dto.user.UserUpdateDTO;
import lk.ijse.drras.dto.user.UserResponseDTO;

import java.util.List;

public interface UserService {

    UserResponseDTO createUser(UserCreateDTO dto);

    UserResponseDTO updateUser(String id, UserUpdateDTO dto);

    UserResponseDTO getUserById(String id);

    List<UserResponseDTO> getAllUsers();

    void deleteUser(String id);
}