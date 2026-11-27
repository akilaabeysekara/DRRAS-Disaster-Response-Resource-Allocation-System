package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.ResidencyClass;
import lk.ijse.drras.enums.ResidencyContext;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DisasterResidencyDTO {

    private String id;

    @NotNull(message = "Disaster event is required")
    private String disasterEventId;

    @NotNull(message = "Residency is required")
    private ResidencyClass residency;

    private ResidencyContext context;

    private String personId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
