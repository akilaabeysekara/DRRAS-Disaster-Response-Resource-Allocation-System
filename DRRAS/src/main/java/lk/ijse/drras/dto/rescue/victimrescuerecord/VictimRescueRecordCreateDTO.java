package lk.ijse.drras.dto.rescue.victimrescuerecord;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.rescue.VictimCondition;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class VictimRescueRecordCreateDTO {

    @NotBlank(message = "Rescue mission ID is required")
    private String rescueMissionId;

    @NotBlank(message = "Recipient ID is required")
    private String recipientId;

    @NotNull(message = "Victim condition must be provided")
    private VictimCondition rescuedCondition;

    @NotNull(message = "Evacuation status must be specified")
    private Boolean evacuated;

    @NotNull(message = "Rescue time must be provided")
    private LocalDateTime rescuedAt;

    private String shelterId;
}