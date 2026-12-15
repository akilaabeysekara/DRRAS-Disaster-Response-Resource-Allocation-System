package lk.ijse.drras.dto.geo;

import lk.ijse.drras.enums.ResourceType;
import lombok.Data;

import java.util.UUID;

@Data
public class InventoryMapMarkerDTO {

    private UUID id;
    private Double latitude;
    private Double longitude;
    private String district;
    private String province;
    private String resourceName;
    private ResourceType resourceType;
    private Integer availableQuantity;
}
