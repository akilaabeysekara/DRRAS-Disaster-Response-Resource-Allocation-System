package lk.ijse.drras.dto.person.donor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DonorCreateDTO {

    @NotBlank(message = "Donor ID is required")
    @Size(max = 50, message = "Donor ID must not exceed 50 characters")
    private String id;

    @NotBlank(message = "Name is required")
    @Size(max = 150, message = "Name must not exceed 150 characters")
    private String name;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    @Pattern(
            regexp = "^(070|071|072|074|075|076|077|078)[0-9]{7}$",
            message = "Phone must be a valid Sri Lankan mobile number"
    )
    private String phone;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @Size(max = 150, message = "Organization name must not exceed 150 characters")
    private String organization;

    private Long userId; // reference to User
}