package lk.ijse.drras.dto.person.recipient;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RecipientCreateDTO {

    @NotBlank(message = "Recipient ID is required")
    @Pattern(regexp = "^REC\\d{5}$", message = "Recipient ID must follow pattern REC00001")
    private String id;

    @NotBlank(message = "Current address is required")
    @Size(min = 5, max = 255, message = "Address must be between 5 and 255 characters")
    private String currentAddress;

    // relationships
    private String citizenId;   // NationalRegistry ID

    private String userId;      // optional system account
}