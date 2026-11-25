package lk.ijse.drras.service;

import lk.ijse.drras.dto.UserDTO;

import java.util.List;
import java.util.UUID;

public interface UserService {

    UserDTO createUser(UserDTO dto);

    UserDTO updateUser(UUID id, UserDTO dto);

    UserDTO getUserById(UUID id);

    List<UserDTO> getAllUsers();

    void deleteUser(UUID id);
}