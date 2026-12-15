package lk.ijse.drras.service.user.impl;


import lk.ijse.drras.dto.user.LoginDTO;
import lk.ijse.drras.dto.user.RegisterRequestDTO;
import lk.ijse.drras.dto.user.UserDTO;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.service.user.AuthService;
import lk.ijse.drras.service.user.UserService;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.security.jwt.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    //A valid hash so an unknown email still pays the BCrypt cost. It is not an account password.
    static final String UNKNOWN_USER_PASSWORD_HASH = BCrypt.hashpw("drras-login-timing-pad", BCrypt.gensalt(10));

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    @Override
    public LoginDTO login(LoginDTO dto) {

        User user = userRepository.findByEmail(dto.getEmail()).orElse(null);
        String storedHash = user == null ? UNKNOWN_USER_PASSWORD_HASH : user.getPassword();
        boolean passwordMatches = passwordEncoder.matches(dto.getPassword(), storedHash);

        if (user == null || !passwordMatches) {
            log.warn("Login failed for {}", account(dto.getEmail()));
            throw new BadCredentialsException("Invalid email or password");
        }

        //Checked after the password so account status is only revealed to the account owner
        if (!Boolean.TRUE.equals(user.getActive())) {
            log.warn("Login rejected for disabled account {}", account(user.getEmail()));
            throw new DisabledException("Account is disabled");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getTokenVersion());

        dto.setToken(token);
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole().name());
        dto.setPassword(null);
        log.info("Login succeeded for {}", account(user.getEmail()));

        return dto;
    }

    private static String account(String email) {
        if (email == null || email.isBlank()) {
            return "unknown";
        }
        return email.replace('\r', ' ').replace('\n', ' ');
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

    @Override
    @Transactional
    public void logout(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);
        log.info("Login session revoked for {}", account(user.getEmail()));
    }
}
