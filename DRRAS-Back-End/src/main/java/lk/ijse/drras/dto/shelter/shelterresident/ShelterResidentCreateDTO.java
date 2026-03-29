package lk.ijse.drras.dto.shelter.shelterresident;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ShelterResidentCreateDTO {

    @NotNull(message = "Check-in time is required")
    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    @NotBlank(message = "Shelter ID is required")
    private String shelterId;

    @NotBlank(message = "Recipient ID is required")
    private String recipientId;
}