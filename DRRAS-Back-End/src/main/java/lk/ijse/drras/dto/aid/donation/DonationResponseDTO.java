package lk.ijse.drras.dto.aid.donation;

import lk.ijse.drras.enums.aid.DonationType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class DonationResponseDTO {

    private String id;

    private DonationType donationType;

    private String description;

    private String donorId;

    private List<String> donationItemIds;

    private List<String> donationPaymentIds;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}