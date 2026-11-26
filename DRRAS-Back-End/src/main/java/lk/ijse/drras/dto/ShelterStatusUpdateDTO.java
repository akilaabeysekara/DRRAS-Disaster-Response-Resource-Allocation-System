package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.ShelterStatus;
import lombok.Data;

@Data
public class ShelterStatusUpdateDTO {

    @NotNull(message = "Shelter status is required")
    private ShelterStatus status;
}
