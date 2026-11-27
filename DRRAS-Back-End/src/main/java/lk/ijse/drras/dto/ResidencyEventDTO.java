package lk.ijse.drras.dto;

import lk.ijse.drras.enums.ResidencyClass;
import lk.ijse.drras.enums.ResidencyContext;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ResidencyEventDTO {

    private String id;
    private String personId;
    private String disasterEventId;
    private ResidencyClass previousResidency;
    private ResidencyClass newResidency;
    private ResidencyContext previousContext;
    private ResidencyContext newContext;
    private UUID actorId;
    private LocalDateTime createdAt;
}
