package lk.ijse.drras.dto.rescue.victimrequest;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.disaster.PriorityLevel;
import lk.ijse.drras.enums.rescue.RequestStatus;
import lk.ijse.drras.enums.rescue.VictimCondition;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VictimRequestUpdateDTO {

    private EmergencyType emergencyType;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @Min(value = 1, message = "Number of people must be at least 1")
    @Max(value = 1000, message = "Number of people is too large")
    private Integer numberOfPeople;

    private VictimCondition victimCondition;

    private String contactName;
    private String contactNumber;

    private RequestStatus status;

    private PriorityLevel priorityLevel;

    @DecimalMin(value = "0.0", message = "Severity score must be >= 0")
    @DecimalMax(value = "100.0", message = "Severity score must be <= 100")
    private Double severityScore;

    private String rescueTeamId;

    private String geoLocationId;

    private String disasterZoneId;

}