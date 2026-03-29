package lk.ijse.drras.controller.auth;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.auth.LoginRequestDTO;
import lk.ijse.drras.dto.auth.LoginResponseDTO;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.response.APIResponse;
import lk.ijse.drras.service.auth.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<APIResponse<LoginResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO request){

        LoginResponseDTO response = authService.login(request);

        return ResponseEntity.ok(
                new APIResponse<>(200,"Login successful",response)
        );
    }
}