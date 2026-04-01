package lk.ijse.drras.dto.disaster.damagereport;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.disaster.DamageType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DamageReportCreateDTO {

    @NotNull(message = "Damage type is required")
    private DamageType damageType;

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @Min(value = 0, message = "Affected structures cannot be negative")
    private Integer affectedStructures;

    @PositiveOrZero(message = "Estimated cost must be positive")
    private Double estimatedCostLkr;

    @NotBlank(message = "Disaster event ID is required")
    private String disasterEventId;

    private String disasterZoneId;

    private String locationId;

    @NotBlank(message = "Reported rescue team is required")
    private String reportedById;

    private String operationTaskId;
}