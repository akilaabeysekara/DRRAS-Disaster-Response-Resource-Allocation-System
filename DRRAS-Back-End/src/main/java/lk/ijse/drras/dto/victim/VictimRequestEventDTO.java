package lk.ijse.drras.dto.victim;

import lk.ijse.drras.enums.geo.LocationAccuracy;
import lk.ijse.drras.enums.geo.LocationChangeKind;
import lk.ijse.drras.enums.geo.LocationSource;
import lk.ijse.drras.enums.victim.VictimRequestEventType;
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
    private LocationChangeKind changeKind;
    private Double previousLatitude;
    private Double previousLongitude;
    private Double newLatitude;
    private Double newLongitude;
    private LocationAccuracy previousAccuracy;
    private LocationAccuracy newAccuracy;
    private LocationSource captureSource;
    private String reason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
