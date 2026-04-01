package lk.ijse.drras.dto.rescue.rescueteam;

import lk.ijse.drras.enums.rescue.TeamType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RescueTeamResponseDTO {

    private String id;

    private String teamName;

    private String organizationName;

    private String phoneNumber;

    private TeamType teamType;

    private String userId;

    private int assignedRequestCount;
    private int volunteerCount;
    private int memberCount;
    private int taskCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}