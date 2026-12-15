package lk.ijse.drras.dto.donation;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class DonorDTO {

    private String id;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^\\+?[0-9]{10}$", message = "Invalid phone number format")
    private String phone;
}