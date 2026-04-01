package lk.ijse.drras.dto.aid.aidpackageitem;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AidPackageItemResponseDTO {

    private String id;

    private Integer quantity;

    private String aidPackageId;

    private String resourceId;

    private String createdAt;

    private String updatedAt;
}