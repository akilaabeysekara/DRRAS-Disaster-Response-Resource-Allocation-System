package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class InventoryDTO {

    private String id;

    @NotNull(message = "Quantity is required")
    @PositiveOrZero(message = "Quantity cannot be negative")
    private Integer quantityAvailable;

    private Integer quantityReserved;

    @NotNull(message = "Resource ID is required")
    private String resourceId;
}