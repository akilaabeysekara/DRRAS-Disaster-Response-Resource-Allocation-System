package lk.ijse.drras.dto.rescue.victimrequest;

import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.disaster.PriorityLevel;
import lk.ijse.drras.enums.rescue.RequestStatus;
import lk.ijse.drras.enums.rescue.VictimCondition;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VictimRequestInternalDTO {

    private String id;

    private EmergencyType emergencyType;

    private String description;

    private Integer numberOfPeople;

    private VictimCondition victimCondition;

    private String contactName;
    private String contactNumber;

    private RequestStatus status;

    private PriorityLevel priorityLevel;

    private Double severityScore;

    private String recipientId;

    private String rescueTeamId;

    private String disasterEventId;

    private String geoLocationId;

    private String disasterZoneId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}