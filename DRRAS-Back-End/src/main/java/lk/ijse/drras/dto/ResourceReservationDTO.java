package lk.ijse.drras.dto;

import lk.ijse.drras.enums.ReservationStatus;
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
