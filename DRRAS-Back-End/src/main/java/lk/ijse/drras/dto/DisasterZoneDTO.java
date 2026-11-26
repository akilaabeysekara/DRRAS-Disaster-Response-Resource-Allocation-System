package lk.ijse.drras.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lk.ijse.drras.enums.RiskLevel;
import lk.ijse.drras.enums.VulnerabilityLevel;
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

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
