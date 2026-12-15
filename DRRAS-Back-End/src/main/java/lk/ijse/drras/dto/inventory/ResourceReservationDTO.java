package lk.ijse.drras.dto.inventory;

import lk.ijse.drras.enums.inventory.ReservationStatus;
import lombok.Data;

@Data
public class ResourceReservationDTO {

    private String id;
    private Integer quantity;
    private ReservationStatus status;
    private String inventoryId;
    private String victimRequestId;
    private Integer quantityAvailable;
    private Integer quantityReserved;
}
