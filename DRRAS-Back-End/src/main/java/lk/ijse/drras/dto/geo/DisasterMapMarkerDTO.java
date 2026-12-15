package lk.ijse.drras.dto.geo;

import lk.ijse.drras.enums.disaster.DisasterSeverity;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lombok.Data;

import java.util.UUID;

@Data
public class DisasterMapMarkerDTO {

    private UUID id;
    private EmergencyType disasterType;
    private DisasterStatus status;
    private DisasterSeverity severity;
    private Double latitude;
    private Double longitude;
}
