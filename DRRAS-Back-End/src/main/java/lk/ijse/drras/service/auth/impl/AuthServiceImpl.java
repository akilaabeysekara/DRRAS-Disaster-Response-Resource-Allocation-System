package lk.ijse.drras.service.auth.impl;

import lk.ijse.drras.dto.auth.LoginRequestDTO;
import lk.ijse.drras.dto.auth.LoginResponseDTO;
import lk.ijse.drras.service.auth.AuthService;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.security.jwt.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {

        User user=userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email"));

        if(!passwordEncoder.matches(request.getPassword(),user.getPassword())){
            throw new RuntimeException("Invalid password");
        }

        String token=jwtUtil.generateToken(user.getEmail(),user.getRole().name());

        return new LoginResponseDTO(
                token,
                user.getUsername(),
                user.getRole().name()
        );
    }
}