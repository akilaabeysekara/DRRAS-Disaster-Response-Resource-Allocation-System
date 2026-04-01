package lk.ijse.drras.service;

import lk.ijse.drras.dto.UserDTO;

import java.util.List;

public interface UserService {

    UserDTO createUser(UserDTO dto);

    UserDTO updateUser(String id, UserDTO dto);

    UserDTO getUserById(String id);

    List<UserDTO> getAllUsers();

    void deleteUser(String id);
}