package lk.ijse.drras.service;

import lk.ijse.drras.dto.LoginDTO;
import lk.ijse.drras.dto.RegisterRequestDTO;
import lk.ijse.drras.dto.UserDTO;

public interface AuthService {
    LoginDTO login(LoginDTO request);

    UserDTO register(RegisterRequestDTO request);

    void logout(String email);
}
