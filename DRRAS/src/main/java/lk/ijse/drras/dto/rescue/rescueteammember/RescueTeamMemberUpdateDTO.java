package lk.ijse.drras.dto.rescue.rescueteammember;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.person.MemberRole;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RescueTeamMemberUpdateDTO {

    @Size(max = 120, message = "Name cannot exceed 120 characters")
    private String name;

    @Pattern(
            regexp = "^(070|071|072|074|075|076|077|078)[0-9]{7}$",
            message = "Phone must be a valid Sri Lankan mobile number"
    )
    private String phone;

    private MemberRole role;

    private String rescueTeamId;
}