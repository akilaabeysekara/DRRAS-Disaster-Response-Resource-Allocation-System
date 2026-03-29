package lk.ijse.drras.dto.person.recipient;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class RecipientResponseDTO {

    private String id;
    private String currentAddress;
    private String qrCodeId;

    private String citizenId;
    private String userId;

    private int requestCount;
    private int rescueRecordCount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}