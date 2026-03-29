package lk.ijse.drras.dto.person.recipient;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RecipientUpdateDTO {

    @Size(min = 5, max = 255, message = "Address must be between 5 and 255 characters")
    private String currentAddress;

    @Size(min = 5, max = 50, message = "QR Code ID must be between 5 and 50 characters")
    private String qrCodeId;

    @Pattern(regexp = "^NRG\\d{5}$", message = "Invalid citizen registry ID")
    private String citizenId;

    private String userId;
}