package lk.ijse.drras.dto.inventory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class StockTransferRequestDTO {

    @NotNull(message = "Source inventory is required")
    private UUID sourceInventoryId;

    @NotNull(message = "Destination inventory is required")
    private UUID destinationInventoryId;

    @NotNull(message = "Transfer quantity is required")
    @Positive(message = "Transfer quantity must be positive")
    private Integer quantity;

    @NotBlank(message = "A reason is required")
    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;
}
