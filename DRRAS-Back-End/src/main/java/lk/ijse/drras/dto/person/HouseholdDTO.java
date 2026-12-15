package lk.ijse.drras.dto.person;

import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.person.HouseholdType;
import lk.ijse.drras.enums.person.VerificationStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HouseholdDTO {

    private String id;

    @NotNull(message = "Household type is required")
    private HouseholdType type;

    private String personId;

    private VerificationStatus compositionStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
