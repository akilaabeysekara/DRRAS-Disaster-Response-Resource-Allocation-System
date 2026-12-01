package lk.ijse.drras.dto;

import lk.ijse.drras.enums.DisasterSeverity;
import lk.ijse.drras.enums.DisasterStatus;
import lk.ijse.drras.enums.EmergencyType;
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
