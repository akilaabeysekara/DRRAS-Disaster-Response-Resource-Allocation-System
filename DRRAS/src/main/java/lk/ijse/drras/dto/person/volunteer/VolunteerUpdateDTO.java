package lk.ijse.drras.dto.person.volunteer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VolunteerUpdateDTO {

    @Size(min = 3, max = 120, message = "Full name must be between 3 and 120 characters")
    private String fullName;

    @Pattern(
            regexp = "^(070|071|072|074|075|076|077|078)[0-9]{7}$",
            message = "Invalid Sri Lankan phone number"
    )
    private String phone;

    @Email(message = "Invalid email format")
    private String email;

    @Size(max = 2000, message = "Experience must be less than 2000 characters")
    private String experience;

    private Boolean approved;

    private String rescueTeamId;
}