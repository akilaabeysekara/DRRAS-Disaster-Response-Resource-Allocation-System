package lk.ijse.drras.dto.rescue.rescueteam;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.rescue.TeamType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RescueTeamUpdateDTO {

    @Size(min = 3, max = 100, message = "Team name must be between 3 and 100 characters")
    private String teamName;

    @Size(min = 2, max = 120, message = "Organization name must be between 2 and 120 characters")
    private String organizationName;

    @Pattern(
            regexp = "^(070|071|072|074|075|076|077|078)\\d{7}$",
            message = "Phone number must be a valid Sri Lankan mobile number"
    )
    private String phoneNumber;

    private TeamType teamType;

    private String userId;
}