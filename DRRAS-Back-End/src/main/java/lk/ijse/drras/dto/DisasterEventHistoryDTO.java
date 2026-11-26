package lk.ijse.drras.dto;

import lk.ijse.drras.enums.DisasterEventType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DisasterEventHistoryDTO {

    private String id;
    private DisasterEventType eventType;
    private String message;
    private String disasterEventId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
