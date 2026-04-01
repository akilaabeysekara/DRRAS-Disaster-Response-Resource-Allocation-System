package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.LoginDTO;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin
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
}