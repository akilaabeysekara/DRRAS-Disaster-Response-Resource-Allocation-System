package lk.ijse.drras.dto.shelter;

import lk.ijse.drras.enums.shelter.ShelterEventType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShelterEventDTO {

    private String id;
    private ShelterEventType eventType;
    private String message;
    private String shelterId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
