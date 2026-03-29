package lk.ijse.drras.dto.rescue.rescueteammember;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.person.MemberRole;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RescueTeamMemberCreateDTO {

    @NotBlank(message = "Member name is required")
    @Size(max = 120, message = "Name cannot exceed 120 characters")
    private String name;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^(070|071|072|074|075|076|077|078)[0-9]{7}$",
            message = "Phone must be a valid Sri Lankan mobile number"
    )
    private String phone;

    @NotNull(message = "Member role is required")
    private MemberRole role;

    @NotBlank(message = "Rescue team ID is required")
    private String rescueTeamId;
}