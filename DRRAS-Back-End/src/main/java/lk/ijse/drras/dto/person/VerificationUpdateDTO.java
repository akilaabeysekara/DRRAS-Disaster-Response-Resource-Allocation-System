package lk.ijse.drras.dto.person;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.person.VerificationStatus;
import lombok.Data;

@Data
public class VerificationUpdateDTO {

    @NotNull(message = "Verification status is required")
    private VerificationStatus status;

    @Size(max = 500, message = "Note must not exceed 500 characters")
    private String note;
}
