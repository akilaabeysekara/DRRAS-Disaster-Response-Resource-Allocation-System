package lk.ijse.drras.dto.rescue.missionvictim;

import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.rescue.RescuedVictimCondition;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MissionVictimUpdateDTO {

    private RescuedVictimCondition rescueStatus;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;
}