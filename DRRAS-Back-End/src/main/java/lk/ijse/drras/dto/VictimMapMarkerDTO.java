package lk.ijse.drras.dto;

import lk.ijse.drras.enums.AssistanceType;
import lk.ijse.drras.enums.EmergencyType;
import lk.ijse.drras.enums.LocationAccuracy;
import lk.ijse.drras.enums.LocationSource;
import lk.ijse.drras.enums.PriorityLevel;
import lk.ijse.drras.enums.RequestStatus;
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
