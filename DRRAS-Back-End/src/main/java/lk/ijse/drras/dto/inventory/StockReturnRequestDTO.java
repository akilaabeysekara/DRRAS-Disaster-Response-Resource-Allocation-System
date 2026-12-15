package lk.ijse.drras.dto.inventory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class StockReturnRequestDTO {

    @NotNull(message = "Return quantity is required")
    @Positive(message = "Return quantity must be positive")
    private Integer quantity;

    @NotBlank(message = "A reason is required")
    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;
}
