package lk.ijse.drras.dto.distribution;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lk.ijse.drras.enums.distribution.DistributionStatus;
import lk.ijse.drras.enums.inventory.ReservationStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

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

    /** Active holds created for this distribution. The client uses them to confirm a handover. */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<HeldStock> heldStock;

    @Data
    public static class HeldStock {
        private String reservationId;
        private Integer quantity;
        private ReservationStatus status;
        private String resourceName;
    }
}