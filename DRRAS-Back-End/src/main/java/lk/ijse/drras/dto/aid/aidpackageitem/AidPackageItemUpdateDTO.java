package lk.ijse.drras.dto.aid.aidpackageitem;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AidPackageItemUpdateDTO {

    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    private String resourceId;
}