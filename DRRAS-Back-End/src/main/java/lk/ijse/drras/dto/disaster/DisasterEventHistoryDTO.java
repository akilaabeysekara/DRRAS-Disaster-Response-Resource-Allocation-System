package lk.ijse.drras.dto.disaster;

import lk.ijse.drras.enums.disaster.DisasterEventType;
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
