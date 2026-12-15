package lk.ijse.drras.dto.inventory;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class StockReceiptDTO {

    @NotNull(message = "Quantity is required")
    @Positive(message = "Receipt quantity must be positive")
    private Integer quantity;
}
