package lk.ijse.drras.service.user;

import lk.ijse.drras.dto.user.UserDTO;
import lk.ijse.drras.dto.user.UserUpdateDTO;

import java.util.List;
import java.util.UUID;

public interface UserService {

    UserDTO createUser(UserDTO dto);

    UserDTO updateUser(UUID id, UserUpdateDTO dto);

    UserDTO getUserById(UUID id);

    List<UserDTO> getAllUsers();

    void deleteUser(UUID id);
}