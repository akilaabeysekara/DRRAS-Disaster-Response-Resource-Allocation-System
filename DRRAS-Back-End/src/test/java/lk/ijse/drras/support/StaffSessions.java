package lk.ijse.drras.support;

import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.UserRole;
import lk.ijse.drras.repository.user.UserRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

public final class StaffSessions {

    private StaffSessions() {
    }

    public static void signIn(UserRepository users, String email, String username) {
        if (!users.existsByEmail(email)) {
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPassword("hash");
            user.setPhone("0710000001");
            user.setRole(UserRole.OFFICER);
            user.setActive(true);
            users.saveAndFlush(user);
        }
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                email, null, List.of(new SimpleGrantedAuthority("ROLE_OFFICER"))));
    }
}
