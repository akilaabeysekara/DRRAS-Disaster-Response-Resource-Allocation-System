package lk.ijse.drras.dto.inventory;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class InventoryDTO {

    private String id;

    @NotNull(message = "Quantity is required")
    @PositiveOrZero(message = "Quantity cannot be negative")
    private Integer quantityAvailable;

    private Integer quantityReserved;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer quantityFree;

    @NotNull(message = "Resource ID is required")
    private String resourceId;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String locationId;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String adjustmentReason;
}