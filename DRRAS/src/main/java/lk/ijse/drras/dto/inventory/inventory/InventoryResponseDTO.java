package lk.ijse.drras.dto.inventory.inventory;

import lombok.Data;

@Data
public class InventoryResponseDTO {

    private String id;

    private String reliefCenterId;
    private String resourceId;

    private Integer quantityAvailable;
    private Integer minimumThreshold;
    private Integer maximumCapacity;
}