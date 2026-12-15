package lk.ijse.drras.dto.person;

import lk.ijse.drras.enums.person.VerificationStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class VerificationEventDTO {

    private String id;
    private VerificationStatus previousStatus;
    private VerificationStatus newStatus;
    private String note;
    private String personId;
    private String householdId;
    private UUID actorId;
    private LocalDateTime createdAt;
}
