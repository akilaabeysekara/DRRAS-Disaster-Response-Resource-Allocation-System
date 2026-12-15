package lk.ijse.drras.dto.distribution;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AidPackageItemDTO {

    private String id;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;

    @NotNull(message = "Aid package ID is required")
    private String aidPackageId;

    @NotNull(message = "Resource ID is required")
    private String resourceId;

    private String packageName;
    private String packageType;
    private String resourceName;
    private String resourceUnit;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}