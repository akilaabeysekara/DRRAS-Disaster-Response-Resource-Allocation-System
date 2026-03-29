package lk.ijse.drras.dto.aid.aidpackageitem;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AidPackageItemCreateDTO {

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    @NotBlank(message = "Aid package ID is required")
    private String aidPackageId;

    @NotBlank(message = "Resource ID is required")
    private String resourceId;
}