package lk.ijse.drras.dto.person.donor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DonorUpdateDTO {

    @Size(max = 150, message = "Name must not exceed 150 characters")
    private String name;

    @Email(message = "Invalid email format")
    private String email;

    @Pattern(
            regexp = "^(070|071|072|074|075|076|077|078)[0-9]{7}$",
            message = "Phone must be a valid Sri Lankan mobile number"
    )
    private String phone;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @Size(max = 150, message = "Organization must not exceed 150 characters")
    private String organization;

    private String userId;
}