package lk.ijse.drras.dto.inventory;

import lk.ijse.drras.enums.inventory.MovementType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResourceMovementDTO {

    private String id;
    private MovementType movementType;
    private Integer quantity;
    private Integer quantityAvailableAfter;
    private Integer quantityReservedAfter;
    private String inventoryId;
    private String victimRequestId;
    private String reservationId;
    private String actorId;
    private String reason;
    private String transferId;
    private LocalDateTime createdAt;
}
