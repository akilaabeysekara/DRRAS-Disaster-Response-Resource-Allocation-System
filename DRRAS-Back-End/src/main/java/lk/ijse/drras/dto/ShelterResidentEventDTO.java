package lk.ijse.drras.dto;

import lk.ijse.drras.enums.ShelterResidentEventType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShelterResidentEventDTO {

    private String id;
    private ShelterResidentEventType eventType;
    private String message;
    private String shelterResidentId;
    private String shelterId;
    private String actorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
