package lk.ijse.drras.dto.disaster;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lk.ijse.drras.enums.disaster.VulnerabilityLevel;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DisasterZoneDTO {

    private String id;

    @NotBlank(message = "Zone name is required")
    private String zoneName;

    @PositiveOrZero(message = "Affected population cannot be negative")
    private Integer affectedPopulation;

    private VulnerabilityLevel vulnerabilityLevel;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Double riskScore;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private RiskLevel riskLevel;

    @NotNull(message = "Disaster event is required")
    private String disasterEventId;

    @NotNull(message = "Location is required")
    private String locationId;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String boundaryGeoJson;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Boolean clearBoundary;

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
