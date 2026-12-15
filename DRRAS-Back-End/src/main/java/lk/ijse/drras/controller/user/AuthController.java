package lk.ijse.drras.controller.user;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.user.ForgotPasswordRequest;
import lk.ijse.drras.dto.user.LoginDTO;
import lk.ijse.drras.dto.user.RegisterRequestDTO;
import lk.ijse.drras.dto.user.ResetPasswordRequest;
import lk.ijse.drras.dto.user.UserDTO;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.service.user.AuthService;
import lk.ijse.drras.service.user.PasswordResetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    @PostMapping("/login")
    public ResponseEntity<APIResponse<LoginDTO>> login(
            @Valid @RequestBody LoginDTO request){

        LoginDTO response = authService.login(request);

        return ResponseEntity.ok(
                new APIResponse<>(200, "Login successful", response)
        );
    }

    @PostMapping("/register")
    public ResponseEntity<APIResponse<UserDTO>> register(
            @Valid @RequestBody RegisterRequestDTO request){

        UserDTO response = authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new APIResponse<>(HttpStatus.CREATED.value(), "Registration successful", response)
        );
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<APIResponse<Object>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        String message = passwordResetService.requestReset(request.getEmail());
        return ResponseEntity.ok(new APIResponse<>(HttpStatus.OK.value(), message, null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<APIResponse<Object>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        String message = passwordResetService.resetPassword(request);
        return ResponseEntity.ok(new APIResponse<>(HttpStatus.OK.value(), message, null));
    }

    @PostMapping("/logout")
    public ResponseEntity<APIResponse<Object>> logout(Authentication authentication) {
        authService.logout(authentication.getName());
        return ResponseEntity.ok(new APIResponse<>(HttpStatus.OK.value(), "Logged out", null));
    }
}
