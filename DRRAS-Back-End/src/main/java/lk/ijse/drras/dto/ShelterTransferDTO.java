package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShelterTransferDTO {

    @NotNull(message = "Destination shelter is required")
    private String shelterId;
}
