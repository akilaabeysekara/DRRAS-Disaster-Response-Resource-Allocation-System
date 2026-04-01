package lk.ijse.drras.service;

import lk.ijse.drras.dto.LoginDTO;

public interface AuthService {

    LoginDTO login(LoginDTO request);

}