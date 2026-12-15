package lk.ijse.drras.service.user;

import lk.ijse.drras.dto.user.LoginDTO;
import lk.ijse.drras.dto.user.RegisterRequestDTO;
import lk.ijse.drras.dto.user.UserDTO;

public interface AuthService {
    LoginDTO login(LoginDTO request);

    UserDTO register(RegisterRequestDTO request);

    void logout(String email);
}
