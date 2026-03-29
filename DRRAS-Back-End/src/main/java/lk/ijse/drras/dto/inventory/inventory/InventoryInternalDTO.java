package lk.ijse.drras.dto.inventory.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InventoryInternalDTO {

    @NotBlank(message = "Inventory ID is required")
    private String id;

    @NotBlank(message = "Relief center ID is required")
    private String reliefCenterId;

    @NotBlank(message = "Resource ID is required")
    private String resourceId;

    @NotNull(message = "Quantity available is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantityAvailable;

    @NotNull(message = "Minimum threshold is required")
    @Min(value = 0, message = "Minimum threshold cannot be negative")
    private Integer minimumThreshold;

    @NotNull(message = "Maximum capacity is required")
    @Min(value = 1, message = "Maximum capacity must be greater than 0")
    private Integer maximumCapacity;
}