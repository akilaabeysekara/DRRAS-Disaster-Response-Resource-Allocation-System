package lk.ijse.drras.dto.shelter;

import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.shelter.ShelterStatus;
import lombok.Data;

@Data
public class ShelterStatusUpdateDTO {

    @NotNull(message = "Shelter status is required")
    private ShelterStatus status;
}
