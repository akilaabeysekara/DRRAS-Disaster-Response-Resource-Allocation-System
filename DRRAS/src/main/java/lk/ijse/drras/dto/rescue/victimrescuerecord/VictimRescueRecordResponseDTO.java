package lk.ijse.drras.dto.rescue.victimrescuerecord;

import lk.ijse.drras.enums.rescue.VictimCondition;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VictimRescueRecordResponseDTO {

    private String id;

    private String rescueMissionId;

    private String recipientId;

    private VictimCondition rescuedCondition;

    private Boolean evacuated;

    private String rescuedAt;

    private String shelterId;

    private String createdAt;

    private String updatedAt;
}