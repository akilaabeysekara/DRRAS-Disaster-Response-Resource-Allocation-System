package lk.ijse.drras.dto.inventory;

import lombok.Data;

import java.util.UUID;

@Data
public class StockTransferDTO {

    private UUID transferId;
    private ResourceMovementDTO source;
    private ResourceMovementDTO destination;
}
