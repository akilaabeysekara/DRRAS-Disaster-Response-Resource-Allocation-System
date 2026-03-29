package lk.ijse.drras.dto.rescue.rescueteam;

import lk.ijse.drras.enums.rescue.TeamType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RescueTeamInternalDTO {

    private String id;

    private String teamName;

    private String organizationName;

    private String phoneNumber;

    private TeamType teamType;

    private String userId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}