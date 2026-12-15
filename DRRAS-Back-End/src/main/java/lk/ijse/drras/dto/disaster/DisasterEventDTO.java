package lk.ijse.drras.dto.disaster;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.disaster.DisasterSeverity;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DisasterEventDTO {

    private String id;

    @NotNull(message = "Disaster type is required")
    private EmergencyType disasterType;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime endTime;

    private DisasterSeverity severity;

    private DisasterStatus status;

    /** Derived from status. Accepted on input only when status is absent. */
    private Boolean active;

    @NotNull(message = "Location is required")
    private String locationId;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Double latitude;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Double longitude;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String address;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String district;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String province;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
