package lk.ijse.drras.dto.user.response;

import jakarta.validation.constraints.Pattern;
import lk.ijse.drras.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserResponseDTO {

    @Pattern(
            regexp = "^USR\\d{5}$",
            message = "User ID must be in format USR00001"
    )
    private String id;

    private String username;

    private String email;

    private UserRole role;

    private Boolean active;
}