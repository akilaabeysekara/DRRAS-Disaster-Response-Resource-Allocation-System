package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.LoginDTO;
import lk.ijse.drras.dto.RegisterRequestDTO;
import lk.ijse.drras.dto.UserDTO;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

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

    @PostMapping("/logout")
    public ResponseEntity<APIResponse<Object>> logout(Authentication authentication) {
        authService.logout(authentication.getName());
        return ResponseEntity.ok(new APIResponse<>(HttpStatus.OK.value(), "Logged out", null));
    }
}
