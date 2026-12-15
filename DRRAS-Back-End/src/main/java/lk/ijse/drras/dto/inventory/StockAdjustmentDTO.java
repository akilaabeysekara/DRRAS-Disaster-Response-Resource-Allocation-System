package lk.ijse.drras.dto.inventory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class StockAdjustmentDTO {

    @NotNull(message = "Quantity is required")
    @PositiveOrZero(message = "Quantity cannot be negative")
    private Integer quantityOnHand;

    @NotBlank(message = "An adjustment reason is required")
    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;
}
