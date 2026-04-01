package lk.ijse.drras.dto.aid.donationitem;

import lk.ijse.drras.enums.resource.ResourceType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DonationItemResponseDTO {

    private String id;

    private String donationId;

    private String resourceId;

    private String resourceName;

    private ResourceType resourceType;

    private Integer quantity;

    private String unit;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}