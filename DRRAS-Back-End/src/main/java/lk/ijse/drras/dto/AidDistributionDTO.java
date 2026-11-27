package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lk.ijse.drras.enums.DistributionStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AidDistributionDTO {

    private String id;

    @NotNull(message = "Package count is required")
    @Positive(message = "Package count must be positive")
    private Integer packageCount;

    private DistributionStatus status;

    @NotNull(message = "Aid package ID is required")
    private String aidPackageId;

    @NotNull(message = "Victim request ID is required")
    private String victimRequestId;

    private String householdId;
    private String personId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}