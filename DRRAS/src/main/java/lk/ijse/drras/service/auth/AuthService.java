package lk.ijse.drras.service.auth;

import lk.ijse.drras.dto.auth.LoginRequestDTO;
import lk.ijse.drras.dto.auth.LoginResponseDTO;

public interface AuthService {

    LoginResponseDTO login(LoginRequestDTO request);

}