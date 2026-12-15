package lk.ijse.drras.service.user;

import lk.ijse.drras.dto.user.ResetPasswordRequest;

public interface PasswordResetService {

    String requestReset(String email);

    String resetPassword(ResetPasswordRequest request);
}
