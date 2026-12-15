package lk.ijse.drras.dto.shelter;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.shelter.ShelterResidentStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShelterResidentDTO {

    private String id;

    @Size(max = 100, message = "Resident name must not exceed 100 characters")
    private String name;

    @Positive(message = "People count must be positive")
    private Integer peopleCount;

    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    private ShelterResidentStatus status;

    @NotNull(message = "Shelter is required")
    private String shelterId;

    private String victimRequestId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
