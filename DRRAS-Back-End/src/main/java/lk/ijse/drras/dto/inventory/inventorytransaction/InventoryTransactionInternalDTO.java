package lk.ijse.drras.dto.inventory.inventorytransaction;

import lk.ijse.drras.enums.inventory.InventoryTransactionType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class InventoryTransactionInternalDTO {

    private String id;

    private String inventoryId;

    private Integer quantity;

    private InventoryTransactionType type;

    private String referenceId;

    private String notes;

    private LocalDateTime transactionTime;
}