package lk.ijse.drras.dto.inventory;

import lombok.Data;

import java.util.UUID;

@Data
public class StockReconciliationDTO {

    private UUID inventoryId;
    private Integer onHandQuantity;
    private Integer reservedQuantity;
    private Integer ledgerOnHandQuantity;
    private Integer ledgerReservedQuantity;
    private int movementCount;
    private boolean consistent;
    private String finding;
}
