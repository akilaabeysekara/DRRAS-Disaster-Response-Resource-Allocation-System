package lk.ijse.drras.dto.inventory.inventorytransaction;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.inventory.InventoryTransactionType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class InventoryTransactionCreateDTO {

    @NotBlank(message = "Inventory ID is required")
    private String inventoryId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be greater than 0")
    private Integer quantity;

    @NotNull(message = "Transaction type is required")
    private InventoryTransactionType type;

    private String referenceId;

    private String notes;

    @NotNull(message = "Transaction time is required")
    private LocalDateTime transactionTime;
}