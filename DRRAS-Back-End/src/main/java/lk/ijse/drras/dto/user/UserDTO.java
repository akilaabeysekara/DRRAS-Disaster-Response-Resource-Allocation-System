package lk.ijse.drras.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.UserRole;
import lombok.Data;

import java.time.LocalDateTime;


@Data
public class UserDTO {

    private String id;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "Username can contain only letters, numbers, and underscores")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "Password is required")
    @Size(min = 12, max = 100, message = "Password must be 12 to 100 characters and include a letter and a digit")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{12,100}$", message = "Password must be 12 to 100 characters and include a letter and a digit")
    private String password;

    @NotBlank
    @Pattern(regexp = "^\\+?[0-9]{10}$", message = "Invalid phone number format")
    @Column(nullable = false)
    private String phone;

    @NotNull(message = "User role must be provided")
    private UserRole role;

    private Boolean active;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
