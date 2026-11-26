package lk.ijse.drras.dto;

import lk.ijse.drras.enums.DonationEventType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DonationEventDTO {

    private String id;
    private DonationEventType eventType;
    private String message;
    private String donationId;
    private LocalDateTime createdAt;
}
