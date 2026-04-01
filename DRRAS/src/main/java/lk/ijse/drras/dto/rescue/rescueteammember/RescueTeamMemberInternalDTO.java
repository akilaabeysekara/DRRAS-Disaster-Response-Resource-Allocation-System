package lk.ijse.drras.dto.rescue.rescueteammember;

import lk.ijse.drras.enums.person.MemberRole;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RescueTeamMemberInternalDTO {

    private String id;

    private String name;

    private String phone;

    private MemberRole role;

    private String rescueTeamId;
}