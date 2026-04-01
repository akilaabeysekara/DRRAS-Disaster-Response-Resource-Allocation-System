package lk.ijse.drras.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lk.ijse.drras.enums.DamageType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DamageReportDTO {

    private String id;

    @NotNull(message = "Damage type is required")
    private DamageType damageType;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Affected facilities is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String affectedFacilities;

    @NotNull(message = "Estimated cost is required")
    @Positive(message = "Estimated cost must be positive")
    private Double estimatedCost;

    @NotNull(message = "Disaster event is required")
    private String disasterEventId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}