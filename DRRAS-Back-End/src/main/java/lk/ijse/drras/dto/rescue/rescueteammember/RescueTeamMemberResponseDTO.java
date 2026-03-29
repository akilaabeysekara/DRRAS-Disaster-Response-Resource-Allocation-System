package lk.ijse.drras.dto.rescue.rescueteammember;

import lk.ijse.drras.enums.person.MemberRole;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RescueTeamMemberResponseDTO {

    private String id;

    private String name;

    private String phone;

    private MemberRole role;

    private String rescueTeamId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}