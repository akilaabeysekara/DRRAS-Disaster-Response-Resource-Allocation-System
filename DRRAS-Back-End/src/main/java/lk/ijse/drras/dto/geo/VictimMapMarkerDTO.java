package lk.ijse.drras.dto.geo;

import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.geo.LocationAccuracy;
import lk.ijse.drras.enums.geo.LocationSource;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.enums.victim.RequestStatus;
import lombok.Data;

import java.util.UUID;

@Data
public class VictimMapMarkerDTO {

    private UUID id;
    private UUID householdId;
    private RequestStatus status;
    private PriorityLevel priorityLevel;
    private Double severityScore;
    private LocationAccuracy locationAccuracy;
    private LocationSource captureSource;
    private Double latitude;
    private Double longitude;
    private Integer numberOfPeople;
    private EmergencyType emergencyType;
    private AssistanceType assistanceType;
}
