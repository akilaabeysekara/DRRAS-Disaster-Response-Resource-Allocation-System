package lk.ijse.drras.dto.donation;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DonationItemDTO {

    private String id;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;

    @NotNull(message = "Donation ID is required")
    private String donationId;

    @NotNull(message = "Resource ID is required")
    private String resourceId;

    private String inventoryId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}