package lk.ijse.drras.service;

import lk.ijse.drras.dto.ResetPasswordRequest;

public interface PasswordResetService {

    String requestReset(String email);

    String resetPassword(ResetPasswordRequest request);
}
