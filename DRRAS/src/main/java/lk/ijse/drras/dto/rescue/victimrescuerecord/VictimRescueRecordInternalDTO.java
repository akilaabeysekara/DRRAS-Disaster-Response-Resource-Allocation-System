package lk.ijse.drras.dto.rescue.victimrescuerecord;

import lk.ijse.drras.enums.rescue.VictimCondition;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class VictimRescueRecordInternalDTO {

    private String id;

    private String rescueMissionId;

    private String recipientId;

    private VictimCondition rescuedCondition;

    private Boolean evacuated;

    private LocalDateTime rescuedAt;

    private String shelterId;
}