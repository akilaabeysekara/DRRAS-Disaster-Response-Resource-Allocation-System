package lk.ijse.drras.dto.rescue.victimrescuerecord;

import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.rescue.VictimCondition;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class VictimRescueRecordUpdateDTO {

    private VictimCondition rescuedCondition;

    private Boolean evacuated;

    private LocalDateTime rescuedAt;

    private String shelterId;

    @NotNull(message = "Record ID is required for update")
    private String id;
}