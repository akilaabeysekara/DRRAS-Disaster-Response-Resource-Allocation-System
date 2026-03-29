package lk.ijse.drras.dto.person.recipient;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RecipientInternalDTO {

    private String id;
    private String currentAddress;
    private String qrCodeId;

    private String citizenId;
    private String userId;
}