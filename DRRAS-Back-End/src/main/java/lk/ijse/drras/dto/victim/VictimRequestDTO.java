package lk.ijse.drras.dto.victim;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lk.ijse.drras.enums.geo.LocationAccuracy;
import lk.ijse.drras.enums.geo.LocationSource;
import lk.ijse.drras.enums.victim.PriorityLevel;
import lk.ijse.drras.enums.victim.RequestStatus;
import lk.ijse.drras.enums.victim.VictimCondition;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VictimRequestDTO {

    private String id;

    @NotNull(message = "Emergency type is required")
    private EmergencyType emergencyType;

    @NotNull(message = "Assistance type is required")
    private AssistanceType assistanceType;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Number of people is required")
    @Positive(message = "Number of people must be positive")
    private Integer numberOfPeople;

    @NotNull(message = "Victim condition is required")
    private VictimCondition condition;

    @Size(max = 50, message = "Contact name must not exceed 50 characters")
    private String contactName;

    @Pattern(regexp = "^\\+?[0-9]{10}$", message = "Invalid phone number format")
    private String contactNumber;

    private Double severityScore;

    private PriorityLevel priorityLevel;

    @NotNull(message = "Request status is required")
    private RequestStatus status;

    /** Absent when the victim is reporting a disaster that is not on file yet. */
    private String disasterEventId;

    /** Creates an unverified disaster from this report instead of using one already on file. */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Boolean registerNewDisaster;

    private String locationId;

    private LocationAccuracy locationAccuracy;

    private Double latitude;

    private Double longitude;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @Size(max = 100, message = "District must not exceed 100 characters")
    private String district;

    @Size(max = 100, message = "Province must not exceed 100 characters")
    private String province;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private LocationSource locationSource;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(max = 255, message = "Location change reason must not exceed 255 characters")
    private String locationChangeReason;

    private LocationSource captureSource;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}