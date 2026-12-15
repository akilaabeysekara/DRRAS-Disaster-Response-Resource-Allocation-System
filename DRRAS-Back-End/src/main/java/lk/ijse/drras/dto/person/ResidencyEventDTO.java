package lk.ijse.drras.dto.person;

import lk.ijse.drras.enums.person.ResidencyClass;
import lk.ijse.drras.enums.person.ResidencyContext;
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
