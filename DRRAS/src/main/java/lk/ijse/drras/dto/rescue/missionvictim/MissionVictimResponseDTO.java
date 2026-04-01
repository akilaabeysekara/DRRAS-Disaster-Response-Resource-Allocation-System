package lk.ijse.drras.dto.rescue.missionvictim;

import lk.ijse.drras.enums.rescue.RescuedVictimCondition;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MissionVictimResponseDTO {

    private String id;

    private String rescueMissionId;

    private String victimRequestId;

    private RescuedVictimCondition rescueStatus;

    private String notes;

    private String createdAt;

    private String updatedAt;
}