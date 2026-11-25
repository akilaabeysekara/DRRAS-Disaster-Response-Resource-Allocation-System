package lk.ijse.drras.service.impl;


import lk.ijse.drras.dto.LoginDTO;
import lk.ijse.drras.dto.RegisterRequestDTO;
import lk.ijse.drras.dto.UserDTO;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.service.AuthService;
import lk.ijse.drras.service.UserService;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.entity.User;
import lk.ijse.drras.repository.UserRepository;
import lk.ijse.drras.security.jwt.JwtUtil;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    @Override
    public LoginDTO login(LoginDTO dto) {

        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        //Checked after the password so account status is only revealed to the account owner
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new DisabledException("Account is disabled");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        dto.setToken(token);
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole().name());
        dto.setPassword(null);

        return dto;
    }

    @Override
    public UserDTO register(RegisterRequestDTO request) {

        UserDTO user = new UserDTO();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setPhone(request.getPhone());
        user.setRole(UserRole.PUBLIC);

        return userService.createUser(user);
    }
}
