package lk.ijse.drras.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.user.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserInternalDTO {

    @NotBlank(message = "User ID is required")
    @Pattern(
            regexp = "^USR\\d{5}$",
            message = "User ID must be in format USR00001"
    )
    private String id;

    @NotBlank(message = "Username is required")
    @Pattern(
            regexp = "^[A-Za-z0-9_]{3,30}$",
            message = "Username must contain only letters, numbers, and underscores (3-30 characters)"
    )
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(
            min = 8,
            max = 255,
            message = "Password must be between 8 and 255 characters"
    )
    private String password;

    @NotNull(message = "User role is required")
    private UserRole role;

    private Boolean active;
}