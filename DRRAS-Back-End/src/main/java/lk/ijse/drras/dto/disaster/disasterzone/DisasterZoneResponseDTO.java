package lk.ijse.drras.dto.disaster.disasterzone;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DisasterZoneResponseDTO {

    private String id;

    private String zoneName;

    private String description;

    private String disasterEventId;

    private String locationId;

    private int victimRequestCount;

    private int resourceRequestCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}