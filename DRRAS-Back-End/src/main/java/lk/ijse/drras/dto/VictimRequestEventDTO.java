package lk.ijse.drras.dto;

import lk.ijse.drras.enums.VictimRequestEventType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class VictimRequestEventDTO {

    private String id;
    private VictimRequestEventType eventType;
    private String message;
    private String victimRequestId;
    private UUID actorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
