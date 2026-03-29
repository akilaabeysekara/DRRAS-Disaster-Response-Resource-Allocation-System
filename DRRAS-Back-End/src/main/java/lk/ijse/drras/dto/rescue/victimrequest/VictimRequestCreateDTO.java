package lk.ijse.drras.dto.rescue.victimrequest;

import jakarta.validation.constraints.*;

import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.rescue.VictimCondition;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VictimRequestCreateDTO {

    @NotNull(message = "Emergency type is required")
    private EmergencyType emergencyType;

    @NotBlank(message = "Description cannot be empty")
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @NotNull(message = "Number of people is required")
    @Min(value = 1, message = "Number of people must be at least 1")
    @Max(value = 1000, message = "Number of people is too large")
    private Integer numberOfPeople;

    @NotNull(message = "Victim condition is required")
    private VictimCondition victimCondition;

    @NotBlank(message = "Recipient ID is required")
    private String recipientId;

    private String rescueTeamId;

    @NotBlank(message = "Disaster event ID is required")
    private String disasterEventId;

    private String geoLocationId;

    private String disasterZoneId;

}